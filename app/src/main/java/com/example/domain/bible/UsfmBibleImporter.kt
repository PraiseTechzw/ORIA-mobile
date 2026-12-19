package com.example.domain.bible

import android.content.Context
import android.util.Log
import com.example.data.local.OriaDatabase
import com.example.data.local.TranslationEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

private const val TAG = "UsfmBibleImporter"

data class ImportProgress(
    val translationCode: String,
    val stage: String,
    val booksCompleted: Int,
    val totalBooks: Int = CanonicalBibleCatalog.EXPECTED_BOOK_COUNT,
    val currentBookName: String = ""
) {
    val fraction: Float
        get() = if (totalBooks <= 0) 0f else (booksCompleted.toFloat() / totalBooks.toFloat()).coerceIn(0f, 1f)
}

/**
 * Reusable Bible importer that parses authoritative USFM archives (from bundled assets,
 * arbitrary InputStreams, or verified eBible.org HTTPS URLs), verifies canonical integrity,
 * and bulk-inserts all 66 books into SQLite inside a single transaction.
 */
class UsfmBibleImporter(
    private val context: Context,
    private val database: OriaDatabase
) {
    private val importMutex = Mutex()

    suspend fun installFromAsset(
        manifest: TranslationManifest,
        onProgress: (ImportProgress) -> Unit = {}
    ): IntegrityReport = importMutex.withLock {
        withContext(Dispatchers.IO) {
            onProgress(ImportProgress(manifest.code, "Reading ${manifest.shortName} USFM archive...", 0))
            context.assets.open(manifest.assetPath).use { stream ->
                importFromStreamInternal(manifest, stream, onProgress)
            }
        }
    }

    suspend fun downloadAndInstall(
        manifest: TranslationManifest,
        onProgress: (ImportProgress) -> Unit = {}
    ): IntegrityReport = importMutex.withLock {
        withContext(Dispatchers.IO) {
            onProgress(ImportProgress(manifest.code, "Connecting to eBible.org...", 0))
            val tempFile = context.cacheDir.resolve("${manifest.code}_download.zip")
            try {
                var currentUrl = manifest.sourceUrl
                var connection: HttpURLConnection? = null
                var redirects = 0
                try {
                    while (true) {
                        val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                            connectTimeout = 15_000
                            readTimeout = 45_000
                            instanceFollowRedirects = true
                            requestMethod = "GET"
                            setRequestProperty("User-Agent", "ORIA-Bible/1.0 (Android; Offline-First Scripture Reader)")
                            setRequestProperty("Accept", "application/zip, application/octet-stream, */*")
                        }
                        connection = conn
                        val code = conn.responseCode
                        if (code in listOf(301, 302, 303, 307, 308)) {
                            val location = conn.getHeaderField("Location")
                            conn.disconnect()
                            if (location.isNullOrBlank() || redirects++ >= 5) {
                                throw IllegalStateException("Too many redirects while downloading ${manifest.code} (HTTP $code).")
                            }
                            currentUrl = URL(URL(currentUrl), location).toString()
                            continue
                        }
                        if (code !in 200..299) {
                            throw IllegalStateException("Online download returned HTTP $code for ${manifest.code}. Use 'Install Offline' for the verified 66-book bundled edition.")
                        }
                        val contentType = conn.contentType.orEmpty().lowercase()
                        if (contentType.contains("text/html")) {
                            throw IllegalStateException("eBible.org returned a webpage instead of a USFM archive. Use 'Install Offline' for the verified 66-book bundled edition.")
                        }
                        onProgress(ImportProgress(manifest.code, "Downloading ${manifest.shortName} archive...", 0))
                        conn.inputStream.use { input ->
                            tempFile.outputStream().use { output ->
                                input.copyTo(output)
                            }
                        }
                        break
                    }
                } finally {
                    connection?.disconnect()
                }

                // Validate ZIP magic header ("PK") before attempting to parse
                if (!tempFile.exists() || tempFile.length() < 4L) {
                    throw IllegalStateException("Downloaded archive for ${manifest.code} is empty. Use 'Install Offline' instead.")
                }
                val header = ByteArray(2)
                tempFile.inputStream().use { it.read(header) }
                if (header[0] != 'P'.code.toByte() || header[1] != 'K'.code.toByte()) {
                    throw IllegalStateException("Downloaded file for ${manifest.code} is not a valid ZIP archive. Use 'Install Offline' instead.")
                }

                tempFile.inputStream().use { stream ->
                    importFromStreamInternal(manifest, stream, onProgress)
                }
            } finally {
                if (tempFile.exists()) tempFile.delete()
            }
        }
    }

    suspend fun verifyInstalledTranslation(translationCode: String): IntegrityReport =
        withContext(Dispatchers.IO) {
            val db = database.openHelper.readableDatabase
            val bookList = mutableListOf<ParsedBook>()
            val booksCursor = db.query(
                "SELECT id, usfmCode, name, bookOrder, testament, category FROM books " +
                    "WHERE translationCode = ? ORDER BY bookOrder ASC",
                arrayOf(translationCode)
            )
            val bookMeta = mutableListOf<Array<String>>()
            booksCursor.use { c ->
                while (c.moveToNext()) {
                    bookMeta.add(
                        arrayOf(
                            c.getString(0), // id
                            c.getString(1), // usfmCode
                            c.getString(2), // name
                            c.getInt(3).toString(), // order
                            c.getString(4), // testament
                            c.getString(5)  // category
                        )
                    )
                }
            }

            var dupCount = 0
            val malformed = mutableListOf<String>()

            for (meta in bookMeta) {
                val bookId = meta[0]
                val usfmCode = meta[1]
                val name = meta[2]
                val order = meta[3].toInt()
                val testament = meta[4]
                val category = meta[5]

                val chapMap = linkedMapOf<Int, MutableList<ParsedVerse>>()
                val seen = mutableSetOf<String>()
                val vCursor = db.query(
                    "SELECT chapterNumber, verseNumber, text, heading, isParagraphStart, isPoetry, isOmittedInEdition " +
                        "FROM verses WHERE bookId = ? ORDER BY chapterNumber ASC, verseNumber ASC",
                    arrayOf(bookId)
                )
                vCursor.use { vc ->
                    while (vc.moveToNext()) {
                        val cn = vc.getInt(0)
                        val vn = vc.getInt(1)
                        val key = "${cn}_$vn"
                        if (!seen.add(key)) {
                            dupCount++
                            continue
                        }
                        if (cn <= 0 || vn <= 0) {
                            malformed.add("$usfmCode $cn:$vn")
                        }
                        val list = chapMap.getOrPut(cn) { mutableListOf() }
                        list.add(
                            ParsedVerse(
                                verseNumber = vn,
                                verseLabel = vn.toString(),
                                text = vc.getString(2),
                                heading = if (vc.isNull(3)) null else vc.getString(3),
                                isParagraphStart = vc.getInt(4) == 1,
                                isPoetry = vc.getInt(5) == 1,
                                isOmittedInEdition = vc.getInt(6) == 1
                            )
                        )
                    }
                }
                bookList.add(
                    ParsedBook(
                        usfmCode = usfmCode,
                        localizedName = name,
                        order = order,
                        testament = testament,
                        category = category,
                        chapters = chapMap.entries.map { ParsedChapter(it.key, it.value) }
                    )
                )
            }

            BibleIntegrityVerifier.verify(
                ParsedTranslation(
                    code = translationCode,
                    books = bookList,
                    duplicateCount = dupCount,
                    malformedLines = malformed
                )
            )
        }

    suspend fun uninstallTranslation(translationCode: String) = importMutex.withLock {
        withContext(Dispatchers.IO) {
            val db = database.openHelper.writableDatabase
            val bibleDao = database.bibleDao()
            db.beginTransaction()
            try {
                db.execSQL("DELETE FROM verses WHERE translationCode = ?", arrayOf(translationCode))
                db.execSQL(
                    "DELETE FROM chapters WHERE bookId IN (SELECT id FROM books WHERE translationCode = ?)",
                    arrayOf(translationCode)
                )
                db.execSQL("DELETE FROM books WHERE translationCode = ?", arrayOf(translationCode))
                bibleDao.markTranslationUninstalled(translationCode)
                db.execSQL("INSERT INTO verses_fts(verses_fts) VALUES('rebuild')")
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }
    }

    private suspend fun importFromStreamInternal(
        manifest: TranslationManifest,
        stream: InputStream,
        onProgress: (ImportProgress) -> Unit
    ): IntegrityReport {
        val parsed = UsfmBibleParser.parseZipStream(
            translationCode = manifest.code,
            zipInputStream = stream
        ) { done, bookName ->
            onProgress(
                ImportProgress(
                    translationCode = manifest.code,
                    stage = "Parsing $bookName...",
                    booksCompleted = done,
                    currentBookName = bookName
                )
            )
        }

        val report = BibleIntegrityVerifier.verify(parsed)
        if (report.bookCount < CanonicalBibleCatalog.EXPECTED_BOOK_COUNT) {
            throw IllegalStateException(
                "Incomplete import for ${manifest.code}: expected 66 books, found ${report.bookCount}. Missing: ${report.missingBooks.take(5).joinToString()}"
            )
        }

        onProgress(
            ImportProgress(
                translationCode = manifest.code,
                stage = "Indexing ${report.verseCount} verses into local SQLite...",
                booksCompleted = report.bookCount
            )
        )

        val db = database.openHelper.writableDatabase
        db.beginTransaction()
        try {
            // Upsert translation metadata first
            val now = System.currentTimeMillis()
            val translationRow = TranslationEntity(
                code = manifest.code,
                name = manifest.name,
                shortName = manifest.shortName,
                language = manifest.language,
                languageCode = manifest.languageCode,
                description = manifest.description,
                publisher = manifest.publisher,
                licenseName = manifest.licenseName,
                licenseUrl = manifest.licenseUrl,
                attributionText = manifest.attributionText,
                versionLabel = manifest.versionLabel,
                sourceUrl = manifest.sourceUrl,
                sourceFormat = manifest.sourceFormat,
                downloadSizeBytes = manifest.downloadSizeBytes,
                isDefault = manifest.isDefault,
                isOfflineAvailable = true,
                isInstalled = true,
                bookCount = report.bookCount,
                chapterCount = report.chapterCount,
                verseCount = report.verseCount,
                installedAt = now
            )

            // Replace any prior verses/chapters/books for this translation cleanly (never rely solely on FK cascade)
            db.execSQL("DELETE FROM verses WHERE translationCode = ?", arrayOf(manifest.code))
            db.execSQL(
                "DELETE FROM chapters WHERE bookId IN (SELECT id FROM books WHERE translationCode = ?)",
                arrayOf(manifest.code)
            )
            db.execSQL("DELETE FROM books WHERE translationCode = ?", arrayOf(manifest.code))

            // Safe upsert: INSERT OR IGNORE then UPDATE (avoids parent DELETE cascade footgun)
            val tInsertStmt = db.compileStatement(
                "INSERT OR IGNORE INTO translations (" +
                    "code, name, shortName, language, languageCode, description, publisher, " +
                    "licenseName, licenseUrl, attributionText, versionLabel, sourceUrl, sourceFormat, " +
                    "downloadSizeBytes, isDefault, isOfflineAvailable, isInstalled, bookCount, chapterCount, verseCount, installedAt" +
                    ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
            )
            tInsertStmt.bindString(1, translationRow.code)
            tInsertStmt.bindString(2, translationRow.name)
            tInsertStmt.bindString(3, translationRow.shortName)
            tInsertStmt.bindString(4, translationRow.language)
            tInsertStmt.bindString(5, translationRow.languageCode)
            tInsertStmt.bindString(6, translationRow.description)
            tInsertStmt.bindString(7, translationRow.publisher)
            tInsertStmt.bindString(8, translationRow.licenseName)
            tInsertStmt.bindString(9, translationRow.licenseUrl)
            tInsertStmt.bindString(10, translationRow.attributionText)
            tInsertStmt.bindString(11, translationRow.versionLabel)
            tInsertStmt.bindString(12, translationRow.sourceUrl)
            tInsertStmt.bindString(13, translationRow.sourceFormat)
            tInsertStmt.bindLong(14, translationRow.downloadSizeBytes)
            tInsertStmt.bindLong(15, if (translationRow.isDefault) 1L else 0L)
            tInsertStmt.bindLong(16, 1L)
            tInsertStmt.bindLong(17, 1L)
            tInsertStmt.bindLong(18, report.bookCount.toLong())
            tInsertStmt.bindLong(19, report.chapterCount.toLong())
            tInsertStmt.bindLong(20, report.verseCount.toLong())
            tInsertStmt.bindLong(21, now)
            tInsertStmt.executeInsert()
            tInsertStmt.close()

            val tUpdateStmt = db.compileStatement(
                "UPDATE translations SET name = ?, shortName = ?, language = ?, languageCode = ?, " +
                    "description = ?, publisher = ?, licenseName = ?, licenseUrl = ?, attributionText = ?, " +
                    "versionLabel = ?, sourceUrl = ?, sourceFormat = ?, downloadSizeBytes = ?, " +
                    "isDefault = ?, isOfflineAvailable = 1, isInstalled = 1, " +
                    "bookCount = ?, chapterCount = ?, verseCount = ?, installedAt = ? WHERE code = ?"
            )
            tUpdateStmt.bindString(1, translationRow.name)
            tUpdateStmt.bindString(2, translationRow.shortName)
            tUpdateStmt.bindString(3, translationRow.language)
            tUpdateStmt.bindString(4, translationRow.languageCode)
            tUpdateStmt.bindString(5, translationRow.description)
            tUpdateStmt.bindString(6, translationRow.publisher)
            tUpdateStmt.bindString(7, translationRow.licenseName)
            tUpdateStmt.bindString(8, translationRow.licenseUrl)
            tUpdateStmt.bindString(9, translationRow.attributionText)
            tUpdateStmt.bindString(10, translationRow.versionLabel)
            tUpdateStmt.bindString(11, translationRow.sourceUrl)
            tUpdateStmt.bindString(12, translationRow.sourceFormat)
            tUpdateStmt.bindLong(13, translationRow.downloadSizeBytes)
            tUpdateStmt.bindLong(14, if (translationRow.isDefault) 1L else 0L)
            tUpdateStmt.bindLong(15, report.bookCount.toLong())
            tUpdateStmt.bindLong(16, report.chapterCount.toLong())
            tUpdateStmt.bindLong(17, report.verseCount.toLong())
            tUpdateStmt.bindLong(18, now)
            tUpdateStmt.bindString(19, translationRow.code)
            tUpdateStmt.executeUpdateDelete()
            tUpdateStmt.close()

            val bStmt = db.compileStatement(
                "INSERT OR REPLACE INTO books (" +
                    "id, translationCode, usfmCode, bookOrder, name, abbreviation, testament, category, chapterCount" +
                    ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)"
            )
            val cStmt = db.compileStatement(
                "INSERT OR REPLACE INTO chapters (id, bookId, chapterNumber, summary, verseCount) " +
                    "VALUES (?, ?, ?, ?, ?)"
            )
            val vStmt = db.compileStatement(
                "INSERT OR REPLACE INTO verses (" +
                    "id, translationCode, bookId, usfmCode, bookName, chapterNumber, verseNumber, " +
                    "text, heading, isParagraphStart, isPoetry, isOmittedInEdition" +
                    ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
            )

            for (book in parsed.books) {
                val spec = CanonicalBibleCatalog.byUsfmCode[book.usfmCode]
                val bookId = "${manifest.code}_${book.usfmCode}"
                val abbr = spec?.abbreviation ?: book.usfmCode

                bStmt.clearBindings()
                bStmt.bindString(1, bookId)
                bStmt.bindString(2, manifest.code)
                bStmt.bindString(3, book.usfmCode)
                bStmt.bindLong(4, book.order.toLong())
                bStmt.bindString(5, book.localizedName)
                bStmt.bindString(6, abbr)
                bStmt.bindString(7, book.testament)
                bStmt.bindString(8, book.category)
                bStmt.bindLong(9, book.chapters.size.toLong())
                bStmt.executeInsert()

                for (chapter in book.chapters) {
                    val chapterId = "${bookId}_${chapter.chapterNumber}"
                    val firstHeading = chapter.verses.firstOrNull { !it.heading.isNullOrBlank() }?.heading.orEmpty()

                    cStmt.clearBindings()
                    cStmt.bindString(1, chapterId)
                    cStmt.bindString(2, bookId)
                    cStmt.bindLong(3, chapter.chapterNumber.toLong())
                    cStmt.bindString(4, firstHeading)
                    cStmt.bindLong(5, chapter.verses.size.toLong())
                    cStmt.executeInsert()

                    for (verse in chapter.verses) {
                        val verseId = "${bookId}_${chapter.chapterNumber}_${verse.verseNumber}"
                        vStmt.clearBindings()
                        vStmt.bindString(1, verseId)
                        vStmt.bindString(2, manifest.code)
                        vStmt.bindString(3, bookId)
                        vStmt.bindString(4, book.usfmCode)
                        vStmt.bindString(5, book.localizedName)
                        vStmt.bindLong(6, chapter.chapterNumber.toLong())
                        vStmt.bindLong(7, verse.verseNumber.toLong())
                        vStmt.bindString(8, verse.text)
                        if (verse.heading != null) vStmt.bindString(9, verse.heading) else vStmt.bindNull(9)
                        vStmt.bindLong(10, if (verse.isParagraphStart) 1L else 0L)
                        vStmt.bindLong(11, if (verse.isPoetry) 1L else 0L)
                        vStmt.bindLong(12, if (verse.isOmittedInEdition) 1L else 0L)
                        vStmt.executeInsert()
                    }
                }
            }

            bStmt.close()
            cStmt.close()
            vStmt.close()
            db.execSQL("INSERT INTO verses_fts(verses_fts) VALUES('rebuild')")
            db.setTransactionSuccessful()
            Log.i(TAG, "Imported ${manifest.code}: ${report.summaryLine()}")
        } finally {
            db.endTransaction()
        }

        // Post-commit verification against the actual SQLite database so callers never see false success
        val committed = verifyInstalledTranslation(manifest.code)
        if (committed.bookCount < CanonicalBibleCatalog.EXPECTED_BOOK_COUNT) {
            throw IllegalStateException(
                "Post-import verification failed for ${manifest.code}: found ${committed.bookCount}/66 books in local database."
            )
        }
        return committed
    }
}

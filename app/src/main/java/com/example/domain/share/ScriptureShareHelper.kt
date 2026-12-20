package com.example.domain.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.local.BookmarkEntity
import com.example.data.local.HighlightEntity
import com.example.data.local.NoteEntity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ShareCardAspectRatio(
    val label: String,
    val widthPx: Int,
    val heightPx: Int,
    val previewRatio: Float
) {
    PORTRAIT_4_5("Post 4:5", 1080, 1350, 4f / 5f),
    SQUARE_1_1("Square 1:1", 1080, 1080, 1f),
    STORY_9_16("Story 9:16", 1080, 1920, 9f / 16f)
}

enum class ShareCardStyle(
    val label: String,
    val bgTop: Int,
    val bgBottom: Int,
    val glowColor: Int,
    val textColor: Int,
    val accentColor: Int,
    val subtleColor: Int
) {
    IVORY(
        "Ivory",
        0xFFF6F2E9.toInt(), 0xFFE5DDD0.toInt(), 0xFFFFFFFF.toInt(),
        0xFF23201C.toInt(), 0xFF9C7638.toInt(), 0xFF6E655A.toInt()
    ),
    SEPIA(
        "Parchment",
        0xFFF7ECD5.toInt(), 0xFFE1CCA3.toInt(), 0xFFFFF8E8.toInt(),
        0xFF33261A.toInt(), 0xFF8C5B27.toInt(), 0xFF725A42.toInt()
    ),
    DAWN_GOLD(
        "Dawn",
        0xFFFBF0DE.toInt(), 0xFFEBD0AE.toInt(), 0xFFFFF6E4.toInt(),
        0xFF3A2818.toInt(), 0xFFA46A28.toInt(), 0xFF7A5D41.toInt()
    ),
    SANCTUARY_NAVY(
        "Sanctuary",
        0xFF1D2D44.toInt(), 0xFF0E1726.toInt(), 0xFF2C4568.toInt(),
        0xFFF2EDE4.toInt(), 0xFFD9B468.toInt(), 0xFF9EADBF.toInt()
    ),
    OLIVE_DUSK(
        "Olive",
        0xFF2A3429.toInt(), 0xFF181F17.toInt(), 0xFF3C4D3B.toInt(),
        0xFFF1EEE6.toInt(), 0xFFCDB172.toInt(), 0xFFA3AE9F.toInt()
    ),
    OBSIDIAN(
        "Gold Night",
        0xFF121418.toInt(), 0xFF040506.toInt(), 0xFF25211B.toInt(),
        0xFFF4EFE6.toInt(), 0xFFD9B266.toInt(), 0xFF9B9488.toInt()
    )
}

object ScriptureShareHelper {

    fun formatCleanQuote(quote: String, reference: String, translationCode: String): String {
        val cleaned = quote.trim().trim('"', '“', '”')
        return "“$cleaned”\n— $reference ($translationCode)"
    }

    fun formatStudySummary(quote: String, reference: String, translationCode: String): String {
        val cleaned = quote.trim().trim('"', '“', '”')
        return buildString {
            append("SCRIPTURE REFLECTION\n")
            append("────────────────────\n")
            append("“").append(cleaned).append("”\n")
            append("— ").append(reference).append(" (").append(translationCode.uppercase(Locale.ROOT)).append(")\n\n")
            append("Reflection prompt:\n")
            append("• What does this passage reveal about God’s character?\n")
            append("• How can I live this truth today?\n\n")
            append("Shared via ORIA Bible")
        }
    }

    fun sharePlainText(context: Context, text: String, chooserTitle: String = "Share Scripture") {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    fun shareDevotionalSummary(
        context: Context,
        quote: String,
        reference: String,
        translationCode: String
    ) {
        sharePlainText(
            context = context,
            text = formatStudySummary(quote, reference, translationCode),
            chooserTitle = "Share Scripture Reflection"
        )
    }

    fun renderAndShareImageCard(
        context: Context,
        quote: String,
        reference: String,
        translationCode: String,
        style: ShareCardStyle,
        aspectRatio: ShareCardAspectRatio = ShareCardAspectRatio.PORTRAIT_4_5
    ) {
        val width = aspectRatio.widthPx
        val height = aspectRatio.heightPx
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background gradient
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                style.bgTop, style.bgBottom,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Soft radial ambient glow behind center quote
        val glowPaint = Paint().apply {
            shader = RadialGradient(
                width / 2f,
                height * 0.44f,
                width * 0.68f,
                intArrayOf(style.glowColor and 0x55FFFFFF, 0x00000000),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), glowPaint)

        // Double inset sanctuary border
        val outerMargin = 68f
        val innerMargin = 88f
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.accentColor
            alpha = 95
            this.style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRoundRect(
            outerMargin, outerMargin,
            width - outerMargin, height - outerMargin,
            46f, 46f, framePaint
        )

        val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.accentColor
            alpha = 42
            this.style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        canvas.drawRoundRect(
            innerMargin, innerMargin,
            width - innerMargin, height - innerMargin,
            34f, 34f, innerPaint
        )

        // Subtle diamond corner ornaments on inner frame
        val ornamentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.accentColor
            alpha = 140
        }
        val corners = listOf(
            innerMargin to innerMargin + 34f,
            width - innerMargin to innerMargin + 34f,
            innerMargin to height - innerMargin - 34f,
            width - innerMargin to height - innerMargin - 34f
        )
        corners.forEach { (cx, cy) ->
            canvas.drawCircle(cx, cy, 4.5f, ornamentPaint)
        }

        // Top Wordmark
        val brandY = if (aspectRatio == ShareCardAspectRatio.STORY_9_16) 240f else 184f
        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.accentColor
            textSize = 36f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            letterSpacing = 0.30f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("ORIA", width / 2f, brandY, brandPaint)

        // Decorative rule
        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.accentColor
            alpha = 185
            strokeWidth = 3f
        }
        canvas.drawLine(width / 2f - 52f, brandY + 34f, width / 2f + 52f, brandY + 34f, rulePaint)

        // Scripture Quote scaled cleanly for length & aspect ratio
        val baseSize = when {
            quote.length > 380 -> 38f
            quote.length > 260 -> 44f
            quote.length > 160 -> 52f
            quote.length > 80 -> 60f
            else -> 68f
        }
        val ratioAdjust = if (aspectRatio == ShareCardAspectRatio.SQUARE_1_1) 0.90f else 1f
        val quotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.textColor
            textSize = baseSize * ratioAdjust
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        val horizontalPadding = 112
        val maxTextWidth = width - horizontalPadding * 2
        val quoteDisplay = "“${quote.trim().trim('"', '“', '”')}”"
        val quoteLayout = StaticLayout.Builder
            .obtain(quoteDisplay, 0, quoteDisplay.length, quotePaint, maxTextWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(14f, 1.20f)
            .build()

        val verticalReserve = if (aspectRatio == ShareCardAspectRatio.STORY_9_16) 360f else 280f
        val quoteTop = ((height - quoteLayout.height) / 2f - 24f).coerceAtLeast(verticalReserve * 0.85f)
        canvas.save()
        canvas.translate(horizontalPadding.toFloat(), quoteTop)
        quoteLayout.draw(canvas)
        canvas.restore()

        // Reference + Translation
        val refY = (quoteTop + quoteLayout.height + 92f).coerceAtMost(height - 190f)
        canvas.drawLine(width / 2f - 38f, refY - 42f, width / 2f + 38f, refY - 42f, rulePaint)

        val refPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.accentColor
            textSize = 40f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(reference, width / 2f, refY, refPaint)

        val trPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.subtleColor
            textSize = 27f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            letterSpacing = 0.16f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(translationCode.uppercase(Locale.ROOT), width / 2f, refY + 46f, trPaint)

        // Subtle footer tag for Story format
        if (aspectRatio == ShareCardAspectRatio.STORY_9_16) {
            val footPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = style.subtleColor
                alpha = 160
                textSize = 22f
                letterSpacing = 0.14f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("SCRIPTURE · STUDY · REFLECTION", width / 2f, height - 128f, footPaint)
        }

        // Save PNG to cache/shares and share via FileProvider
        val shareDir = File(context.cacheDir, "shares").apply { mkdirs() }
        val file = File(shareDir, "oria_scripture_${System.currentTimeMillis()}.png")
        file.outputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 96, out)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, formatCleanQuote(quote, reference, translationCode))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Scripture Card"))
    }

    fun exportNotesMarkdown(context: Context, notes: List<NoteEntity>) {
        val sb = StringBuilder("# ORIA Study Notes\n\n")
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        notes.forEach { n ->
            sb.append("## ").append(n.title).append('\n')
            val ref = listOfNotNull(
                n.bookName?.let { "$it ${n.chapterNumber ?: ""}${if (n.verseNumber != null) ":${n.verseNumber}" else ""}" },
                n.translationCode
            ).joinToString(" ")
            sb.append("_Type: ${n.noteType}")
            if (ref.isNotBlank()) sb.append(" · $ref")
            sb.append(" · Updated: ${fmt.format(Date(n.updatedAt))}_\n\n")
            sb.append(n.body).append('\n')
            if (n.tags.isNotBlank()) sb.append("\nTags: ${n.tags}\n")
            if (n.attachedReferences.isNotBlank()) sb.append("References: ${n.attachedReferences.replace("|", ", ")}\n")
            sb.append("\n---\n\n")
        }
        shareExportFile(context, "oria_notes.md", "text/markdown", sb.toString(), "Export Notes")
    }

    fun exportBookmarksMarkdown(context: Context, bookmarks: List<BookmarkEntity>, folderNames: Map<Long, String>) {
        val sb = StringBuilder("# ORIA Bookmarks\n\n")
        bookmarks.forEach { b ->
            val range = if (b.endVerseNumber != null && b.endVerseNumber > b.verseNumber) {
                "${b.verseNumber}-${b.endVerseNumber}"
            } else b.verseNumber.toString()
            val folder = b.folderId?.let { folderNames[it] } ?: "General"
            sb.append("- **${b.bookName} ${b.chapterNumber}:$range (${b.translationCode})** _[$folder · ${b.bookmarkType}]_\n")
            if (b.label.isNotBlank()) sb.append("  Label: ${b.label}\n")
            if (b.description.isNotBlank()) sb.append("  Note: ${b.description}\n")
            sb.append("  > ${b.verseText}\n\n")
        }
        shareExportFile(context, "oria_bookmarks.md", "text/markdown", sb.toString(), "Export Bookmarks")
    }

    fun exportHighlightsMarkdown(context: Context, highlights: List<HighlightEntity>) {
        val sb = StringBuilder("# ORIA Highlights\n\n")
        val grouped = highlights.groupBy { it.bookName }
        grouped.forEach { (book, items) ->
            sb.append("## $book\n\n")
            items.sortedWith(compareBy({ it.chapterNumber }, { it.verseNumber })).forEach { h ->
                val colorLabel = h.customColorHex?.let { "#${it.toString(16).uppercase()}" } ?: h.colorKey
                sb.append("- **${h.bookName} ${h.chapterNumber}:${h.verseNumber}** (${h.translationCode} · $colorLabel)\n")
                sb.append("  > ${h.verseText}\n\n")
            }
        }
        shareExportFile(context, "oria_highlights.md", "text/markdown", sb.toString(), "Export Highlights")
    }

    private fun shareExportFile(
        context: Context,
        filename: String,
        mimeType: String,
        content: String,
        chooserTitle: String
    ) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, filename)
        file.writeText(content, Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, content.take(4000))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }
}

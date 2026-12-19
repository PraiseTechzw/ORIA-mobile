package com.example.domain.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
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

enum class ShareCardStyle(
    val label: String,
    val bgTop: Int,
    val bgBottom: Int,
    val textColor: Int,
    val accentColor: Int,
    val subtleColor: Int
) {
    IVORY("Ivory", 0xFFF5F1E8.toInt(), 0xFFE5DDD0.toInt(), 0xFF23201C.toInt(), 0xFF9C7638.toInt(), 0xFF6E655A.toInt()),
    SEPIA("Parchment", 0xFFF6ECD5.toInt(), 0xFFE2CFA8.toInt(), 0xFF33261A.toInt(), 0xFF8C5B27.toInt(), 0xFF725A42.toInt()),
    CHARCOAL("Charcoal", 0xFF272C33.toInt(), 0xFF171A1F.toInt(), 0xFFECE7DF.toInt(), 0xFFCFA75E.toInt(), 0xFFA59E92.toInt()),
    OBSIDIAN("Gold Night", 0xFF0E0F12.toInt(), 0xFF000000.toInt(), 0xFFF4EFE6.toInt(), 0xFFD9B266.toInt(), 0xFF9B9488.toInt())
}

object ScriptureShareHelper {

    fun sharePlainText(context: Context, text: String, chooserTitle: String = "Share Scripture") {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    fun renderAndShareImageCard(
        context: Context,
        quote: String,
        reference: String,
        translationCode: String,
        style: ShareCardStyle
    ) {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                style.bgTop, style.bgBottom,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Subtle inset double frame
        val framePaint = Paint().apply {
            this.color = style.accentColor
            alpha = 85
            this.style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRoundRect(68f, 68f, width - 68f, height - 68f, 44f, 44f, framePaint)

        val innerPaint = Paint().apply {
            this.color = style.accentColor
            alpha = 38
            this.style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        canvas.drawRoundRect(88f, 88f, width - 88f, height - 88f, 34f, 34f, innerPaint)

        // Top Wordmark
        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = style.accentColor
            textSize = 36f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            letterSpacing = 0.28f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("ORIA", width / 2f, 190f, brandPaint)

        // Decorative rule
        val rulePaint = Paint().apply {
            this.color = style.accentColor
            alpha = 180
            strokeWidth = 3f
        }
        canvas.drawLine(width / 2f - 48f, 224f, width / 2f + 48f, 224f, rulePaint)

        // Scripture Quote
        val textSizePx = when {
            quote.length > 360 -> 40f
            quote.length > 220 -> 48f
            quote.length > 120 -> 58f
            else -> 68f
        }
        val quotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = style.textColor
            textSize = textSizePx
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        val maxTextWidth = width - 220
        val quoteLayout = StaticLayout.Builder
            .obtain("“$quote”", 0, quote.length + 2, quotePaint, maxTextWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(14f, 1.18f)
            .build()

        val quoteTop = ((height - quoteLayout.height) / 2f - 28f).coerceAtLeast(280f)
        canvas.save()
        canvas.translate(110f, quoteTop)
        quoteLayout.draw(canvas)
        canvas.restore()

        // Reference + Translation
        val refY = (quoteTop + quoteLayout.height + 86f).coerceAtMost(height - 200f)
        canvas.drawLine(width / 2f - 36f, refY - 40f, width / 2f + 36f, refY - 40f, rulePaint)

        val refPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = style.accentColor
            textSize = 40f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(reference, width / 2f, refY, refPaint)

        val trPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = style.subtleColor
            textSize = 28f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            letterSpacing = 0.14f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(translationCode.uppercase(), width / 2f, refY + 46f, trPaint)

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
            putExtra(Intent.EXTRA_TEXT, "\"$quote\" — $reference ($translationCode)")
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

package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import java.util.Calendar

data class DailyWidgetVerse(
    val reference: String,
    val text: String,
    val usfmCode: String,
    val chapter: Int,
    val verse: Int,
    val translationCode: String = "KJV"
)

data class WidgetLayoutConfig(
    val showHeaderLabel: Boolean,
    val verseTextSizeSp: Float,
    val refTextSizeSp: Float,
    val maxLines: Int
)

/**
 * Battery-efficient offline Daily Verse home screen widget.
 * Uses verified public-domain KJV verses, adapts typography & line count when resized,
 * and deep-links straight into ORIA's Bible reader on tap.
 */
class OriaVerseWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val daily = verseForDayOfYear(Calendar.getInstance().get(Calendar.DAY_OF_YEAR))
        for (widgetId in appWidgetIds) {
            val options = appWidgetManager.getAppWidgetOptions(widgetId)
            updateWidgetView(context, appWidgetManager, widgetId, daily, options)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        val daily = verseForDayOfYear(Calendar.getInstance().get(Calendar.DAY_OF_YEAR))
        updateWidgetView(context, appWidgetManager, appWidgetId, daily, newOptions)
    }

    private fun updateWidgetView(
        context: Context,
        appWidgetManager: AppWidgetManager,
        widgetId: Int,
        daily: DailyWidgetVerse,
        options: Bundle?
    ) {
        val minWidthDp = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250) ?: 250
        val minHeightDp = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110) ?: 110
        val layout = computeWidgetLayoutConfig(minWidthDp, minHeightDp)

        val views = RemoteViews(context.packageName, R.layout.widget_daily_verse).apply {
            setViewVisibility(
                R.id.widget_header_label,
                if (layout.showHeaderLabel) View.VISIBLE else View.GONE
            )
            setTextViewText(R.id.widget_verse_text, "\"${daily.text}\"")
            setTextViewTextSize(R.id.widget_verse_text, TypedValue.COMPLEX_UNIT_SP, layout.verseTextSizeSp)
            setInt(R.id.widget_verse_text, "setMaxLines", layout.maxLines)
            setTextViewText(R.id.widget_verse_ref, "${daily.reference} · ${daily.translationCode}")
            setTextViewTextSize(R.id.widget_verse_ref, TypedValue.COMPLEX_UNIT_SP, layout.refTextSizeSp)

            val deepLink = Uri.parse("oria://bible/${daily.usfmCode}/${daily.chapter}/${daily.verse}")
            val intent = Intent(context, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                data = deepLink
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                widgetId,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            setOnClickPendingIntent(R.id.widget_root, pendingIntent)
        }
        appWidgetManager.updateAppWidget(widgetId, views)
    }

    companion object {
        val curatedPool: List<DailyWidgetVerse> = listOf(
            DailyWidgetVerse("Psalm 23:1", "The LORD is my shepherd; I shall not want.", "PSA", 23, 1),
            DailyWidgetVerse("John 3:16", "For God so loved the world, that he gave his only begotten Son, that whosoever believeth in him should not perish, but have everlasting life.", "JHN", 3, 16),
            DailyWidgetVerse("Proverbs 3:5-6", "Trust in the LORD with all thine heart; and lean not unto thine own understanding.", "PRO", 3, 5),
            DailyWidgetVerse("Joshua 1:9", "Be strong and of a good courage; be not afraid, neither be thou dismayed: for the LORD thy God is with thee whithersoever thou goest.", "JOS", 1, 9),
            DailyWidgetVerse("Psalm 119:105", "Thy word is a lamp unto my feet, and a light unto my path.", "PSA", 119, 105),
            DailyWidgetVerse("Romans 8:28", "And we know that all things work together for good to them that love God, to them who are the called according to his purpose.", "ROM", 8, 28),
            DailyWidgetVerse("Philippians 4:6", "Be careful for nothing; but in every thing by prayer and supplication with thanksgiving let your requests be made known unto God.", "PHP", 4, 6),
            DailyWidgetVerse("Isaiah 40:31", "But they that wait upon the LORD shall renew their strength; they shall mount up with wings as eagles.", "ISA", 40, 31),
            DailyWidgetVerse("Matthew 11:28", "Come unto me, all ye that labour and are heavy laden, and I will give you rest.", "MAT", 11, 28),
            DailyWidgetVerse("Lamentations 3:22-23", "It is of the LORD'S mercies that we are not consumed, because his compassions fail not. They are new every morning.", "LAM", 3, 22),
            DailyWidgetVerse("Psalm 46:1", "God is our refuge and strength, a very present help in trouble.", "PSA", 46, 1),
            DailyWidgetVerse("1 Corinthians 13:4", "Charity suffereth long, and is kind; charity envieth not; charity vaunteth not itself, is not puffed up.", "1CO", 13, 4),
            DailyWidgetVerse("John 14:27", "Peace I leave with you, my peace I give unto you: not as the world giveth, give I unto you.", "JHN", 14, 27),
            DailyWidgetVerse("Micah 6:8", "What doth the LORD require of thee, but to do justly, and to love mercy, and to walk humbly with thy God?", "MIC", 6, 8)
        )

        fun verseForDayOfYear(dayOfYear: Int): DailyWidgetVerse {
            val safeIdx = ((dayOfYear.coerceAtLeast(1) - 1) % curatedPool.size + curatedPool.size) % curatedPool.size
            return curatedPool[safeIdx]
        }

        fun computeWidgetLayoutConfig(minWidthDp: Int, minHeightDp: Int): WidgetLayoutConfig = when {
            minHeightDp < 100 || minWidthDp < 180 -> WidgetLayoutConfig(
                showHeaderLabel = minWidthDp >= 180,
                verseTextSizeSp = 12f,
                refTextSizeSp = 10f,
                maxLines = 3
            )
            minHeightDp >= 200 -> WidgetLayoutConfig(
                showHeaderLabel = true,
                verseTextSizeSp = 17f,
                refTextSizeSp = 12f,
                maxLines = 8
            )
            else -> WidgetLayoutConfig(
                showHeaderLabel = true,
                verseTextSizeSp = 14f,
                refTextSizeSp = 11f,
                maxLines = 5
            )
        }
    }
}

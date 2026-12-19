package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.domain.ai.isRecaptchaSiteKeyConfigured
import com.example.widget.OriaVerseWidgetProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsAndWidgetTest {

    @Test
    fun `recaptcha site key resource is configured for release App Check`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertTrue(
            "Expected recaptcha_site_key string resource to be non-blank",
            isRecaptchaSiteKeyConfigured(context)
        )
    }

    @Test
    fun `widget layout adapts cleanly across narrow, standard, and tall bounds`() {
        val narrow = OriaVerseWidgetProvider.computeWidgetLayoutConfig(minWidthDp = 140, minHeightDp = 90)
        assertFalse(narrow.showHeaderLabel)
        assertEquals(12f, narrow.verseTextSizeSp)
        assertEquals(3, narrow.maxLines)

        val shortWide = OriaVerseWidgetProvider.computeWidgetLayoutConfig(minWidthDp = 250, minHeightDp = 85)
        assertTrue(shortWide.showHeaderLabel)
        assertEquals(12f, shortWide.verseTextSizeSp)
        assertEquals(3, shortWide.maxLines)

        val standard = OriaVerseWidgetProvider.computeWidgetLayoutConfig(minWidthDp = 250, minHeightDp = 120)
        assertTrue(standard.showHeaderLabel)
        assertEquals(14f, standard.verseTextSizeSp)
        assertEquals(5, standard.maxLines)

        val tall = OriaVerseWidgetProvider.computeWidgetLayoutConfig(minWidthDp = 300, minHeightDp = 220)
        assertTrue(tall.showHeaderLabel)
        assertEquals(17f, tall.verseTextSizeSp)
        assertEquals(8, tall.maxLines)
    }

    @Test
    fun `daily widget verse pool wraps safely and has valid deep link coordinates`() {
        val poolSize = OriaVerseWidgetProvider.curatedPool.size
        assertTrue(poolSize >= 10)
        assertEquals(
            OriaVerseWidgetProvider.verseForDayOfYear(1),
            OriaVerseWidgetProvider.verseForDayOfYear(1 + poolSize)
        )
        assertEquals(
            OriaVerseWidgetProvider.verseForDayOfYear(1),
            OriaVerseWidgetProvider.verseForDayOfYear(0)
        )
        OriaVerseWidgetProvider.curatedPool.forEach { entry ->
            assertTrue("Expected non-blank reference", entry.reference.isNotBlank())
            assertTrue("Expected non-blank verse text", entry.text.isNotBlank())
            assertEquals("Expected 3-letter USFM code for ${entry.reference}", 3, entry.usfmCode.length)
            assertTrue(entry.chapter >= 1)
            assertTrue(entry.verse >= 1)
        }
    }
}

package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.core.components.NeumorphicBottomNavigation
import com.example.core.components.OriaNavTab
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.OriaThemeMode
import com.example.domain.bible.BibleSearchEngine
import com.example.domain.plans.DailyVerseReminderConfig
import com.example.domain.plans.DailyVerseReminderPrefs
import com.example.domain.reference.LexiconLanguage
import com.example.domain.reference.StrongsLexiconData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OriaCriticalJourneysTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `bottom navigation renders AI Bible custom icon tab and navigates`() {
        var navigatedTo: OriaNavTab? = null
        assertNotNull("Expected custom drawable icon on AI Bible nav tab", OriaNavTab.AI.customDrawableRes)

        composeRule.setContent {
            OriaTheme(themeMode = OriaThemeMode.LIGHT) {
                NeumorphicBottomNavigation(
                    currentRoute = OriaNavTab.HOME.route,
                    onNavigate = { navigatedTo = it }
                )
            }
        }

        composeRule.onNodeWithText("Home").assertIsDisplayed()
        composeRule.onNodeWithText("Bible").assertIsDisplayed()
        composeRule.onNodeWithText("Study").assertIsDisplayed()
        composeRule.onNodeWithText("AI Bible").assertIsDisplayed()
        composeRule.onNodeWithText("Profile").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_ai").performClick()
        assertEquals(OriaNavTab.AI, navigatedTo)
    }

    @Test
    fun `strongs lexicon searches Hebrew and Greek roots accurately`() {
        val all = StrongsLexiconData.search("")
        assertTrue("Expected curated Strong's entries", all.size >= 24)

        val hesed = StrongsLexiconData.search("H2617")
        assertEquals(1, hesed.size)
        assertEquals("chesed", hesed.first().transliteration)
        assertEquals(LexiconLanguage.HEBREW, hesed.first().language)

        val agape = StrongsLexiconData.search("agape", LexiconLanguage.GREEK)
        assertEquals(1, agape.size)
        assertEquals("G26", agape.first().strongsNumber)

        val onlyHebrew = StrongsLexiconData.search("", LexiconLanguage.HEBREW)
        assertTrue(onlyHebrew.isNotEmpty() && onlyHebrew.all { it.language == LexiconLanguage.HEBREW })

        val onlyGreek = StrongsLexiconData.search("", LexiconLanguage.GREEK)
        assertTrue(onlyGreek.isNotEmpty() && onlyGreek.all { it.language == LexiconLanguage.GREEK })
    }

    @Test
    fun `daily verse reminder preferences persist and clamp bounds`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyVerseReminderPrefs.write(
            context,
            DailyVerseReminderConfig(enabled = true, hour = 6, minute = 45)
        )
        val saved = DailyVerseReminderPrefs.read(context)
        assertTrue(saved.enabled)
        assertEquals(6, saved.hour)
        assertEquals(45, saved.minute)
        assertEquals("06:45", saved.formattedTime)

        DailyVerseReminderPrefs.write(
            context,
            DailyVerseReminderConfig(enabled = false, hour = 29, minute = -5)
        )
        val clamped = DailyVerseReminderPrefs.read(context)
        assertEquals(23, clamped.hour)
        assertEquals(0, clamped.minute)
        assertEquals("23:00", clamped.formattedTime)
    }

    @Test
    fun `search reference parser resolves single verse, range, and chapter queries`() {
        val jn316 = BibleSearchEngine.parseReference("John 3:16")
        assertNotNull(jn316)
        assertEquals("JHN", jn316?.usfmCode)
        assertEquals(3, jn316?.chapterNumber)
        assertEquals(16, jn316?.startVerse)

        val range = BibleSearchEngine.parseReference("Rom 8:28-30")
        assertNotNull(range)
        assertEquals("ROM", range?.usfmCode)
        assertEquals(8, range?.chapterNumber)
        assertEquals(28, range?.startVerse)
        assertEquals(30, range?.endVerse)

        val psalm = BibleSearchEngine.parseReference("Ps 23")
        assertNotNull(psalm)
        assertEquals("PSA", psalm?.usfmCode)
        assertEquals(23, psalm?.chapterNumber)
    }
}

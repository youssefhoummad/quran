package com.yousef.quran

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.junit.runners.model.Statement
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog

/** The app opens on the mushaf alone; a light tap brings the chrome and the word's explanation together. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ChromeHiddenTest {

    @get:Rule(order = 0)
    val prefs: TestRule = TestRule { base: Statement, _: Description ->
        object : Statement() {
            override fun evaluate() {
                PageLinesProbe.lines.clear(); PageLinesProbe.pageFirst.clear(); PageLinesProbe.pageLast.clear()
                ApplicationProvider.getApplicationContext<Context>()
                    .getSharedPreferences("quran_settings", Context.MODE_PRIVATE).edit()
                    .putInt("last_page", 44).putInt("last_surah", 3).putInt("last_ayah", 1)
                    .putInt("last_hizb", 3).putString("last_mode", "الصفحة").putString("scroll_mode", "vertical")
                    .commit()
                base.evaluate()
            }
        }
    }

    @get:Rule(order = 1)
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun chromeHiddenAtStartAndShownByATap() {
        rule.mainClock.autoAdvance = true
        val d = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < d && PageLinesProbe.lines[44] == null) { Thread.sleep(20); rule.waitForIdle() }

        val barAtStart = rule.onAllNodesWithText("الحزب", substring = true).fetchSemanticsNodes().size
        val pageCaptionAtStart = rule.onAllNodesWithText("لصفحة", substring = true).fetchSemanticsNodes().size
        println("CHROME atStart bar=$barAtStart pageCaption=$pageCaptionAtStart")

        // One light tap toggles the controls: it shows them and opens no window at all.
        rule.onRoot().performTouchInput { click(Offset(330f, 620f)) }
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(500); rule.waitForIdle()
        val barAfter = rule.onAllNodesWithText("الحزب", substring = true).fetchSemanticsNodes().size
        val openedByTap = ShadowDialog.getLatestDialog()?.isShowing == true
        // A second tap puts them away again.
        rule.onRoot().performTouchInput { click(Offset(330f, 620f)) }
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(500); rule.waitForIdle()
        val barAfterSecond = rule.onAllNodesWithText("الحزب", substring = true).fetchSemanticsNodes().size
        println("CHROME afterTap opened=$openedByTap bar=$barAfter afterSecondTap=$barAfterSecond")

        org.junit.Assert.assertEquals("the bottom bar is hidden at start", 0, barAtStart)
        org.junit.Assert.assertEquals("the page caption is hidden at start", 0, pageCaptionAtStart)
        org.junit.Assert.assertTrue("a light tap brings the bottom bar", barAfter > 0)
        org.junit.Assert.assertFalse("a light tap opens no window", openedByTap)
        org.junit.Assert.assertEquals("a second light tap hides it again", 0, barAfterSecond)
    }
}

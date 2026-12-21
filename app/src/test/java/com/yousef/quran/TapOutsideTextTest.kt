package com.yousef.quran

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onAllNodesWithText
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

/**
 * A tap that lands in the page's empty margin, past the end of the last line, has no letter under it.
 * It used to resolve to a text offset equal to the text length, which has no bounding box and threw;
 * the reader must survive it and keep drawing.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TapOutsideTextTest {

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
    fun aTapInTheEmptyMarginDoesNotThrow() {
        rule.mainClock.autoAdvance = true
        val d = System.currentTimeMillis() + 60_000
        // Any page, not page 44: the reader lands on the page that holds the saved verse (3:1), which is page 50.
        while (System.currentTimeMillis() < d && PageLinesProbe.lines.isEmpty()) { Thread.sleep(20); rule.waitForIdle() }
        val drawn = PageLinesProbe.lines.values.maxOrNull() ?: 0
        println("TAPMARGIN linesKeys=${PageLinesProbe.lines.keys.sorted()} footerPage=${PageLinesProbe.footerPage}")
        org.junit.Assert.assertTrue("the page is drawn before the tap (keys=${PageLinesProbe.lines.keys.sorted()})", drawn > 0)

        // The bottom of the viewport, below the last line of the page: no letter there. Each of these
        // taps has to toggle the controls and must not throw.
        val barBefore = rule.onAllNodesWithText("الحزب", substring = true).fetchSemanticsNodes().size
        for (pt in listOf(Offset(200f, 1500f), Offset(600f, 1520f), Offset(1000f, 1480f))) {
            rule.onAllNodes(isRoot()).onFirst().performTouchInput { click(pt) }
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(300); rule.waitForIdle()
        }
        val barAfter = rule.onAllNodesWithText("الحزب", substring = true).fetchSemanticsNodes().size
        println("MARGIN linesAfter=${PageLinesProbe.lines.values.maxOrNull()} barBefore=$barBefore barAfter=$barAfter")
        org.junit.Assert.assertTrue("the page is still drawn after taps in the margin",
            (PageLinesProbe.lines.values.maxOrNull() ?: 0) > 0)
        // Three taps is an odd number, so the controls end up the opposite of how they were found,
        // whichever state the page happened to be in.
        org.junit.Assert.assertNotEquals(
            "three margin taps flip the controls", barBefore > 0, barAfter > 0)
    }
}

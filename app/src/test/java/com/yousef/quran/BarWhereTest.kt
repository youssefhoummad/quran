package com.yousef.quran

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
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

/** Where is the bar while a window is open? Numbers only, no bitmaps, so it cannot be killed for memory. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BarWhereTest {

    @get:Rule(order = 0)
    val prefs: TestRule = TestRule { base: Statement, _: Description ->
        object : Statement() {
            override fun evaluate() {
                PageLinesProbe.lines.clear(); PageLinesProbe.pageFirst.clear(); PageLinesProbe.pageLast.clear()
                WindowProbe.forcedNavInsetDp = 24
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

    private fun report(tag: String) {
        val bar = rule.onAllNodesWithText("للصفحة", substring = true).fetchSemanticsNodes().size
        println("BARWHERE $tag barCaptionNodes=$bar barTopY=${WindowProbe.barTopY} barHeightPx=${BarMetrics.heightPx} " +
            "surfaceBottom=${WindowProbe.surfaceBottom} navInset=${WindowProbe.navInset} dialog=${ShadowDialog.getLatestDialog() != null}")
    }

    @Test
    fun whereIsTheBar() {
        rule.mainClock.autoAdvance = true
        val d = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < d && PageLinesProbe.lines[44] == null) { Thread.sleep(20); rule.waitForIdle() }
        report("onOpen")
        for (pt in listOf(Offset(200f, 520f), Offset(330f, 620f), Offset(480f, 700f), Offset(250f, 800f))) {
            rule.onAllNodes(androidx.compose.ui.test.isRoot())[0].performTouchInput { click(pt) }
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(400); rule.waitForIdle()
            if (rule.onAllNodesWithText("للصفحة", substring = true).fetchSemanticsNodes().isNotEmpty()) break
        }
        report("afterReveal")
        rule.onAllNodesWithText("الحزب", substring = true)[0].performClick()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        report("hizbOpen")
        rule.onAllNodesWithText("للصفحة", substring = true)[0].performClick()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        report("pageOpen")
    }
}

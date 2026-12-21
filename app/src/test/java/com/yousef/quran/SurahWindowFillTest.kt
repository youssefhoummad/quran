package com.yousef.quran

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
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
import java.io.File
import java.io.FileOutputStream

/**
 * The surah window's list fills the space between the header and the bar: the row it stops on sits against the bar,
 * with no reserved strip where the search box used to be. Measured on screen, and rendered at the end of the list so
 * the gap can be seen (or seen to be gone).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SurahWindowFillTest {

    @get:Rule(order = 0)
    val prefs: TestRule = TestRule { base: Statement, _: Description ->
        object : Statement() {
            override fun evaluate() {
                PageLinesProbe.lines.clear(); PageLinesProbe.pageFirst.clear(); PageLinesProbe.pageLast.clear()
                BarProbe.reset()
                WindowProbe.barTopY = -1f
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

    private fun shot(name: String) {
        val dv = ShadowDialog.getLatestDialog()?.window?.decorView ?: rule.activity.window.decorView ?: rule.activity.window.decorView
        val bmp = android.graphics.Bitmap.createBitmap(dv.width.coerceAtLeast(1), dv.height.coerceAtLeast(1), android.graphics.Bitmap.Config.ARGB_8888)
        dv.draw(android.graphics.Canvas(bmp))
        FileOutputStream(File("/downloads/$name")).use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun revealChrome() {
        for (pt in listOf(Offset(200f, 520f), Offset(330f, 620f), Offset(480f, 700f), Offset(250f, 800f))) {
            rule.onRoot().performTouchInput { click(pt) }
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(400); rule.waitForIdle()
            if (rule.onAllNodesWithText("الحزب", substring = true).fetchSemanticsNodes().isNotEmpty()) break
        }
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(700); rule.waitForIdle()
    }

    private fun waitForFirstPage() {
        rule.mainClock.autoAdvance = true
        val d = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < d && PageLinesProbe.lines[44] == null) { Thread.sleep(20); rule.waitForIdle() }
    }

    /** The lowest row edge on screen: the rows carry a مكية/مدنية badge, which nothing else in the window has. */
    private fun lowestRowBottom(): Float {
        val nodes = rule.onAllNodesWithText("مكية", substring = true).fetchSemanticsNodes() +
            rule.onAllNodesWithText("مدنية", substring = true).fetchSemanticsNodes()
        assertTrue("surah rows are on screen", nodes.isNotEmpty())
        return nodes.maxOf { it.boundsInRoot.bottom }
    }

    @Test
    fun theListReachesTheBar() {
        waitForFirstPage()
        revealChrome()
        rule.mainClock.advanceTimeBy(900); rule.waitForIdle()

        // The tab caption is exactly «سورة»; a substring match would find the surah name on the page first.
        rule.onAllNodesWithText("سورة")[0].performClick()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        shot("render-0.1.80-surah-window-open.png")

        val lastBottom = lowestRowBottom()
        val barTop = WindowProbe.barTopY
        val density = rule.activity.resources.displayMetrics.density
        val gapDp = (barTop - lastBottom) / density
        println("SURAH lastRowBottom=$lastBottom barTop=$barTop gapDp=$gapDp")
        assertTrue("the bar was measured (barTop=$barTop)", barTop > 0f)
        assertTrue("the rows reach the bar, with no reserved strip (gap ${gapDp}dp)", gapDp <= 6f)
        shot("render-0.1.80-surah-window-end.png")
    }
}

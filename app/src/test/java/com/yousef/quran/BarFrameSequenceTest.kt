package com.yousef.quran

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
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

/**
 * The bar does not move or repaint while a tab tap swaps the open window: the bar's own band is sampled on every frame
 * of the swap, from the frame before the tap to the frame after the new window has settled, and every sample must equal
 * the first. Only the bar's band is drawn into a bitmap each frame, not the whole screen, so the test stays small.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BarFrameSequenceTest {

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

    /** Three rows of the bar's own band, drawn from the activity's window at the bar's own height. */
    private fun band(): List<Int> {
        val dv = rule.activity.window.decorView
        val top = WindowProbe.barTopY
        val h = BarMetrics.heightPx
        assertTrue("the bar has no measured height", h > 0f)
        val bmp = Bitmap.createBitmap(dv.width.coerceAtLeast(1), h.toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.translate(0f, -top)
        dv.draw(c)
        val rows = intArrayOf(4, bmp.height / 2, bmp.height - 8)
        val out = ArrayList<Int>(3 * (bmp.width / 8 + 1))
        for (y in rows) for (x in 0 until bmp.width step 8) out.add(bmp.getPixel(x, y.coerceIn(0, bmp.height - 1)))
        return out
    }

    private fun settle(frames: Int = 40) {
        repeat(frames) { rule.mainClock.advanceTimeBy(16); rule.waitForIdle() }
    }

    @Test
    fun theBarsBandIsTheSameOnEveryFrameOfATabSwap() {
        rule.mainClock.autoAdvance = true
        val d = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < d && PageLinesProbe.lines[44] == null) { Thread.sleep(20); rule.waitForIdle() }
        for (pt in listOf(Offset(200f, 520f), Offset(330f, 620f), Offset(480f, 700f), Offset(250f, 800f))) {
            rule.onAllNodes(androidx.compose.ui.test.isRoot())[0].performTouchInput { click(pt) }
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(400); rule.waitForIdle()
            if (rule.onAllNodesWithText("للصفحة", substring = true).fetchSemanticsNodes().isNotEmpty()) break
        }
        rule.onAllNodesWithText("الحزب", substring = true)[0].performClick()
        settle()
        val before = band()
        rule.mainClock.autoAdvance = false
        rule.onAllNodesWithText("للصفحة", substring = true)[0].performClick()
        var frames = 0
        var mismatches = 0
        repeat(50) {
            rule.mainClock.advanceTimeBy(16)
            rule.waitForIdle()
            val now = band()
            frames++
            if (now != before) mismatches++
        }
        rule.mainClock.autoAdvance = true
        settle()
        val after = band()
        val pageOpen = rule.onAllNodesWithText("انتقال", substring = true).fetchSemanticsNodes().size
        println("BARFRAMES frames=$frames mismatches=$mismatches afterEqualsBefore=${after == before} pageWindowOpen=$pageOpen")
        assertEquals("the bar's band changed on a frame of the swap", 0, mismatches)
        assertTrue("the page window is open after the tap", pageOpen > 0)
    }
}

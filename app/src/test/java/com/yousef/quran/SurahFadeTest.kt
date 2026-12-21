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
 * The surah list's edges: rows fade into the sheet's own fill at the bottom (against the bar) and at the top (against
 * the header) instead of being sliced, and the last row still reaches the bar at the end of the list. Renders of the
 * window mid-scroll and at the very end are written for the eye.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SurahFadeTest {

    @get:Rule(order = 0)
    val prefs: TestRule = TestRule { base: Statement, _: Description ->
        object : Statement() {
            override fun evaluate() {
                PageLinesProbe.lines.clear(); PageLinesProbe.pageFirst.clear(); PageLinesProbe.pageLast.clear()
                BarProbe.reset(); WindowProbe.barTopY = -1f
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

    /** The darkest pixel in a horizontal band of the dialog, as a 0..255 luminance. */
    private fun darkestInBand(top: Int, bottom: Int): Int {
        val dv = ShadowDialog.getLatestDialog()?.window?.decorView ?: rule.activity.window.decorView ?: return 255
        val bmp = android.graphics.Bitmap.createBitmap(dv.width, dv.height, android.graphics.Bitmap.Config.ARGB_8888)
        dv.draw(android.graphics.Canvas(bmp))
        var darkest = 255
        var y = top.coerceAtLeast(0)
        while (y < bottom && y < bmp.height) {
            var x = bmp.width / 6
            while (x < bmp.width * 5 / 6) {
                val c = bmp.getPixel(x, y)
                val lum = (android.graphics.Color.red(c) * 299 + android.graphics.Color.green(c) * 587 + android.graphics.Color.blue(c) * 114) / 1000
                if (lum < darkest) darkest = lum
                x += 3
            }
            y += 3
        }
        return darkest
    }

    @Test
    fun theListEdgesFadeIntoTheSheet() {
        waitForFirstPage()
        revealChrome()
        rule.mainClock.advanceTimeBy(900); rule.waitForIdle()

        rule.onAllNodesWithText("سورة")[0].performClick()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        // The window opens centred on the current surah: a mid-scroll position.
        shot("render-0.1.82-surah-mid.png")

        val barTop = WindowProbe.barTopY
        assertTrue("the bar was measured (barTop=$barTop)", barTop > 0f)
        val density = rule.activity.resources.displayMetrics.density
        val low = darkestInBand((barTop - 18 * density).toInt(), (barTop - 2 * density).toInt())
        val high = darkestInBand((barTop - 60 * density).toInt(), (barTop - 44 * density).toInt())
        println("FADE low=$low high=$high")
        assertTrue("the row text and pills are washed out at the list's bottom edge (low=$low high=$high)", low - high >= 20)

        // To the very end of the list: the last row must still reach the bar.
        WindowProbe.surahScrollToken++
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(600); rule.waitForIdle()
        shot("render-0.1.82-surah-end.png")
        val rows = rule.onAllNodesWithText("مكية", substring = true).fetchSemanticsNodes() +
            rule.onAllNodesWithText("مدنية", substring = true).fetchSemanticsNodes()
        assertTrue("rows are on screen at the end of the list", rows.isNotEmpty())
        val lowest = rows.maxOf { it.boundsInRoot.bottom }
        val gapDp = (barTop - lowest) / density
        println("FADE endGapDp=$gapDp")
        assertTrue("the last row reaches the bar (gap ${gapDp}dp)", gapDp <= 29f)
    }
}

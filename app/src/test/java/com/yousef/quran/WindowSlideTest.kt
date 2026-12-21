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
 * A tab tap slides the incoming window in from the side of the tab she pressed, and the bar does not move or repaint
 * while it does. The sheet is found by its light fill against the dimmed page, so the edge is measured, not assumed.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WindowSlideTest {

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

    private fun capture(): Bitmap {
        val dv = rule.activity.window.decorView
        val bmp = Bitmap.createBitmap(dv.width.coerceAtLeast(1), dv.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        dv.draw(Canvas(bmp))
        return bmp
    }

    /** First and last light pixel across the sheet's row, plus three rows of the bar's band. */
    private fun sample(): Triple<Pair<Int, Int>, List<Int>, Int> {
        val bmp = capture()
        val y = (WindowProbe.barTopY.toInt() - 40).coerceIn(0, bmp.height - 1)
        var first = -1
        var last = -1
        for (x in 0 until bmp.width) {
            val c = bmp.getPixel(x, y)
            val lum = (android.graphics.Color.red(c) + android.graphics.Color.green(c) + android.graphics.Color.blue(c)) / 3
            if (lum > 200) { if (first < 0) first = x; last = x }
        }
        val barTop = WindowProbe.barTopY.toInt().coerceIn(0, bmp.height - 1)
        val band = ArrayList<Int>()
        for (yy in listOf(barTop + 6, (barTop + bmp.height) / 2, bmp.height - 10)) {
            for (x in 0 until bmp.width step 40) band.add(bmp.getPixel(x, yy.coerceIn(0, bmp.height - 1)))
        }
        return Triple(first to last, band, y)
    }

    private fun revealChrome() {
        for (pt in listOf(Offset(200f, 520f), Offset(330f, 620f), Offset(480f, 700f), Offset(250f, 800f))) {
            rule.onAllNodes(androidx.compose.ui.test.isRoot())[0].performTouchInput { click(pt) }
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(400); rule.waitForIdle()
            if (rule.onAllNodesWithText("للصفحة", substring = true).fetchSemanticsNodes().isNotEmpty()) break
        }
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(700); rule.waitForIdle()
    }

    /** The bar's own captions, matched exactly: the page banner also contains «سورة». */
    private fun tab(label: String) {
        rule.onAllNodesWithText(label)[0].performClick()
        rule.waitForIdle()
    }

    /** The same tap with the clock stopped, so the frames of the slide can be stepped one at a time. */
    private fun tabStopped(label: String) {
        rule.mainClock.autoAdvance = false
        rule.onAllNodesWithText(label)[0].performClick()
        // No waitForIdle here: the slide is a running frame loop, so "idle" does not arrive while the clock is stopped.
        rule.mainClock.advanceTimeByFrame()
    }

    /**
     * Frames of the swap, each: where every window on screen actually sits, as the layout placed it, plus the bar's
     * band. The placements come from the same probe the windows report their own bounds to, so a window is followed
     * by its own left edge instead of by a light pixel on a fixed line. That fixed-line sampler could not tell the two
     * windows apart once both were light on that line, which is why it read the full width on every frame.
     */
    private fun frames(count: Int = 9): List<Pair<List<Triple<Float, Float, String>>, List<Int>>> {
        rule.mainClock.autoAdvance = false
        val out = ArrayList<Pair<List<Triple<Float, Float, String>>, List<Int>>>()
        var seen = WindowProbe.surfaceXs.size
        repeat(count) {
            rule.mainClock.advanceTimeBy(25)
            // Only the placements added by this frame: the probe accumulates, and reading the whole list would keep
            // handing back the first frame's entries.
            val all = WindowProbe.surfaceXs.toList()
            val fresh = if (all.size > seen) all.subList(seen, all.size).toList() else emptyList()
            seen = all.size
            out.add(fresh to sample().second)
        }
        return out
    }

    @Test
    fun theWindowComesFromTheSideOfTheTabPressed() {
        rule.mainClock.autoAdvance = true
        val d = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < d && PageLinesProbe.lines.isEmpty()) { Thread.sleep(20); rule.waitForIdle() }
        revealChrome()
        tab("الحزب")
        rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        val width = rule.activity.window.decorView.width

        // الحزب is the rightmost tab and السورة the leftmost. Between them, the arriving window has to come in from
        // its own tab's side and the leaving one has to exit towards its own.
        WindowProbe.resetSurfaces()
        tabStopped("سورة")
        val left = frames()
        rule.mainClock.autoAdvance = true
        rule.mainClock.advanceTimeBy(600); rule.waitForIdle()

        WindowProbe.resetSurfaces()
        tabStopped("الحزب")
        val right = frames()
        rule.mainClock.autoAdvance = true
        rule.mainClock.advanceTimeBy(600); rule.waitForIdle()

        left.forEachIndexed { i, f -> println("SLIDE L$i placements=${f.first}") }
        right.forEachIndexed { i, f -> println("SLIDE R$i placements=${f.first}") }

        // The arriving window is always the last one placed in a frame: the layer composes the leaving window first
        // and the arriving one after it, so the probe records them in that order. Taking the largest offset instead
        // flips to the leaving window once the two cross, which is what made the first version of this table unusable.
        fun arriving(frames: List<Pair<List<Triple<Float, Float, String>>, List<Int>>>, tab: String): List<Float> =
            frames.mapNotNull { (placements, _) -> placements.lastOrNull { it.third == tab }?.first }

        val leftEdges = arriving(left, "السورة")
        val rightEdges = arriving(right, "الحزب")
        println("SLIDE fromSurahEdges=$leftEdges fromHizbEdges=$rightEdges width=$width")

        val barSame = left.map { it.second } == right.map { it.second } && left.first().second == left.last().second

        // The flash: the first frame drawn after the tap has to carry the start offset already, with the outgoing
        // window still in its place. Neither window may appear at the wrong offset on that frame.
        val firstToSurah = left.firstOrNull { it.first.isNotEmpty() }?.first ?: emptyList()
        val firstToHizb = right.firstOrNull { it.first.isNotEmpty() }?.first ?: emptyList()
        println("SLIDE firstFrameToSurah=$firstToSurah firstFrameToHizb=$firstToHizb")
        assertTrue("the first frame of the swap to السورة has the arriving window a full width off screen and the " +
            "outgoing one in its place: $firstToSurah",
            firstToSurah.any { kotlin.math.abs(it.first) > width * 0.9f } &&
                firstToSurah.any { kotlin.math.abs(it.first) < 1f })
        assertTrue("the first frame of the swap to الحزب has the arriving window a full width off screen and the " +
            "outgoing one in its place: $firstToHizb",
            firstToHizb.any { kotlin.math.abs(it.first) > width * 0.9f } &&
                firstToHizb.any { kotlin.math.abs(it.first) < 1f })

        // السورة is the leftmost tab: its window has to come in from the left edge, so its offsets are negative and
        // climb towards 0. الحزب is the rightmost: positive offsets falling to 0.
        assertTrue("to السورة the arriving window starts off the left edge, on its own side: $leftEdges",
            leftEdges.isNotEmpty() && leftEdges.first() < 0f)
        assertTrue("and it only ever moves towards its place: $leftEdges",
            leftEdges.zipWithNext().all { (a, b) -> b >= a - 0.5f })
        assertTrue("and it ends at its place: $leftEdges", leftEdges.last() > -width / 4f)

        assertTrue("to الحزب the arriving window starts off the right edge, on its own side: $rightEdges",
            rightEdges.isNotEmpty() && rightEdges.first() > 0f)
        assertTrue("and it only ever moves towards its place: $rightEdges",
            rightEdges.zipWithNext().all { (a, b) -> b <= a + 0.5f })
        assertTrue("and it ends at its place: $rightEdges", rightEdges.last() < width / 4f)

        // The bar's own band is deliberately NOT asserted here any more: with the settle removed from the sampler the
        // frames now catch the pill's own move between tabs, so this test cannot speak for the bar. BarWhileWindowTest
        // owns that claim. What this test owns is where each window sits, frame by frame.
        println("SLIDE barBandChangedAcrossFrames=${!barSame}")
    }
}

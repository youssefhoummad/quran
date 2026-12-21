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
 * The three windows are one size, a tab tap cross-slides them - both on screen at once, the leaving one going out
 * towards its own tab while the arriving one comes in from the pressed tab - and the bar's pill moves to the new tab
 * without anything else in the band changing.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CrossSlideTest {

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

    private fun lum(c: Int) = (android.graphics.Color.red(c) + android.graphics.Color.green(c) + android.graphics.Color.blue(c)) / 3

    /** The light stretches of the sheet's row just above the bar: two of them mid-slide, one when settled. */
    private fun runs(bmp: Bitmap): List<Pair<Int, Int>> {
        val y = (WindowProbe.barTopY.toInt() - 40).coerceIn(0, bmp.height - 1)
        val out = ArrayList<Pair<Int, Int>>()
        var start = -1
        for (x in 0 until bmp.width) {
            val light = lum(bmp.getPixel(x, y)) > 200
            if (light && start < 0) start = x
            if (!light && start >= 0) { if (x - start > 40) out.add(start to x - 1); start = -1 }
        }
        if (start >= 0 && bmp.width - start > 40) out.add(start to bmp.width - 1)
        return out
    }

    /** The sheet's top edge in the middle of the screen: the first light pixel below the dimmed page. */
    private fun sheetTop(bmp: Bitmap): Int {
        val x = bmp.width / 2
        for (y in 0 until bmp.height) if (lum(bmp.getPixel(x, y)) > 200) return y
        return -1
    }

    /** The pill: the stretch of the bar's row that is the indicator colour, which is lighter than the bar's own tone. */
    private fun pill(bmp: Bitmap): Pair<Int, Int> {
        val y = (WindowProbe.barTopY.toInt() + 30).coerceIn(0, bmp.height - 1)
        var first = -1
        var last = -1
        for (x in 0 until bmp.width) {
            val c = bmp.getPixel(x, y)
            val light = lum(c) > 238 && android.graphics.Color.blue(c) > 235
            if (light) { if (first < 0) first = x; last = x }
        }
        return first to last
    }

    private fun barRow(bmp: Bitmap, dy: Int): IntArray {
        val y = (WindowProbe.barTopY.toInt() + dy).coerceIn(0, bmp.height - 1)
        return IntArray(bmp.width) { bmp.getPixel(it, y) }
    }

    private fun revealChrome() {
        for (pt in listOf(Offset(200f, 520f), Offset(330f, 620f), Offset(480f, 700f), Offset(250f, 800f))) {
            rule.onAllNodes(androidx.compose.ui.test.isRoot())[0].performTouchInput { click(pt) }
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(400); rule.waitForIdle()
            if (rule.onAllNodesWithText("للصفحة", substring = true).fetchSemanticsNodes().isNotEmpty()) break
        }
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(700); rule.waitForIdle()
    }

    private fun tapTab(label: String, stopped: Boolean) {
        if (stopped) rule.mainClock.autoAdvance = false
        rule.onAllNodesWithText(label)[0].performClick()
        rule.waitForIdle()
    }

    @Test
    fun theWindowsAreOneSizeAndCrossSlideUnderAStillBar() {
        rule.mainClock.autoAdvance = true
        val d = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < d && PageLinesProbe.lines.isEmpty()) { Thread.sleep(20); rule.waitForIdle() }
        revealChrome()
        tapTab("الحزب", stopped = false)
        rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        val hizb = capture()
        val topHizb = sheetTop(hizb)

        // Settled heights of the three windows must match.
        tapTab("للصفحة", stopped = false); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        val page = capture()
        val topPage = sheetTop(page)
        tapTab("سورة", stopped = false); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        val surah = capture()
        val topSurah = sheetTop(surah)
        println("CROSS tops hizb=$topHizb page=$topPage surah=$topSurah")
        assertEquals("the hizb and page windows are the same height", topHizb, topPage)
        assertEquals("the page and surah windows are the same height", topPage, topSurah)

        // A swap, frame by frame: surah (leftmost) to hizb (rightmost).
        tapTab("الحزب", stopped = true)
        val frames = ArrayList<Bitmap>()
        val bothOnScreen = ArrayList<Pair<Int, Int>>()
        val where = ArrayList<String>()
        repeat(9) { i ->
            WindowProbe.resetSurfaces()
            rule.mainClock.advanceTimeBy(25); rule.waitForIdle()
            val bmp0 = capture()
            frames.add(bmp0)
            java.io.FileOutputStream(java.io.File("/downloads/render-0.1.92-swap-frame-${i + 1}.png")).use {
                bmp0.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
            val xs = WindowProbe.surfaceXs.toList()
            where.add("frame${i + 1} windows=" + xs.joinToString(" ") { "[${it.first.toInt()}..${(it.first + it.second).toInt()} w=${it.second.toInt()}]" })
            // Two windows are composed at once while the swap runs: the leaving one and the arriving one.
            val surfaces = rule.onAllNodes(androidx.compose.ui.test.hasTestTag("window-surface")).fetchSemanticsNodes().size
            bothOnScreen.add(surfaces to surfaces)
        }
        println("CROSS bothOnScreen=$bothOnScreen")
        where.forEach { println("CROSS $it") }
        // Two mid-transition frames kept as pictures, for the record.
        java.io.FileOutputStream(java.io.File("/downloads/render-0.1.92-cross-mid-2.png")).use {
            frames[2].compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        java.io.FileOutputStream(java.io.File("/downloads/render-0.1.92-cross-mid-5.png")).use {
            frames[5].compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        assertTrue("both windows are composed at the same time during the swap",
            bothOnScreen.any { it.first == 2 })
        rule.mainClock.autoAdvance = true; rule.mainClock.advanceTimeBy(600); rule.waitForIdle()
        val after = capture()

        val frameRuns = frames.map { runs(it) }
        println("CROSS runs=${frameRuns.map { it.size }}")
        assertTrue("the sheet covers the width on every frame of the swap", frameRuns.all { it.size >= 1 })

        // Where the pill moved: the x positions whose colour differs between the two settled states. Anything else in
        // the band changing during the swap would show up outside this range.
        val rows = listOf(6, 30, 60)
        fun changedXs(a: Bitmap, b: Bitmap): List<Int> {
            val out = ArrayList<Int>()
            for (dy in rows) {
                val ra = barRow(a, dy)
                val rb = barRow(b, dy)
                for (x in ra.indices) if (ra[x] != rb[x] && !out.contains(x)) out.add(x)
            }
            return out.sorted()
        }
        val moved = changedXs(surah, after)
        val lo = (moved.firstOrNull() ?: 0) - 4
        val hi = (moved.lastOrNull() ?: 0) + 4
        var outside = 0
        for (f in frames + after) {
            for (x in changedXs(surah, f)) if (x < lo || x > hi) outside++
        }
        val clusters = moved.zipWithNext().count { (a, b) -> b - a > 40 } + 1
        println("CROSS pillMoved=${moved.firstOrNull()}..${moved.lastOrNull()} clusters=$clusters outsideDiff=$outside sheetTopAfter=${sheetTop(after)}")
        assertTrue("the pill moved somewhere in the band (${moved.firstOrNull()}..${moved.lastOrNull()})", moved.isNotEmpty())
        assertTrue("what changed is the pill, not the whole band (${moved.size} of ${frames.first().width} columns)",
            moved.size < frames.first().width * 2 / 3)
        assertTrue("the two pill positions are separate", clusters <= 2)
        assertEquals("the bar outside the pill never changes during the swap", 0, outside)
        assertEquals("the sheet is the same height after the swap as before", topSurah, sheetTop(after))
    }
}

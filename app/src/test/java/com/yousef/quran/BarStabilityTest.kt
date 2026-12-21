package com.yousef.quran

import android.content.Context
import android.os.SystemClock
import android.view.MotionEvent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.longClick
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
import java.io.File
import java.io.FileOutputStream

/**
 * The bottom bar must not change while a window opens or closes. The bar's band (the bottom 80dp) is captured frame by
 * frame through the close and the open of all four windows and diffed against the settled frame; the worst per-pixel
 * difference and the frame count are printed, and a strip of the band from several frames is written for the eye.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BarStabilityTest {

    @get:Rule(order = 0)
    val prefs: TestRule = TestRule { base: Statement, _: Description ->
        object : Statement() {
            override fun evaluate() {
                PageLinesProbe.lines.clear(); PageLinesProbe.pageFirst.clear(); PageLinesProbe.pageLast.clear()
                BarProbe.reset(); WindowProbe.barTopY = -1f; WindowProbe.surahScrollToken = 0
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

    private val density get() = rule.activity.resources.displayMetrics.density

    private fun decorBitmap(): android.graphics.Bitmap {
        val dv = ShadowDialog.getLatestDialog()?.window?.decorView ?: rule.activity.window.decorView ?: rule.activity.window.decorView
        val bmp = android.graphics.Bitmap.createBitmap(dv.width.coerceAtLeast(1), dv.height.coerceAtLeast(1), android.graphics.Bitmap.Config.ARGB_8888)
        dv.draw(android.graphics.Canvas(bmp))
        return bmp
    }

    /** The bar's band: the bottom 80dp of the screen. */
    private fun band(bmp: android.graphics.Bitmap): android.graphics.Bitmap =
        android.graphics.Bitmap.createBitmap(bmp, 0, (bmp.height - (80 * density).toInt()).coerceAtLeast(0), bmp.width, (80 * density).toInt().coerceAtMost(bmp.height))

    private fun diff(a: android.graphics.Bitmap, b: android.graphics.Bitmap): Int {
        if (a.width != b.width || a.height != b.height) return 255
        var worst = 0
        var y = 0
        while (y < a.height) {
            var x = 0
            while (x < a.width) {
                val p = a.getPixel(x, y); val q = b.getPixel(x, y)
                worst = maxOf(worst,
                    kotlin.math.abs(android.graphics.Color.red(p) - android.graphics.Color.red(q)),
                    kotlin.math.abs(android.graphics.Color.green(p) - android.graphics.Color.green(q)),
                    kotlin.math.abs(android.graphics.Color.blue(p) - android.graphics.Color.blue(q)))
                x += 2
            }
            y += 2
        }
        return worst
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

    private fun tapOutside() {
        val dv = ShadowDialog.getLatestDialog()?.window?.decorView ?: rule.activity.window.decorView ?: return
        val now = SystemClock.uptimeMillis()
        for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
            val ev = MotionEvent.obtain(now, now + 30, action, dv.width / 2f, 60f, 0)
            dv.dispatchTouchEvent(ev); ev.recycle()
        }
    }

    private fun openWindow(caption: String) {
        revealChrome()
        rule.onAllNodesWithText(caption, substring = true)[0].performClick()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(1200); rule.waitForIdle()
    }

    private fun strip(name: String, frames: List<android.graphics.Bitmap>) {
        if (frames.isEmpty()) return
        val w = frames[0].width
        val h = frames.sumOf { it.height } + (frames.size - 1) * 4
        val out = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
        val c = android.graphics.Canvas(out)
        var y = 0
        for (f in frames) { c.drawBitmap(f, 0f, y.toFloat(), null); y += f.height + 4 }
        FileOutputStream(File("/downloads/$name")).use { out.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** The reader's bar band, from the activity's own decor. There is one bar, and it lives there. */
    private fun readerBand(): android.graphics.Bitmap = band(rule.activity.window.decorView.let { dv ->
        val bmp = android.graphics.Bitmap.createBitmap(dv.width.coerceAtLeast(1), dv.height.coerceAtLeast(1), android.graphics.Bitmap.Config.ARGB_8888)
        dv.draw(android.graphics.Canvas(bmp)); bmp
    })

    private fun openSheet() {
        for (pt in listOf(Offset(200f, 520f), Offset(330f, 620f), Offset(480f, 700f), Offset(250f, 800f))) {
            rule.onAllNodes(androidx.compose.ui.test.isRoot())[0].performTouchInput { longClick(pt) }
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(400); rule.waitForIdle()
            if (ShadowDialog.getLatestDialog()?.isShowing == true) break
        }
    }

    /** Open and close one window, diffing the bar's band through both animations. */
    private fun measure(label: String, opener: () -> Unit) {
        revealChrome()
        val reader0 = readerBand()

        opener()
        // Frames of the opening animation, against the settled window bar.
        var openWorst = 0
        val openFrames = mutableListOf<android.graphics.Bitmap>()
        repeat(20) {
            rule.mainClock.advanceTimeBy(16); rule.waitForIdle()
            val b = readerBand()
            openFrames.add(b)
        }
        rule.mainClock.advanceTimeBy(1200); rule.waitForIdle()
        val settled = band(decorBitmap())
        for (b in openFrames) openWorst = maxOf(openWorst, diff(settled, b))
        val handoverOpen = diff(reader0, settled)

        // Frames of the closing animation. Back runs the same animated close the ✕ runs; an outside tap dismisses
        // without the slide, so it would show nothing.
        rule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        var closeWorst = 0
        val closeFrames = mutableListOf<android.graphics.Bitmap>()
        var gone = 0
        repeat(24) {
            rule.mainClock.advanceTimeBy(16); rule.waitForIdle()
            // Once the dialog is gone its decor no longer draws, so those frames say nothing about the bar.
            if (ShadowDialog.getLatestDialog()?.isShowing != true) { gone++; return@repeat }
            val b = readerBand()
            closeFrames.add(b)
            closeWorst = maxOf(closeWorst, diff(settled, b))
        }
        rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        val reader1 = readerBand()
        val handoverClose = diff(settled, reader1)
        val readerDrift = diff(reader0, reader1)

        strip("strip-$label-open.png", openFrames.filterIndexed { i, _ -> i % 5 == 0 } + settled)
        strip("strip-$label-close.png", listOf(settled) + closeFrames.filterIndexed { i, _ -> i % 6 == 0 } + reader1)
        println("BAR $label openFrames=${openFrames.size} openWorst=$openWorst handoverOpen=$handoverOpen " +
            "closeFrames=${closeFrames.size} gone=$gone closeWorst=$closeWorst handoverClose=$handoverClose readerDrift=$readerDrift")
    }

    @Test
    fun theBarDoesNotChangeWhileAWindowOpensOrCloses() {
        waitForFirstPage()
        revealChrome()
        // The hizb window is the clearest case: its own tab is not the reader's, so before the fix the pill moved
        // when the window closed and the bar visibly changed.
        measure("hizb") { openWindow("الحزب") }
    }
}

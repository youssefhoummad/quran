package com.yousef.quran

import android.content.Context
import android.os.SystemClock
import android.view.MotionEvent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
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
 * All four windows: they rise from the bottom edge, close on an outside tap and on a drag down, and each is rendered so
 * the shape and the titles can be looked at.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WindowShapeTest {

    @get:Rule(order = 0)
    val prefs: TestRule = TestRule { base: Statement, _: Description ->
        object : Statement() {
            override fun evaluate() {
                PageLinesProbe.lines.clear(); PageLinesProbe.pageFirst.clear(); PageLinesProbe.pageLast.clear()
                WheelTick.haptics = 0; WheelTick.sounds = 0
                WindowProbe.surfaceBottom = -1f; WindowProbe.surfaceHeight = -1f
                WindowProbe.navInset = -1; WindowProbe.screenHeight = -1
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

    // An open window is now a tagged surface inside the reader's own window, not a dialog.
    private fun dialogShowing(): Boolean =
        rule.onAllNodes(androidx.compose.ui.test.hasTestTag("window-surface")).fetchSemanticsNodes().isNotEmpty()

    private fun shot(name: String) {
        val dv = ShadowDialog.getLatestDialog()?.window?.decorView ?: rule.activity.window.decorView ?: rule.activity.window.decorView
        val bmp = android.graphics.Bitmap.createBitmap(dv.width.coerceAtLeast(1), dv.height.coerceAtLeast(1), android.graphics.Bitmap.Config.ARGB_8888)
        dv.draw(android.graphics.Canvas(bmp))
        FileOutputStream(File("/downloads/$name")).use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun tapOutside() {
        val dv = ShadowDialog.getLatestDialog()?.window?.decorView ?: rule.activity.window.decorView ?: return
        val now = SystemClock.uptimeMillis()
        for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
            val ev = MotionEvent.obtain(now, now + 30, action, dv.width / 2f, 60f, 0)
            dv.dispatchTouchEvent(ev); ev.recycle()
        }
    }

    private fun dragDown() {
        val dv = ShadowDialog.getLatestDialog()?.window?.decorView ?: rule.activity.window.decorView ?: return
        val w = dv.width.toFloat()
        val h = dv.height.toFloat()
        val now = SystemClock.uptimeMillis()
        val from = h * 0.80f
        var t = 0L
        val steps = 12
        for (i in 0..steps) {
            val action = when (i) { 0 -> MotionEvent.ACTION_DOWN; steps -> MotionEvent.ACTION_UP; else -> MotionEvent.ACTION_MOVE }
            val y = from + (h - from) * (i.toFloat() / steps)
            val ev = MotionEvent.obtain(now, now + t, action, w / 2f, y, 0)
            dv.dispatchTouchEvent(ev); ev.recycle()
            t += 16
        }
    }


    /** The app opens with the chrome hidden, so a light tap first: it shows the bar. */
    private fun revealChrome() {
        // A window left showing from an earlier test in this process would swallow the taps.
        if (dialogShowing()) {
            rule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(400); rule.waitForIdle()
        }
        // Break when the bar is actually on screen, not when some dialog is showing: a window left
        // over from an earlier test in the same process would otherwise end the loop after one tap.
        for (pt in listOf(Offset(200f, 520f), Offset(330f, 620f), Offset(480f, 700f), Offset(250f, 800f))) {
            rule.onRoot().performTouchInput { click(pt) }
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(400); rule.waitForIdle()
            if (rule.onAllNodesWithText("الحزب", substring = true).fetchSemanticsNodes().isNotEmpty()) break
        }
        // The chrome comes up with the word explanation and dismissing it hides the chrome again,
        // so the explanation stays open while the bar is used.
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(700); rule.waitForIdle()
    }

    private fun waitForFirstPage() {
        rule.mainClock.autoAdvance = true
        val d = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < d && PageLinesProbe.lines[44] == null) { Thread.sleep(20); rule.waitForIdle() }
    }

    private fun report(tag: String) {
        val dv = ShadowDialog.getLatestDialog()?.window?.decorView ?: rule.activity.window.decorView
        val height = dv?.height ?: -1
        val barTop = WindowProbe.barTopY
        println("WINDOW $tag dialogShowing=${dialogShowing()} screenHeight=$height " +
            "surfaceBottom=${WindowProbe.surfaceBottom} surfaceHeight=${WindowProbe.surfaceHeight} navInset=${WindowProbe.navInset} " +
            "barTop=$barTop gapToBar=${if (barTop > 0) barTop - WindowProbe.surfaceBottom else -1f}")
        org.junit.Assert.assertTrue("$tag: the sheet ends at the top of the bar",
            barTop > 0f && Math.abs(barTop - WindowProbe.surfaceBottom) <= 2f)
    }

    private fun openAndCheck(tag: String, opener: () -> Unit, renderName: String) {
        opener()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        shot(renderName)
        report(tag)
        tapOutside()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(800); rule.waitForIdle()
        val closedByOutsideTap = !dialogShowing()
        println("WINDOW $tag closedByOutsideTap=$closedByOutsideTap")
        org.junit.Assert.assertTrue("$tag: an outside tap closes it", closedByOutsideTap)

        // Closing a window leaves the chrome exactly as it was, so the bar is still there for the
        // second open that the drag-down check needs.
        opener()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        dragDown()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        val closedByDrag = !dialogShowing()
        println("WINDOW $tag closedByDrag=$closedByDrag")
        org.junit.Assert.assertTrue("$tag: a drag down closes it", closedByDrag)
    }

    @Test
    fun pagePickerShape() {
        waitForFirstPage()
        revealChrome()
        openAndCheck("page", { rule.onAllNodesWithText("لصفحة", substring = true)[0].performClick() }, "render-0.1.62-page-picker.png")
    }

    @Test
    fun hizbPickerShape() {
        waitForFirstPage()
        revealChrome()
        openAndCheck("hizb", { rule.onAllNodesWithText("الحزب", substring = true)[0].performClick() }, "render-0.1.62-hizb-picker.png")
    }

    /** The bar drawn inside an open window is the app's own bar, and it still takes taps. */
    @Test
    fun barInsideWindowTakesTaps() {
        waitForFirstPage()
        revealChrome()
        rule.onAllNodesWithText("الحزب", substring = true)[0].performClick()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        val pageTitleBefore = rule.onAllNodesWithText("الصفحة", substring = true).fetchSemanticsNodes().size
        // The bar's own page tab, inside the open hizb window.
        rule.onAllNodesWithText("لصفحة", substring = true)[0].performClick()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        val pageTitleAfter = rule.onAllNodesWithText("الصفحة", substring = true).fetchSemanticsNodes().size
        println("BAR pageTitleBefore=$pageTitleBefore pageTitleAfter=$pageTitleAfter")
        org.junit.Assert.assertEquals("the hizb window is open first", 0, pageTitleBefore)
        org.junit.Assert.assertTrue("tapping the bar's page tab opens the page window", pageTitleAfter > 0)
    }

    @Test
    fun surahPickerShape() {
        waitForFirstPage()
        revealChrome()
        openAndCheck("surah", {
            // The tab caption is exactly «سورة»; a substring match would find the surah name on the page first.
            rule.onAllNodesWithText("سورة")[0].performClick()
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        }, "render-0.1.62-surah-picker.png")
    }

    @Test
    fun wordSheetShape() {
        waitForFirstPage()
        revealChrome()
        openAndCheck("sheet", {
            // A long press on a word opens the explanation; a light tap only toggles the chrome.
            for (pt in listOf(Offset(200f, 520f), Offset(330f, 620f), Offset(480f, 700f), Offset(250f, 800f))) {
                rule.onAllNodes(isRoot()).onFirst().performTouchInput { longClick(pt) }
                rule.waitForIdle(); rule.mainClock.advanceTimeBy(400); rule.waitForIdle()
                if (dialogShowing()) break
            }
        }, "render-0.1.62-word-sheet.png")
    }
}

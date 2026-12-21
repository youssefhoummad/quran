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
import org.robolectric.shadows.ShadowDialog
import java.io.File
import java.io.FileOutputStream

/**
 * The bottom bar reads right to left - الحزب on the right, then للصفحة, then سورة - in the reader and in the bar a
 * window draws above itself. The order is measured on screen (the x of each item), not read off the composition, so a
 * mirrored layout fails here. Renders of both bars are written for the eye.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BarOrderTest {

    @get:Rule(order = 0)
    val prefs: TestRule = TestRule { base: Statement, _: Description ->
        object : Statement() {
            override fun evaluate() {
                PageLinesProbe.lines.clear(); PageLinesProbe.pageFirst.clear(); PageLinesProbe.pageLast.clear()
                BarProbe.reset()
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

    /** Right to left: the item furthest right comes first. */
    private val expected = listOf("الحزب", "الصفحة", "السورة")

    private fun orderOf(bar: BarProbe.Bar): List<String> =
        bar.x.entries.sortedByDescending { it.value }.map { it.key }

    private fun completeBars(): List<BarProbe.Bar> =
        BarProbe.bars.filter { it.x.size == 3 }

    private fun shot(name: String) {
        val dv = ShadowDialog.getLatestDialog()?.window?.decorView ?: rule.activity.window.decorView ?: rule.activity.window.decorView
        val bmp = android.graphics.Bitmap.createBitmap(dv.width.coerceAtLeast(1), dv.height.coerceAtLeast(1), android.graphics.Bitmap.Config.ARGB_8888)
        dv.draw(android.graphics.Canvas(bmp))
        FileOutputStream(File("/downloads/$name")).use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** The app opens with the chrome hidden, so a light tap first: it shows the bar. */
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

    @Test
    fun theBarReadsRightToLeftInTheReaderAndInTheWindow() {
        waitForFirstPage()
        revealChrome()
        rule.mainClock.advanceTimeBy(900); rule.waitForIdle()

        val readerBars = completeBars()
        assertTrue("the reader's bar was measured (found ${readerBars.size} bars)", readerBars.size == 1)
        val reader = readerBars.first()
        assertEquals("the reader's bar is laid out right to left", "Rtl", reader.direction)
        assertEquals("the reader's bar reads الحزب then الصفحة then السورة, right to left", expected, orderOf(reader))
        println("BAR reader direction=${reader.direction} x=${reader.x} order=${orderOf(reader)}")
        shot("render-0.1.79-reader-bar.png")

        // Open the hizb window from the bar. The window draws the bar above itself.
        rule.onAllNodesWithText("الحزب", substring = true)[0].performClick()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()

        val bars = completeBars()
        assertTrue("there is one bar in the app, so one was measured (found ${bars.size})", bars.size == 1)
        for (bar in bars) {
            assertEquals("every bar is laid out right to left (${bar.direction})", "Rtl", bar.direction)
            assertEquals("every bar reads الحزب then الصفحة then السورة, right to left", expected, orderOf(bar))
            println("BAR direction=${bar.direction} x=${bar.x} order=${orderOf(bar)}")
        }
        shot("render-0.1.79-window-bar.png")
    }
}

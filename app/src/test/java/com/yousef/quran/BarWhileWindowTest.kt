package com.yousef.quran

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
 * The bar keeps every tap while a window is open: a tap on another tab swaps the open window in place, the window is
 * part of the reader's own window (no dialog is created), and the bar's own band is drawn identically before and after.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BarWhileWindowTest {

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

    /** One capture per state: the bar's band row and the saved picture come from the same bitmap. */
    private fun capture(name: String): List<Int> {
        val dv = rule.activity.window.decorView
        val bmp = android.graphics.Bitmap.createBitmap(dv.width.coerceAtLeast(1), dv.height.coerceAtLeast(1), android.graphics.Bitmap.Config.ARGB_8888)
        dv.draw(android.graphics.Canvas(bmp))
        val y = (WindowProbe.barTopY.toInt() + 12).coerceIn(0, bmp.height - 1)
        val row = (0 until bmp.width step 8).map { bmp.getPixel(it, y) }
        FileOutputStream(File("/downloads/$name")).use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        println("BARWHILE barTop=${WindowProbe.barTopY} y=$y row=${row.distinct()}")
        return row
    }

    private fun waitForPage() {
        rule.mainClock.autoAdvance = true
        val d = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < d && PageLinesProbe.lines[44] == null) { Thread.sleep(20); rule.waitForIdle() }
    }

    private fun revealChrome() {
        for (pt in listOf(Offset(200f, 520f), Offset(330f, 620f), Offset(480f, 700f), Offset(250f, 800f))) {
            rule.onAllNodes(androidx.compose.ui.test.isRoot())[0].performTouchInput { click(pt) }
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(400); rule.waitForIdle()
            if (rule.onAllNodesWithText("الحزب", substring = true).fetchSemanticsNodes().isNotEmpty()) break
        }
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(700); rule.waitForIdle()
    }

    private fun tab(label: String) {
        rule.onAllNodesWithText(label, substring = true)[0].performClick()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
    }

    @Test
    fun theBarStaysTappableAndUnchangedWhileAWindowIsOpen() {
        waitForPage()
        revealChrome()
        tab("الحزب")
        assertNull("no dialog is created for a picker any more", ShadowDialog.getLatestDialog())
        val inHizb = rule.onAllNodesWithText("الحزب", substring = true).fetchSemanticsNodes().size
        val bandBefore = capture("render-0.1.90-bar-hizb.png")

        // The bar's own tab, pressed while the hizb window is open: the window must swap, not close.
        tab("للصفحة")
        assertNull("the picker swap created no dialog", ShadowDialog.getLatestDialog())
        val inPage = rule.onAllNodesWithText("انتقال", substring = true).fetchSemanticsNodes().size
        val bandAfter = capture("render-0.1.90-bar-page.png")
        println("BARWHILE hizbNodes=$inHizb pageTransferButtons=$inPage")
        assertTrue("the page window is the one on screen after the tap", inPage > 0)
        assertEquals("the bar's band is identical before and after the swap", bandBefore, bandAfter)
    }

}

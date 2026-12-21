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
 * The area the system navigation bar covers takes the bottom bar's own tone, in the reader and with a window open, so
 * the beige runs to the very bottom edge. The harness cannot draw a system bar, so it forces a 24dp inset and the
 * pixels of that band are checked against the bar's tone.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NavBarToneTest {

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

    private fun shot(name: String) {
        val dv = ShadowDialog.getLatestDialog()?.window?.decorView ?: rule.activity.window.decorView ?: rule.activity.window.decorView
        val bmp = android.graphics.Bitmap.createBitmap(dv.width.coerceAtLeast(1), dv.height.coerceAtLeast(1), android.graphics.Bitmap.Config.ARGB_8888)
        dv.draw(android.graphics.Canvas(bmp))
        FileOutputStream(File("/downloads/$name")).use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** The colour at the very bottom edge, in the band the system bar covers. */
    private fun bottomEdgeColour(): Triple<Int, Int, Int> {
        // The band under the bar belongs to the activity, not to any window: a window's own decor is transparent
        // below the sheet, so sampling it here read 0,0,0 with alpha 0 and told us nothing.
        val dv = rule.activity.window.decorView
        val bmp = android.graphics.Bitmap.createBitmap(dv.width.coerceAtLeast(1), dv.height.coerceAtLeast(1), android.graphics.Bitmap.Config.ARGB_8888)
        dv.draw(android.graphics.Canvas(bmp))
        val c = bmp.getPixel(bmp.width / 2, bmp.height - 4)
        println("NAVBAR edge alpha=" + android.graphics.Color.alpha(c) + " rgb=" + android.graphics.Color.red(c) + "," + android.graphics.Color.green(c) + "," + android.graphics.Color.blue(c))
        return Triple(android.graphics.Color.red(c), android.graphics.Color.green(c), android.graphics.Color.blue(c))
    }

    private fun revealChrome() {
        // A window left open by an earlier test in this process would swallow the taps.
        if (ShadowDialog.getLatestDialog()?.isShowing == true) {
            rule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(600); rule.waitForIdle()
        }
        for (pt in listOf(Offset(200f, 520f), Offset(330f, 620f), Offset(480f, 700f), Offset(250f, 800f))) {
            rule.onAllNodes(androidx.compose.ui.test.isRoot())[0].performTouchInput { click(pt) }
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(400); rule.waitForIdle()
            if (rule.onAllNodesWithText("الحزب", substring = true).fetchSemanticsNodes().isNotEmpty()) break
        }
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(700); rule.waitForIdle()
    }

    private fun waitForPage() {
        rule.mainClock.autoAdvance = true
        val d = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < d && PageLinesProbe.lines[44] == null) { Thread.sleep(20); rule.waitForIdle() }
    }

    @Test
    fun theBottomEdgeTakesTheBarsTone() {
        waitForPage()
        revealChrome()
        shot("render-0.1.86-navbar-reader.png")
        val closed = bottomEdgeColour()
        println("NAVBAR reader=$closed")
        // The bar's tone in the light theme.
        assertTrue("the reader's bottom edge is the page's tone ($closed)", closed == Triple(240, 233, 220))

        rule.onAllNodesWithText("للصفحة", substring = true)[0].performClick()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        shot("render-0.1.86-navbar-window.png")
        val open = bottomEdgeColour()
        println("NAVBAR window=$open")
        assertTrue("the window's bottom edge is the page's tone ($open)", open == Triple(240, 233, 220))
    }
}

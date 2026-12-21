package com.yousef.quran

import android.content.Context
import android.os.SystemClock
import android.view.MotionEvent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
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

/** The surah tab really opens the 114-name list, and a real navigation bar does not sit on top of the buttons. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SurahAndInsetTest {

    @get:Rule(order = 0)
    val prefs: TestRule = TestRule { base: Statement, _: Description ->
        object : Statement() {
            override fun evaluate() {
                PageLinesProbe.lines.clear(); PageLinesProbe.pageFirst.clear(); PageLinesProbe.pageLast.clear()
                WindowProbe.forcedNavInsetDp = -1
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

    private fun waitForFirstPage() {
        rule.mainClock.autoAdvance = true
        val d = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < d && PageLinesProbe.lines[44] == null) { Thread.sleep(20); rule.waitForIdle() }
        revealChrome()
    }

    private fun shot(name: String) {
        val dv = ShadowDialog.getLatestDialog()?.window?.decorView ?: rule.activity.window.decorView ?: rule.activity.window.decorView
        val bmp = android.graphics.Bitmap.createBitmap(dv.width.coerceAtLeast(1), dv.height.coerceAtLeast(1), android.graphics.Bitmap.Config.ARGB_8888)
        dv.draw(android.graphics.Canvas(bmp))
        FileOutputStream(File("/downloads/$name")).use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun nodeBottom(text: String): Float {
        val nodes = rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes()
        if (nodes.isEmpty()) return -1f
        val b = nodes[0].boundsInRoot
        return b.bottom
    }

    @Test
    fun surahTabOpensTheSurahList() {
        waitForFirstPage()
        // The tab caption is exactly «سورة»; the surah name line above it is longer, so an exact match finds the tab.
        rule.onAllNodesWithText("سورة")[0].performClick()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        val header = rule.onAllNodesWithText("السُّوَر", substring = true).fetchSemanticsNodes().size
        // The rows carry the mushaf's own names with their harakat («سورة الفَاتِحة»), so an undiacritised
        // search for «الفاتحة» finds nothing; count the rows by the word every row starts with instead.
        val rowNodes = rule.onAllNodesWithText("سورة", substring = true).fetchSemanticsNodes()
        val firstNames = rowNodes.count { it.boundsInRoot.height > 0 } - 1   // the tab caption is one of them
        val wordSheet = rule.onAllNodesWithText("لا يوجد شرح لهذه الكلمة.", substring = true).fetchSemanticsNodes().size
        shot("render-0.1.62-surah-picker.png")
        println("SURAH headerNodes=$header nameNodes=$firstNames wordSheetLine=$wordSheet")
        org.junit.Assert.assertTrue("the surah list header is on screen", header > 0)
        org.junit.Assert.assertTrue("surah names are listed", firstNames > 0)
        println("SURAH rows=$firstNames")
    }

    @Test
    fun threeButtonNavBarDoesNotCoverTheButtons() {
        waitForFirstPage()
        WindowProbe.forcedNavInsetDp = 48
        rule.onAllNodesWithText("لصفحة", substring = true)[0].performClick()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        val dv = ShadowDialog.getLatestDialog()?.window?.decorView ?: rule.activity.window.decorView
        val height = dv?.height ?: -1
        val density = rule.activity.resources.displayMetrics.density
        val insetPx = 48f * density
        val transferBottom = nodeBottom("انتقال")
        shot("render-0.1.62-page-picker-navbar.png")
        println("NAV screenHeight=$height insetPx=$insetPx transferBottom=$transferBottom safeLine=${height - insetPx} " +
            "surfaceBottom=${WindowProbe.surfaceBottom}")
        org.junit.Assert.assertTrue("the transfer button exists", transferBottom > 0f)
        org.junit.Assert.assertTrue("the transfer button sits above the navigation bar",
            transferBottom <= height - insetPx)
        // The window ends where the bar begins: the bar is drawn once, by the reader, and the window stops above it.
        org.junit.Assert.assertTrue("the window ends at the bar's top",
            Math.abs(WindowProbe.barTopY - WindowProbe.surfaceBottom) <= 2f)
    }

    /** Chrome starts hidden, so reveal it first: a tap opens the word explanation and brings the bar with it. */
    private fun revealChrome() {
        for (pt in listOf(Offset(200f, 520f), Offset(330f, 620f), Offset(480f, 700f), Offset(250f, 800f))) {
            rule.onRoot().performTouchInput { click(pt) }
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(400); rule.waitForIdle()
            if (rule.onAllNodesWithText("الحزب", substring = true).fetchSemanticsNodes().isNotEmpty()) break
        }
        // The chrome and the word explanation come up together on the same tap: dismissing the
        // explanation hides the chrome again (her rule), so it stays open while the bar is used.
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(700); rule.waitForIdle()
    }
}

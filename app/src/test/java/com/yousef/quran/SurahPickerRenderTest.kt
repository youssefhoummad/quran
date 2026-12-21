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

/** The surah window itself, opened from the bottom bar's own tab, rendered from its dialog window. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SurahPickerRenderTest {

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

    @Test
    fun surahWindowRenders() {
        rule.mainClock.autoAdvance = true
        val d = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < d && PageLinesProbe.lines[44] == null) { Thread.sleep(20); rule.waitForIdle() }
        revealChrome()

        // The tab caption is exactly «سورة»; the surah name line above the page is longer, so this finds the tab.
        rule.onAllNodesWithText("سورة")[0].performClick()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(1500); rule.waitForIdle()

        val header = rule.onAllNodesWithText("السُّوَر", substring = true).fetchSemanticsNodes().size
        val dv = ShadowDialog.getLatestDialog()?.window?.decorView ?: rule.activity.window.decorView
        val bmp = android.graphics.Bitmap.createBitmap(dv!!.width.coerceAtLeast(1), dv.height.coerceAtLeast(1), android.graphics.Bitmap.Config.ARGB_8888)
        dv.draw(android.graphics.Canvas(bmp))
        FileOutputStream(File("/downloads/render-0.1.63-surah-picker.png")).use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        println("SURAHRENDER headerNodes=$header surfaceBottom=${WindowProbe.surfaceBottom} screen=${dv.height}")
        org.junit.Assert.assertTrue("the surah list is on screen", header > 0)
    }

    /** Chrome starts hidden, so reveal it first: a tap opens the word explanation and brings the bar with it. */
    private fun revealChrome() {
        for (pt in listOf(Offset(200f, 520f), Offset(330f, 620f), Offset(480f, 700f), Offset(250f, 800f))) {
            rule.onRoot().performTouchInput { click(pt) }
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(400); rule.waitForIdle()
            if (rule.onAllNodesWithText("الحزب", substring = true).fetchSemanticsNodes().isNotEmpty()) break
        }
        // The chrome and the word explanation come up together; dismissing the explanation hides the
        // chrome again, so it stays open while the bar is used.
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(700); rule.waitForIdle()
    }
}

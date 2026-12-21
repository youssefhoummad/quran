package com.yousef.quran

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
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
 * After a search result is opened, holding a word must still open its explanation. Her report: the result stays
 * highlighted and no word can be opened afterwards.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SearchThenWordTest {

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

    private fun shot(name: String) {
        val dv = ShadowDialog.getLatestDialog()?.window?.decorView ?: rule.activity.window.decorView ?: rule.activity.window.decorView
        val bmp = android.graphics.Bitmap.createBitmap(dv.width.coerceAtLeast(1), dv.height.coerceAtLeast(1), android.graphics.Bitmap.Config.ARGB_8888)
        dv.draw(android.graphics.Canvas(bmp))
        FileOutputStream(File("/downloads/$name")).use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun waitForPage() {
        rule.mainClock.autoAdvance = true
        val d = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < d && PageLinesProbe.lines[44] == null) { Thread.sleep(20); rule.waitForIdle() }
    }

    @Test
    fun aWordOpensAfterASearchResultWasOpened() {
        waitForPage()
        // The search icon sits in the top row; the chrome starts hidden, so reveal it with a light tap first.
        rule.onAllNodes(androidx.compose.ui.test.isRoot())[0].performTouchInput { click(Offset(300f, 600f)) }
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(600); rule.waitForIdle()
        rule.onAllNodesWithContentDescription("بحث")[0].performClick()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(400); rule.waitForIdle()
        shot("render-0.1.86-search-open.png")

        rule.onNode(hasSetTextAction()).performTextInput("الرحمن")
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(1500); rule.waitForIdle()
        shot("render-0.1.86-search-results.png")

        val rows = rule.onAllNodesWithText("الآية", substring = true).fetchSemanticsNodes()
        println("SEARCH resultRows=${rows.size}")
        assertTrue("the search returned rows", rows.isNotEmpty())
        rule.onAllNodesWithText("الآية", substring = true)[0].performClick()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(1200); rule.waitForIdle()
        shot("render-0.1.86-after-result.png")

        // Hold a word on the page.
        var opened = false
        for (pt in listOf(Offset(300f, 900f), Offset(400f, 1000f), Offset(350f, 1100f), Offset(300f, 1200f))) {
            rule.onAllNodes(androidx.compose.ui.test.isRoot())[0].performTouchInput { longClick(pt) }
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(700); rule.waitForIdle()
            if (ShadowDialog.getLatestDialog()?.isShowing == true) { opened = true; break }
        }
        shot("render-0.1.86-word-after-search.png")
        println("SEARCH wordSheetOpened=$opened")
        assertTrue("holding a word after a search result still opens the explanation", opened)
    }
}

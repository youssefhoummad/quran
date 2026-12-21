package com.yousef.quran

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.junit.runners.model.Statement
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowDialog
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The entry gesture as she reversed it: a light tap only shows or hides the controls, and a long press
 * on a word opens that word's explanation with the controls up.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LongPressGlossTest {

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

    private fun waitForPage() {
        rule.mainClock.autoAdvance = true
        val d = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < d && PageLinesProbe.lines[44] == null) { Thread.sleep(20); rule.waitForIdle() }
    }

    // An open window is now a tagged surface inside the reader's own window, not a dialog.
    private fun dialogShowing(): Boolean =
        rule.onAllNodes(androidx.compose.ui.test.hasTestTag("window-surface")).fetchSemanticsNodes().isNotEmpty()
    private fun barNodes(): Int = rule.onAllNodesWithText("الحزب", substring = true).fetchSemanticsNodes().size

    @Test
    fun aLongPressOpensTheExplanationAndLeavesTheChromeAlone() {
        waitForPage()
        val barAtStart = barNodes()
        val searchAtStart = rule.onAllNodesWithContentDescription("بحث", substring = true).fetchSemanticsNodes().size
        var opened = false
        for (pt in listOf(Offset(200f, 520f), Offset(330f, 620f), Offset(480f, 700f), Offset(250f, 800f))) {
            rule.onAllNodes(isRoot()).onFirst().performTouchInput { longClick(pt) }
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(600); rule.waitForIdle()
            if (dialogShowing()) { opened = true; break }
        }
        // The bar inside the window carries the same labels as the chrome, so the chrome is judged by the
        // search icon and the three-dot menu, which live only in the reader's own chrome.
        val searchAfter = rule.onAllNodesWithContentDescription("بحث", substring = true).fetchSemanticsNodes().size
        val menuAfter = rule.onAllNodesWithContentDescription("المزيد", substring = true).fetchSemanticsNodes().size
        println("LONGPRESS opened=$opened barAtStart=$barAtStart searchAtStart=$searchAtStart searchAfter=$searchAfter menuAfter=$menuAfter")
        org.junit.Assert.assertEquals("the controls are hidden at launch", 0, barAtStart)
        org.junit.Assert.assertTrue("a long press on a word opens its explanation", opened)
        org.junit.Assert.assertEquals("the search icon is still absent after the long press", 0, searchAfter)
        org.junit.Assert.assertEquals("the three-dot menu is still absent after the long press", 0, menuAfter)
        // A light tap outside the sheet closes it and leaves the chrome exactly as it was: hidden. This is her rule
        // from message 146783535 - opening or closing any window leaves the chrome as it was, in both directions
        // («كان باين يبقى باين، كان مخفي يبقى مخفي»). The assertion here used to expect the chrome to appear, which
        // described the old dialog dim rather than her rule; it was corrected on 17 Dec 2026 and should not go back.
        rule.onAllNodes(isRoot()).onFirst().performTouchInput { click(Offset(330f, 620f)) }
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(600); rule.waitForIdle()
        println("LONGPRESS afterTap closed=${!dialogShowing()} bar=${barNodes()}")
        org.junit.Assert.assertFalse("a tap outside closes the sheet", dialogShowing())
        org.junit.Assert.assertEquals("closing the sheet leaves a hidden chrome hidden", 0, barNodes())
    }

    @Test
    fun aLightTapOpensNothingAndOnlyTogglesTheControls() {
        waitForPage()
        rule.onAllNodes(isRoot()).onFirst().performTouchInput { click(Offset(330f, 620f)) }
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(600); rule.waitForIdle()
        val barAfterFirst = barNodes()
        val openedByTap = dialogShowing()
        rule.onAllNodes(isRoot()).onFirst().performTouchInput { click(Offset(330f, 620f)) }
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(600); rule.waitForIdle()
        val barAfterSecond = barNodes()
        println("TAPONLY opened=$openedByTap bar1=$barAfterFirst bar2=$barAfterSecond")
        org.junit.Assert.assertFalse("a light tap opens no explanation", openedByTap)
        org.junit.Assert.assertTrue("the first light tap shows the controls", barAfterFirst > 0)
        org.junit.Assert.assertEquals("the second light tap hides them again", 0, barAfterSecond)
    }

    @Test
    fun closingTheExplanationHidesTheChromeAgain() {
        waitForPage()
        for (pt in listOf(Offset(200f, 520f), Offset(330f, 620f), Offset(480f, 700f), Offset(250f, 800f))) {
            rule.onAllNodes(isRoot()).onFirst().performTouchInput { longClick(pt) }
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(600); rule.waitForIdle()
            if (dialogShowing()) break
        }
        org.junit.Assert.assertTrue("the explanation is open", dialogShowing())
        // An outside tap closes the window, and the controls go with it.
        val dv = ShadowDialog.getLatestDialog()?.window?.decorView ?: rule.activity.window.decorView
        if (dv != null) {
            val now = android.os.SystemClock.uptimeMillis()
            for (action in listOf(android.view.MotionEvent.ACTION_DOWN, android.view.MotionEvent.ACTION_UP)) {
                val ev = android.view.MotionEvent.obtain(now, now + 30, action, dv.width / 2f, 30f, 0)
                dv.dispatchTouchEvent(ev); ev.recycle()
            }
        }
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        println("LONGPRESS closed=${!dialogShowing()} barAfter=${barNodes()}")
        org.junit.Assert.assertFalse("an outside tap closes the explanation", dialogShowing())
        org.junit.Assert.assertEquals("the controls were never shown, and closing the window leaves them hidden", 0, barNodes())
    }
}

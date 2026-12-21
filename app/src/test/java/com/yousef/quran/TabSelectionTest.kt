package com.yousef.quran

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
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
 * Opening a window must not move the reader's own tab. The bar selects a tab by comparing it with the reader's mode,
 * and the window's bar with the window's tab; the reader's copy has to read the same before and after every window.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TabSelectionTest {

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

    /** The captions of the reader's bar, in the order they are drawn. */
    private fun captions(): List<String> {
        val all = listOf("السورة", "الحزب", "الصفحة")
        return rule.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("any") { true }).fetchSemanticsNodes()
            .flatMap { n -> n.config.getOrNull(SemanticsProperties.Text)?.map { it.text } ?: emptyList() }
            .filter { it in all }
            .distinct()   // the window draws its own copy of the bar, so each caption can appear more than once
    }

    private fun revealChrome() {
        for (pt in listOf(Offset(200f, 520f), Offset(330f, 620f), Offset(480f, 700f), Offset(250f, 800f))) {
            rule.onAllNodes(isRoot()).onFirst().performTouchInput { click(pt) }
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(400); rule.waitForIdle()
            if (rule.onAllNodesWithText("الحزب", substring = true).fetchSemanticsNodes().isNotEmpty()) break
        }
    }

    private fun closeWindow() {
        ShadowDialog.getLatestDialog()?.let { d ->
            val dv = d.window?.decorView ?: return@let
            val now = android.os.SystemClock.uptimeMillis()
            for (action in listOf(android.view.MotionEvent.ACTION_DOWN, android.view.MotionEvent.ACTION_UP)) {
                val ev = android.view.MotionEvent.obtain(now, now + 30, action, dv.width / 2f, 20f, 0)
                dv.dispatchTouchEvent(ev); ev.recycle()
            }
        }
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(700); rule.waitForIdle()
    }

    @Test
    fun everyWindowLeavesTheReaderTabAlone() {
        waitForPage()
        revealChrome()
        val tabBefore = WindowProbe.readerTab
        println("TABS before tab=$tabBefore")
        org.junit.Assert.assertEquals("the reader starts on its own tab", "الصفحة", tabBefore)

        for (tab in listOf("الحزب", "الصفحة", "السورة")) {
            val node = rule.onAllNodesWithText(tab, substring = true).fetchSemanticsNodes()
            if (node.isEmpty()) { revealChrome(); continue }
            rule.onAllNodesWithText(tab, substring = true)[0].performClick()
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
            val tabOpen = WindowProbe.readerTab
            println("TABS open=$tab readerTab=$tabOpen")
            org.junit.Assert.assertEquals("opening the $tab window leaves the reader's tab alone", tabBefore, tabOpen)
            closeWindow()
            val tabClosed = WindowProbe.readerTab
            println("TABS closed=$tab readerTab=$tabClosed")
            org.junit.Assert.assertEquals("closing the $tab window leaves the reader's tab alone", tabBefore, tabClosed)
        }
    }
}

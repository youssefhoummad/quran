package com.yousef.quran

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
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
 * The search-result peek sheet in its new state: its one action sits at the top of the sheet on the left edge and is
 * named «فتح الصفحة», and the old bottom row with «فتح في الصفحة» is gone. Writes a frame of the sheet to /downloads.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SearchPeekSheetTest {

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
        // Every window in this app is drawn inside the activity's own tree, so the activity's decor view is the frame.
        val dv = rule.activity.window.decorView
        val bmp = android.graphics.Bitmap.createBitmap(dv.width.coerceAtLeast(1), dv.height.coerceAtLeast(1), android.graphics.Bitmap.Config.ARGB_8888)
        dv.draw(android.graphics.Canvas(bmp))
        FileOutputStream(File("/downloads/$name")).use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun thePeekSheetPutsOpenPageAtTheTopLeft() {
        rule.mainClock.autoAdvance = true
        val deadline = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < deadline && PageLinesProbe.lines[44] == null) { Thread.sleep(20); rule.waitForIdle() }

        rule.onAllNodes(isRoot())[0].performTouchInput { click(Offset(300f, 600f)) }
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(600); rule.waitForIdle()
        rule.onAllNodesWithContentDescription("بحث")[0].performClick()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(400); rule.waitForIdle()

        val field = rule.onNode(hasSetTextAction())
        field.performClick()
        rule.waitForIdle()
        field.performTextInput("الرحمن")
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(1500); rule.waitForIdle()

        // The full text is loaded off the main thread, so the first search can land a few seconds late.
        val until = System.currentTimeMillis() + 120_000
        var rows = rule.onAllNodesWithText("الآية", substring = true).fetchSemanticsNodes()
        while (rows.isEmpty() && System.currentTimeMillis() < until) {
            Thread.sleep(250); rule.waitForIdle(); rule.mainClock.advanceTimeBy(500); rule.waitForIdle()
            rows = rule.onAllNodesWithText("الآية", substring = true).fetchSemanticsNodes()
        }
        assertTrue("the search returned rows", rows.isNotEmpty())

        // Hold the first result: that is the sheet under test.
        val row = rule.onAllNodesWithText("الآية", substring = true)[0]
        val longable = rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.OnLongClick)).fetchSemanticsNodes()
        println("PEEK nodesWithOnLongClick=" + longable.size)
        longable.forEachIndexed { i, n -> println("PEEK longable[$i]=" + n.boundsInRoot) }
        println("PEEK rowBounds=" + rows[0].boundsInRoot)
        try {
            row.performSemanticsAction(SemanticsActions.OnLongClick)
            println("PEEK semantics long click sent")
        } catch (e: Throwable) {
            println("PEEK semantics long click failed: " + e.message)
        }
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        println("PEEK after semantics, sheet=" + rule.onAllNodesWithText("فتح الصفحة").fetchSemanticsNodes().size)
        if (rule.onAllNodesWithText("فتح الصفحة").fetchSemanticsNodes().isEmpty()) {
            val c = rows[0].boundsInRoot.center
            // Hold it by hand on a frozen clock: the test clock's own long click does not reach a row inside the list.
            rule.mainClock.autoAdvance = false
            rule.onAllNodes(isRoot())[0].performTouchInput {
                down(c)
                advanceEventTime(700)
                up()
            }
            rule.mainClock.advanceTimeBy(1200)
            rule.mainClock.autoAdvance = true
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
            println("PEEK after held press, sheet=" + rule.onAllNodesWithText("فتح الصفحة").fetchSemanticsNodes().size)
        }

        val until2 = System.currentTimeMillis() + 10_000
        var open = rule.onAllNodesWithText("فتح الصفحة").fetchSemanticsNodes()
        while (open.isEmpty() && System.currentTimeMillis() < until2) {
            Thread.sleep(200); rule.waitForIdle(); rule.mainClock.advanceTimeBy(300); rule.waitForIdle()
            open = rule.onAllNodesWithText("فتح الصفحة").fetchSemanticsNodes()
        }
        shot("render-0.1.98-search-peek-sheet.png")

        assertTrue("the peek sheet opened with the action labelled «فتح الصفحة»", open.isNotEmpty())
        assertEquals("the old bottom label is gone", 0, rule.onAllNodesWithText("فتح في الصفحة").fetchSemanticsNodes().size)

        val b = open[0].boundsInRoot
        val dv = rule.activity.window.decorView
        println("PEEK action bounds=$b screen=${dv.width}x${dv.height}")
        assertTrue("the action sits on the left half of the screen", b.left + b.width / 2 < dv.width / 2f)
        assertTrue("the action sits in the upper part of the screen", b.top + b.height / 2 < dv.height * 0.75f)
    }
}

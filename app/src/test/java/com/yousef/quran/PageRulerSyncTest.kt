package com.yousef.quran

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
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

/** Does the page picker's header agree with the tick under the marker, at rest and after a move? */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PageRulerSyncTest {

    @get:Rule(order = 0)
    val prefs: TestRule = TestRule { base: Statement, _: Description ->
        object : Statement() {
            override fun evaluate() {
                PageLinesProbe.lines.clear(); PageLinesProbe.pageFirst.clear(); PageLinesProbe.pageLast.clear()
                WheelTick.centredPage = -1
                ApplicationProvider.getApplicationContext<Context>()
                    .getSharedPreferences("quran_settings", Context.MODE_PRIVATE).edit()
                    .putInt("last_page", 99).putInt("last_surah", 4).putInt("last_ayah", 1)
                    .putInt("last_hizb", 13).putString("last_mode", "الصفحة").putString("scroll_mode", "vertical")
                    .commit()
                base.evaluate()
            }
        }
    }

    @get:Rule(order = 1)
    val rule = createAndroidComposeRule<MainActivity>()

    private fun allTexts(): List<String> {
        val nodes = rule.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("any") { true }).fetchSemanticsNodes()
        return nodes.flatMap { n -> n.config.getOrNull(SemanticsProperties.Text)?.map { it.text } ?: emptyList() }
    }

    private fun header(): String = allTexts().firstOrNull { it.contains("صفحة") && it.any { c -> c.isDigit() } } ?: "?"

    private fun shot(name: String) {
        val dv = ShadowDialog.getLatestDialog()?.window?.decorView ?: rule.activity.window.decorView ?: rule.activity.window.decorView
        val bmp = android.graphics.Bitmap.createBitmap(dv.width.coerceAtLeast(1), dv.height.coerceAtLeast(1), android.graphics.Bitmap.Config.ARGB_8888)
        dv.draw(android.graphics.Canvas(bmp))
        FileOutputStream(File("/downloads/$name")).use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun headerMatchesMarkerAtRestAndAfterMove() {
        rule.mainClock.autoAdvance = true
        val d = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < d && PageLinesProbe.lines[99] == null) { Thread.sleep(20); rule.waitForIdle() }
        // The chrome starts hidden: one light tap brings the bar (and the word explanation) up.
        for (pt in listOf(Offset(200f, 520f), Offset(330f, 620f), Offset(480f, 700f), Offset(250f, 800f))) {
            rule.onRoot().performTouchInput { click(pt) }
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(400); rule.waitForIdle()
            if (rule.onAllNodesWithText("الحزب", substring = true).fetchSemanticsNodes().isNotEmpty()) break
        }

        rule.onAllNodesWithText("لصفحة", substring = true)[0].performClick()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(1200); rule.waitForIdle()
        shot("render-0.1.60-page-picker.png")
        val headerAtRest = header()
        val markerAtRest = WheelTick.centredPage
        println("RULER atRest header=$headerAtRest marker=$markerAtRest")

        rule.onAllNodes(hasScrollToIndexAction()).onLast().performTouchInput { swipeLeft() }
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(1500); rule.waitForIdle()
        val headerAfter = header()
        val markerAfter = WheelTick.centredPage
        println("RULER after header=$headerAfter marker=$markerAfter")
        println("RULER matchAtRest=${headerAtRest == markerAtRest.toString()} matchAfter=${headerAfter == markerAfter.toString()}")
    }
}

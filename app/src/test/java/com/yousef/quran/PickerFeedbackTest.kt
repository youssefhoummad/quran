package com.yousef.quran

import android.content.Context
import androidx.compose.ui.test.hasScrollToIndexAction
import android.os.SystemClock
import androidx.compose.ui.geometry.Offset
import android.view.MotionEvent
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeUp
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

/** Both wheels ask for a vibration and for their own tone: every hizb step, and every fifth page on the ruler. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PickerFeedbackTest {

    @get:Rule(order = 0)
    val prefs: TestRule = TestRule { base: Statement, _: Description ->
        object : Statement() {
            override fun evaluate() {
                PageLinesProbe.lines.clear(); PageLinesProbe.pageFirst.clear(); PageLinesProbe.pageLast.clear()
                WheelTick.haptics = 0; WheelTick.sounds = 0; WheelTick.lastTickPage = -1; WheelTick.centredPage = -1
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


    /** The app opens with the chrome hidden, so a tap first: it opens a word's explanation and brings the bar with it. */
    private fun revealChrome() {
        for (pt in listOf(Offset(200f, 520f), Offset(330f, 620f), Offset(480f, 700f), Offset(250f, 800f))) {
            rule.onAllNodes(isRoot())[0].performTouchInput { click(pt) }
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(400); rule.waitForIdle()
            if (rule.onAllNodesWithText("الحزب", substring = true).fetchSemanticsNodes().isNotEmpty()) break
        }
        // The chrome and the word explanation come up together on the same tap: dismissing the
        // explanation hides the chrome again (her rule), so it stays open while the bar is used.
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(700); rule.waitForIdle()
    }

    private fun waitForFirstPage() {
        rule.mainClock.autoAdvance = true
        val d = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < d && PageLinesProbe.lines[44] == null) { Thread.sleep(20); rule.waitForIdle() }
    }

    @Test
    fun hizbWheelFeedsBackEveryStep() {
        waitForFirstPage()
        revealChrome()
        rule.onAllNodesWithText("الحزب", substring = true)[0].performClick()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(700); rule.waitForIdle()
        val onOpen = WheelTick.haptics
        shot("render-0.1.61-hizb-picker.png")

        rule.onAllNodes(hasScrollToIndexAction()).onLast().performTouchInput { swipeUp() }
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(900); rule.waitForIdle()
        val haptics = WheelTick.haptics - onOpen
        val sounds = WheelTick.sounds - onOpen
        println("FEEDBACK hizb onOpen=$onOpen steps=$haptics sounds=$sounds")
        org.junit.Assert.assertEquals("nothing is felt when the picker opens", 0, onOpen)
        org.junit.Assert.assertTrue("every hizb step is felt", haptics > 0)
        // The counters above count attempts; this one counts ticks that actually reached the phone's haptics and tone.
        org.junit.Assert.assertTrue("the ticks were really played, not only attempted", WheelTick.played > 0)
        org.junit.Assert.assertEquals("each step asks for its own tone too", haptics, sounds)
    }

    @Test
    fun pageRulerFeedsBackEveryFifthPage() {
        waitForFirstPage()
        revealChrome()
        rule.onAllNodesWithText("لصفحة", substring = true)[0].performClick()
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(700); rule.waitForIdle()
        val onOpen = WheelTick.haptics
        val pageAtOpen = WheelTick.centredPage
        shot("render-0.1.61-page-picker.png")

        rule.onAllNodes(hasScrollToIndexAction()).onLast().performTouchInput { swipeLeft() }
        rule.waitForIdle(); rule.mainClock.advanceTimeBy(1500); rule.waitForIdle()
        val haptics = WheelTick.haptics - onOpen
        val sounds = WheelTick.sounds - onOpen
        val lastTickPage = WheelTick.lastTickPage
        val pageAfter = WheelTick.centredPage
        println("FEEDBACK page onOpen=$onOpen pageAtOpen=$pageAtOpen steps=$haptics sounds=$sounds lastTickPage=$lastTickPage pageAfter=$pageAfter")
        org.junit.Assert.assertEquals("nothing is felt when the picker opens", 0, onOpen)
        org.junit.Assert.assertTrue("the ruler was felt while it moved", haptics > 0)
        org.junit.Assert.assertEquals("each tick asks for its own tone too", haptics, sounds)
        org.junit.Assert.assertEquals("the last tick landed on a multiple of five", 0, lastTickPage % 5)
    }
}

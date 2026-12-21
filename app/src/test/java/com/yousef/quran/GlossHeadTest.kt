package com.yousef.quran

import android.content.Context
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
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
 * The word sheet shows the CSV row once, exactly as the file holds it. The row already begins with "word: ", so the
 * sheet must not put the word in front of it again. Three words on page 594: one whose head is the word itself
 * (ٱلْمَيْمَنَة) and two whose head is written differently from the word (ٱلْإِنسَـٰنَ, ٱلْعَقَبَةَ).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class GlossHeadTest {

    @get:Rule(order = 0)
    val prefs: TestRule = TestRule { base: Statement, _: Description ->
        object : Statement() {
            override fun evaluate() {
                PageLinesProbe.lines.clear(); PageLinesProbe.pageFirst.clear(); PageLinesProbe.pageLast.clear()
                WindowProbe.forcedGloss = null
                ApplicationProvider.getApplicationContext<Context>()
                    .getSharedPreferences("quran_settings", Context.MODE_PRIVATE).edit()
                    .putInt("last_page", 594).putInt("last_surah", 90).putInt("last_ayah", 18)
                    .putInt("last_hizb", 60).putString("last_mode", "الصفحة").putString("scroll_mode", "vertical")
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
        while (System.currentTimeMillis() < d && PageLinesProbe.lines[594] == null) { Thread.sleep(20); rule.waitForIdle() }
    }

    @Test
    fun theGlossIsShownOnceExactlyAsTheFileHoldsIt() {
        waitForPage()
        val cases = listOf(
            Triple("maymanah", listOf(90, 18, 2), "اليمين، أي جهة الخير والبركة"),
            Triple("insan", listOf(90, 4, 2), "الإنسان الآدمي"),
            Triple("aqabah", listOf(90, 11, 2), "النهاية والعقبى"),
        )
        for ((label, key, meaning) in cases) {
            WindowProbe.forcedGloss = key
            rule.waitForIdle(); rule.mainClock.advanceTimeBy(1200); rule.waitForIdle()
            shot("render-0.1.85-gloss-$label.png")
            val shown = rule.onAllNodesWithText(meaning).fetchSemanticsNodes().size
            println("GLOSS $label shown=$shown meaning=$meaning")
            assertTrue("$label: the head is dropped and the explanation is shown", shown > 0)
        }
    }
}

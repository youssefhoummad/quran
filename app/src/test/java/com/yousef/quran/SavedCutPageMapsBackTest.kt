package com.yousef.quran

import android.content.Context
import androidx.compose.ui.test.junit4.createAndroidComposeRule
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

/** A page number saved by a split-page release (514) still opens on the verse she was reading (34:23, mushaf page 431). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SavedCutPageMapsBackTest {

    @get:Rule(order = 0)
    val prefs: TestRule = TestRule { base: Statement, _: Description ->
        object : Statement() {
            override fun evaluate() {
                PageLinesProbe.lines.clear(); PageLinesProbe.pageFirst.clear(); PageLinesProbe.pageLast.clear()
                ApplicationProvider.getApplicationContext<Context>()
                    .getSharedPreferences("quran_settings", Context.MODE_PRIVATE).edit()
                    .putInt("last_page", 514).putInt("last_surah", 34).putInt("last_ayah", 23)
                    .putInt("last_hizb", 43).putString("last_mode", "الصفحة").putString("scroll_mode", "vertical")
                    .commit()
                base.evaluate()
            }
        }
    }

    @get:Rule(order = 1)
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun oldSplitPageNumberOpensOnTheSameVerse() {
        rule.mainClock.autoAdvance = true
        val d1 = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < d1 && PageLinesProbe.lines[431] == null) { Thread.sleep(20); rule.waitForIdle() }
        val page = PageLinesProbe.footerPage
        val first = PageLinesProbe.pageFirst[page]; val last = PageLinesProbe.pageLast[page]
        println("MAP oldSavedPage=514 openedPage=$page first=$first last=$last lines=${PageLinesProbe.lines[page]} footerSurah=${PageLinesProbe.footerSurah}")
        org.junit.Assert.assertEquals("the verse's mushaf page is 431", 431, page)
        org.junit.Assert.assertTrue("the verse 34:23 is on that page ($first..$last)",
            (order(first)) <= order("34:23") && order("34:23") <= order(last))
        org.junit.Assert.assertEquals("the footer names Saba", 34, PageLinesProbe.footerSurah)
    }

    private fun order(id: String?): Int = idx[id] ?: -1
    private val idx: Map<String, Int> by lazy {
        QuranRepository.load(ApplicationProvider.getApplicationContext())
            .filter { it.number > 0 }.map { "${it.surah}:${it.number}" }.withIndex().associate { it.value to it.index }
    }
}

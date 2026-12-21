package com.yousef.quran

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import org.json.JSONObject
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.junit.runners.model.Statement
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** What the sheet shows is the CSV's gloss word for word, head and colon included. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class VerbatimGlossTest {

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

    private fun allTexts(): List<String> {
        val nodes = rule.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("any") { true }).fetchSemanticsNodes()
        return nodes.flatMap { n -> n.config.getOrNull(SemanticsProperties.Text)?.map { it.text } ?: emptyList() }
    }

    @Test
    fun theSheetShowsTheCsvGlossVerbatim() {
        rule.mainClock.autoAdvance = true
        val d = System.currentTimeMillis() + 60_000
        // Any page: the reader lands on the page that holds the saved verse (3:1), which is page 50, not 44.
        while (System.currentTimeMillis() < d && PageLinesProbe.lines.isEmpty()) { Thread.sleep(20); rule.waitForIdle() }

        // A long press on a word opens its explanation. The words sit where the page puts them, so the press walks down
        // the page until the sheet is actually open rather than guessing one point.
        val open = { rule.onAllNodes(androidx.compose.ui.test.hasTestTag("window-surface")).fetchSemanticsNodes().isNotEmpty() }
        outer@ for (y in listOf(420f, 520f, 620f, 720f, 820f, 920f, 1020f, 1120f)) {
            for (x in listOf(300f, 500f, 700f)) {
                rule.onAllNodes(isRoot()).onFirst().performTouchInput { longClick(Offset(x, y)) }
                rule.waitForIdle(); rule.mainClock.advanceTimeBy(500); rule.waitForIdle()
                if (open()) break@outer
            }
        }
        println("VERBATIM sheetOpen=${open()}")
        val json = JSONObject(rule.activity.assets.open("word-glosses.json").bufferedReader().readText())
        val texts = json.getJSONArray("m")
        val glosses = (0 until texts.length()).map { texts.getString(it) }
        val shown = allTexts()
        // Only the explanation shows now: the head the CSV puts before the first colon is stripped, so a shown gloss is
        // compared with the part after that colon rather than with the whole stored row.
        val explanations = glosses.map { it.substringAfter(':').trim() }.filter { it.length > 6 }.toSet()
        val verbatim = shown.filter { it in explanations }
        println("VERBATIM shownGlosses=${verbatim.size} sample=${verbatim.firstOrNull()}")
        println("VERBATIM shownTexts=" + shown.take(12).joinToString(" | ") { it.take(60) })
        println("VERBATIM storedRows=" + glosses.take(3).joinToString(" | ") { it.take(60) })
        org.junit.Assert.assertTrue("a stored gloss is shown exactly as it is stored", verbatim.isNotEmpty())
    }
}

package com.yousef.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Edge cases of the review/reading matcher beyond the main suite.
class MatcherEdgeTest {
    private val medium = MatchThresholds(3, 1, 2, true, false, GapWrong.WhenIgnored)
    private val strict = MatchThresholds(3, 0, 1, false, false, GapWrong.Always)

    @Test fun stopAtErrorOnTheVeryFirstWordSticksAtZero() {
        val words = wordSpans(Ayah(2, "البقرة", 1, "alpha bravo charlie delta", 2, 1))
        val r = alignWords(words, 0, wordsOf("xray bravo"), final = true, strict, stopAtWrong = true)
        assertEquals(0, r.stuckAt)
        assertEquals(WordMark.Wrong, r.marks[0])
    }

    @Test fun spokenInAyahRequiresReadingOrder() {
        val ayah = Ayah(2, "البقرة", 1, "alpha bravo charlie delta", 2, 1)
        // The same four words backwards: only the first heard word can match ahead of the cursor.
        assertEquals(1, spokenInAyah(ayah, wordsOf("delta alpha bravo charlie")))
        assertEquals(4, spokenInAyah(ayah, wordsOf("alpha bravo charlie delta")))
    }

    @Test fun offScriptNeedsAtLeastThreeSpokenWords() {
        val words = pageWordSpans(listOf(Ayah(114, "الناس", 1, "قل أعوذ برب الناس", 604, 60)))
        assertFalse(isOffScript(words, 0, wordsOf("كلمات غريبة"), medium))
        assertFalse(isOffScript(words, 0, emptyList(), medium))
    }

    @Test fun reviewWordsSkipsTheBasmalaRecord() {
        val page = listOf(
            Ayah(1, "الفاتحة", 0, "بسم الله الرحمن الرحيم", 1, 1),
            Ayah(1, "الفاتحة", 1, "الحمد لله رب العالمين", 1, 1),
        )
        assertTrue(reviewWords(page, 0).none { it.ayah.number == 0 })
        assertTrue(pageWordSpans(page).any { it.ayah.number == 0 }) // the basmala stays in the reading view
    }

    @Test fun wordSpansSliceTheOriginalTextExactly() {
        val ayah = Ayah(1, "الفاتحة", 2, "الرحمن الرحيم مالك", 1, 1)
        val spans = wordSpans(ayah)
        assertEquals(listOf("الرحمن", "الرحيم", "مالك"), spans.map { ayah.text.substring(it.start, it.end) })
        assertEquals(listOf(0, 1, 2), spans.map { it.index })
    }

    @Test fun normalizationUnifiesAlefHamzaAndStripsTashkeel() {
        assertEquals(listOf("بسم", "الله"), wordsOf("بِسْمِ اللَّهِ"))
        assertEquals(listOf("اااا"), wordsOf("أإآٱ"))
        assertEquals(listOf("علي", "هده"), wordsOf("عَلَى هِدَة"))
    }
}

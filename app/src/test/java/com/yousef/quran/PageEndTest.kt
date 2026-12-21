package com.yousef.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PageEndTest {
    private val t = MatchThresholds(minLength = 3, editsShort = 1, editsLong = 2, prefix = true, phonetic = false, gapWrong = GapWrong.WhenIgnored)
    private val page = listOf(
        Ayah(114, "الناس", 1, "قل أعوذ برب الناس", 604, 60),
        Ayah(114, "الناس", 2, "ملك الناس", 604, 60),
        Ayah(114, "الناس", 3, "إله الناس", 604, 60),
        Ayah(114, "الناس", 4, "من شر الوسواس الخناس", 604, 60),
        Ayah(114, "الناس", 5, "الذي يوسوس في صدور الناس", 604, 60),
    )
    private val words = pageWordSpans(page)

    @Test fun fullPageReadReachesTheLastWordWithoutAnyWrongMark() {
        val all = wordsOf("قل أعوذ برب الناس ملك الناس إله الناس من شر الوسواس الخناس الذي يوسوس في صدور الناس")
        var last = -1
        val wrong = HashSet<Int>()
        // Partial results grow word by word, like a recognizer does.
        for (n in 1..all.size) {
            val r = alignWords(words, 0, all.take(n), final = false, t, stopAtWrong = false)
            wrong += r.marks.filterValues { it == WordMark.Wrong }.keys
            last = maxOf(last, r.marks.keys.maxOrNull() ?: -1)
        }
        assertTrue(wrong.isEmpty())
        assertEquals(words.size - 1, last)
        val fin = alignWords(words, 0, all, final = true, t, stopAtWrong = false)
        assertEquals(words.size - 1, fin.marks.keys.max())
        assertTrue(fin.marks.values.none { it == WordMark.Wrong })
    }

    @Test fun speechAfterTheLastWordIsNotOffScriptAndNeverFlagsAWord() {
        val trailing = wordsOf("قل أعوذ برب الفلق من شر ما خلق")
        assertFalse(isOffScript(words, words.size, trailing, t))
        val r = alignWords(words, words.size, trailing, final = true, t, stopAtWrong = false)
        assertTrue(r.marks.isEmpty())
    }

    @Test fun noWrongAyahWhenNothingIsDue() {
        val spoken = wordsOf("قل أعوذ برب الناس ملك الناس إله الناس")
        // The wrong-ayah finder still ranks ayahs; the app now skips it when no ayah is due (see checkWrongAyah).
        assertTrue(wrongAyahWord(page, page.toSet(), spoken) == null)
        assertNull(wrongAyahWord(page, page.toSet(), emptyList()))
    }
}

class EarlyFlagTest {
    private val t = MatchThresholds(minLength = 3, editsShort = 1, editsLong = 2, prefix = true, phonetic = false, gapWrong = GapWrong.WhenIgnored)
    private val words = pageWordSpans(listOf(Ayah(114, "الناس", 1, "قل أعوذ برب الناس ملك الناس إله الناس", 604, 60)))

    @Test fun skippedWordIsFlaggedInThePartialWithoutWaitingForAnotherWord() {
        // "أعوذ" garbled, then "برب" heard exactly as the newest word of a partial result.
        val r = alignWords(words, 0, wordsOf("قل خخخخ برب"), final = false, t, stopAtWrong = false)
        assertEquals(WordMark.Wrong, r.marks[1])
        assertEquals(WordMark.Correct, r.marks[2])
    }

    @Test fun garbledFirstWordAfterSeekingIsNotWrong() {
        val spoken = wordsOf("خخخخ أعوذ برب الناس")
        val at = findStart(words, spoken, t)
        assertTrue(at >= 1)
        val r = alignWords(words.drop(at), 0, spoken, final = true, t, stopAtWrong = false)
        assertTrue(r.marks.values.none { it == WordMark.Wrong })
    }
}

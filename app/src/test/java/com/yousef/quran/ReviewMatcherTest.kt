package com.yousef.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReviewMatcherTest {
    private val ayah = Ayah(2, "البقرة", 1, "alpha bravo charlie delta echo", 2, 1)

    @Test fun wrongAyahNeedsFourDistinctExactWords() {
        assertNull(wrongAyahWord(listOf(ayah), emptySet(), wordsOf("alpha bravo charlie")))
        assertEquals(1, spokenInAyah(ayah, wordsOf("alpha alpha alpha alpha")))
        assertEquals(ayah, wrongAyahWord(listOf(ayah), emptySet(), wordsOf("alpha bravo charlie delta"))?.ayah)
    }

    @Test fun ambiguousAyahMatchIsSuppressed() {
        val same = ayah.copy(number = 2, text = "alpha bravo charlie delta echo")
        assertNull(wrongAyahWord(listOf(ayah, same), emptySet(), wordsOf("alpha bravo charlie delta")))
    }

    // Her answer (84921736): the alert comes in the middle of the recitation, so a partial result that is still growing
    // must be judged as it grows: three words of another ayah are not enough, the fourth flags it.
    @Test fun growingPartialOfAnotherAyahIsFlaggedOnTheFourthWord() {
        val first = Ayah(2, "البقرة", 1, "alpha bravo charlie delta echo", 2, 1)
        val second = Ayah(2, "البقرة", 2, "foxtrot golf hotel india juliet", 2, 1)
        val page = listOf(first, second)
        assertNull(wrongAyahWord(page, setOf(first), wordsOf("foxtrot golf hotel")))
        assertEquals(second, wrongAyahWord(page, setOf(first), wordsOf("foxtrot golf hotel india"))?.ayah)
    }

    @Test fun growingPartialOfTheDueAyahIsNeverFlagged() {
        val first = Ayah(2, "البقرة", 1, "alpha bravo charlie delta echo", 2, 1)
        val second = Ayah(2, "البقرة", 2, "foxtrot golf hotel india juliet", 2, 1)
        val page = listOf(first, second)
        for (n in 1..5) assertNull(wrongAyahWord(page, setOf(first, second), wordsOf("alpha bravo charlie delta echo").take(n)))
    }

    @Test fun dueAyahIsNeverReturnedAsWrongCandidate() {
        assertNull(wrongAyahWord(listOf(ayah), setOf(ayah), wordsOf("alpha bravo charlie delta")))
    }

    @Test fun reReadingAnEarlierAyahIsNotAMistake() {
        // Her decision: repeating an ayah that was already read (or that is before the chosen start) is not wrong.
        val earlier = Ayah(2, "البقرة", 0 + 1, "alpha bravo charlie delta echo", 2, 1)
        val due = Ayah(2, "البقرة", 2, "echo foxtrot golf hotel", 2, 1)
        assertNull(wrongAyahWord(listOf(earlier, due), setOf(due), wordsOf("alpha bravo charlie delta"), excluded = setOf(earlier)))
    }

    @Test fun alignmentMarksExactWordsAndLeavesUncertainWordsUnscored() {
        val expected = wordSpans(ayah)
        val thresholds = MatchThresholds(3, 0, 0, false, false, GapWrong.Never)
        val aligned = alignWords(expected, 0, wordsOf("alpha bravo"), final = true, t = thresholds, stopAtWrong = false)
        assertEquals(WordMark.Correct, aligned.marks[0])
        assertEquals(WordMark.Correct, aligned.marks[1])
        assertEquals(-1, aligned.stuckAt)
    }

    private val page = listOf(
        Ayah(2, "البقرة", 1, "alpha bravo charlie delta", 2, 1),
        Ayah(2, "البقرة", 2, "echo foxtrot golf hotel", 2, 1),
        Ayah(2, "البقرة", 3, "india juliet kilo lima", 2, 1),
    )
    private val medium = MatchThresholds(3, 1, 2, true, false, GapWrong.WhenIgnored)

    @Test fun seekFindsStartInTheMiddleOfThePage() {
        val expected = pageWordSpans(page)
        val at = findStart(expected, wordsOf("echo foxtrot golf"), medium)
        assertEquals(4, at)
    }

    @Test fun seekFindsStartWithFuzzyWords() {
        val expected = pageWordSpans(page)
        val at = findStart(expected, wordsOf("ech foxtrott golf"), medium)
        assertEquals(4, at)
    }

    @Test fun seekRefusesWeakEvidence() {
        val expected = pageWordSpans(page)
        // One word alone never seeks, and words with no good position score below the minimum.
        assertEquals(-1, findStart(expected, wordsOf("echo"), medium))
        assertEquals(-1, findStart(expected, wordsOf("zebra xray"), medium))
    }

    @Test fun seekPrefersTheBestPositionOverALaterPartialOne() {
        val repeated = listOf(
            Ayah(2, "البقرة", 1, "alpha bravo charlie", 2, 1),
            Ayah(2, "البقرة", 2, "echo alpha bravo", 2, 1),
        )
        val expected = pageWordSpans(repeated)
        assertEquals(0, findStart(expected, wordsOf("alpha bravo charlie"), medium))
    }

    @Test fun warshSpellingMatchesStandardRecognizerOutput() {
        // Warsh writes الصلوة with و; recognizers output the standard الصلاة.
        assertEquals(WordMatch.Close, compareWords(wordsOf("الصلوة").first(), wordsOf("الصلاة").first(), medium))
        assertEquals(WordMatch.Close, compareWords(wordsOf("الزكوة").first(), wordsOf("الزكاة").first(), medium))
    }

    @Test fun prefixMatchGoesBothWays() {
        // The recognizer cut the word short, or ran it into the next word.
        assertEquals(WordMatch.Close, compareWords("bravo", "brav", medium))
        assertEquals(WordMatch.Close, compareWords("bravo", "bravoc", medium))
    }

    @Test fun phoneticFoldCoversMoreConfusableLetters() {
        val lenient = MatchThresholds(2, 1, 3, true, true, GapWrong.Never)
        assertEquals(WordMatch.Close, compareWords("ثلاثة", "سَلاسَة".let { wordsOf(it).first() }, lenient))
    }
}

class WrongWordMarkingTest {
    private val ayah = Ayah(2, "البقرة", 1, "alpha bravo charlie delta echo foxtrot", 2, 1)
    private val strict = MatchThresholds(3, 0, 1, false, false, GapWrong.Always)

    @Test fun skippedWordIsReportedWrongFromTheSameResultThatMarksIt() {
        val words = wordSpans(ayah)
        val r = alignWords(words, 0, wordsOf("alpha charlie delta"), final = true, t = strict, stopAtWrong = false)
        assertEquals(setOf(words[1]), wrongSpans(words, r))
    }

    @Test fun stoppingWordIsWrongToo() {
        val words = wordSpans(ayah)
        val r = alignWords(words, 0, wordsOf("alpha charlie delta"), final = true, t = strict, stopAtWrong = true)
        assertEquals(1, r.stuckAt)
        assertEquals(setOf(words[1]), wrongSpans(words, r))
    }

    @Test fun correctReadingHasNoWrongWords() {
        val words = wordSpans(ayah)
        val r = alignWords(words, 0, wordsOf("alpha bravo charlie"), final = true, t = strict, stopAtWrong = false)
        assertEquals(emptySet<WordSpan>(), wrongSpans(words, r))
    }
}

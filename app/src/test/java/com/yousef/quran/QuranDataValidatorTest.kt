package com.yousef.quran

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranDataValidatorTest {
    private val referenceCounts = intArrayOf(
        7,285,200,175,122,167,206,76,130,109,121,111,44,54,99,128,110,105,99,134,111,76,119,62,77,226,95,88,69,59,
        33,30,73,54,46,82,182,86,72,84,53,50,89,56,36,34,39,29,18,45,60,47,61,55,77,99,28,21,24,13,14,11,11,18,12,
        12,31,52,52,44,30,28,18,55,39,31,50,40,45,42,29,19,36,25,22,17,19,26,32,20,15,21,11,8,8,20,5,8,9,11,10,8,3,
        9,5,5,6,3,6,3,5,4,5,6
    )

    @Test fun referenceCountsMatchWarshEdition() {
        assertEquals(114, QuranDataValidator.expectedAyahCounts.size)
        assertEquals(6214, QuranDataValidator.expectedAyahCounts.sum())
        assertArrayEquals(referenceCounts, QuranDataValidator.expectedAyahCounts)
    }

    @Test fun acceptsCompleteOrderedCorpusWithBasmalaRecord() {
        QuranDataValidator.validate(validCorpus())
    }

    @Test fun rejectsMissingOrDuplicatedAyah() {
        val valid = validCorpus()
        assertThrows(IllegalArgumentException::class.java) { QuranDataValidator.validate(valid.drop(1)) }
        val duplicate = valid.toMutableList().also { it[2] = it[1] }
        assertThrows(IllegalArgumentException::class.java) { QuranDataValidator.validate(duplicate) }
    }

    @Test fun rejectsBadPageOrHizbSequence() {
        val badPage = validCorpus().toMutableList().also { it[20] = it[20].copy(page = 0) }
        assertThrows(IllegalArgumentException::class.java) { QuranDataValidator.validate(badPage) }
        val regressedPage = validCorpus().toMutableList().also { it[100] = it[100].copy(page = 1) }
        assertThrows(IllegalArgumentException::class.java) { QuranDataValidator.validate(regressedPage) }
        val badHizb = validCorpus().toMutableList().also { it[20] = it[20].copy(hizb = 61) }
        assertThrows(IllegalArgumentException::class.java) { QuranDataValidator.validate(badHizb) }
    }

    @Test fun rejectsEmptyTextAndWrongSurahCounts() {
        val blank = validCorpus().toMutableList().also { it[10] = it[10].copy(text = " ") }
        assertThrows(IllegalArgumentException::class.java) { QuranDataValidator.validate(blank) }
        val wrongCount = validCorpus().toMutableList().also { it[8] = it[8].copy(number = 99) }
        assertThrows(IllegalArgumentException::class.java) { QuranDataValidator.validate(wrongCount) }
    }

    private fun validCorpus(): List<Ayah> = buildList {
        var global = 0
        for (surah in 1..114) {
            if (surah == 1) {
                val page = 1 + global * 603 / (QuranDataValidator.EXPECTED_RECORDS - 1)
                val hizb = 1 + global * 59 / (QuranDataValidator.EXPECTED_RECORDS - 1)
                add(Ayah(1, "سورة1", 0, "بسم الله", page, hizb)); global++
            }
            repeat(referenceCounts[surah - 1]) { local ->
                val page = 1 + global * 603 / (QuranDataValidator.EXPECTED_RECORDS - 1)
                val hizb = 1 + global * 59 / (QuranDataValidator.EXPECTED_RECORDS - 1)
                add(Ayah(surah, "سورة$surah", local + 1, "word${global} next${global}", page, hizb))
                global++
            }
        }
    }
}

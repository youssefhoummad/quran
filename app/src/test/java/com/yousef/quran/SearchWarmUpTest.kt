package com.yousef.quran

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The search index is built ahead on a background thread as soon as the mushaf is loaded, so the first query does not pay
 * for it. Building it early must not change a single result.
 */
class SearchWarmUpTest {

    private fun ayah(surah: Int, number: Int, text: String, page: Int = 1) =
        Ayah(surah = surah, surahName = "سورة", number = number, text = text, page = page, hizb = 1)

    private val source = listOf(
        ayah(1, 1, "بسم الله الرحمن الرحيم"),
        ayah(1, 2, "الحمد لله رب العالمين"),
        ayah(2, 1, "الرحمن علم القرآن"),
        ayah(2, 2, "الصبر والصلاة"),
    )

    @Test
    fun warmingUpTheIndexChangesNothing() {
        QuranSearch.warmUp(source)
        val warmed = QuranSearch.search(source, "الرحمن")
        val again = QuranSearch.search(source, "الرحمن")
        assertEquals(warmed.hits.size, again.hits.size)
        assertEquals(warmed.hits.map { it.ayah }, again.hits.map { it.ayah })
        assertEquals(2, warmed.hits.size)
    }

    @Test
    fun aColdSearchFindsTheSameAsAWarmOne() {
        // A different list object: the index is rebuilt for it, and the answer must not depend on which came first.
        val copy = source.toList()
        val cold = QuranSearch.search(copy, "الصبر")
        QuranSearch.warmUp(copy)
        val warm = QuranSearch.search(copy, "الصبر")
        assertEquals(cold.hits.map { it.ayah }, warm.hits.map { it.ayah })
        assertEquals(1, warm.hits.size)
    }
}

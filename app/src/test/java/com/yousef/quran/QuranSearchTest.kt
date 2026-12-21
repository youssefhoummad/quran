package com.yousef.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranSearchTest {
    private fun ayah(n: Int, text: String) = Ayah(1, "الفاتحة", n, text, 1, 1)

    @Test fun daggerAlefMatchesWithAndWithoutTheDagger() {
        // The Warsh text carries the dagger alef (U+0670); a query typed either way finds the ayah.
        val source = listOf(ayah(1, "الرحْمَٰنِ الرحيم"))
        assertEquals(1, QuranSearch.search(source, "الرحمن").total)
        assertEquals(1, QuranSearch.search(source, "الرحمان").total)
    }

    @Test fun taMarbutaAndTashkeelAreFoldedAway() {
        val source = listOf(ayah(1, "هذه رحمةٌ واسعة"))
        assertEquals(1, QuranSearch.search(source, "رحمه").total)
        assertEquals(1, QuranSearch.search(source, "رَحْمَة").total)
    }

    @Test fun snippetRangeWrapsTheOriginalMatchedText() {
        val source = listOf(ayah(1, "بسم الله الرحمن الرحيم مالك يوم الدين"))
        val hit = QuranSearch.search(source, "الرحمن").hits.single()
        assertTrue(hit.from >= 0 && hit.to <= hit.snippet.length && hit.from < hit.to)
        assertEquals("الرحمن", hit.snippet.substring(hit.from, hit.to))
    }

    @Test fun resultsAreCappedButTheTotalIsExact() {
        val many = QuranSearch.MAX_RESULTS + 100
        val source = (1..many).map { ayah(it, "alpha word$it") }
        val outcome = QuranSearch.search(source, "alpha")
        assertEquals(QuranSearch.MAX_RESULTS, outcome.hits.size)
        assertEquals(many, outcome.total)
    }

    // Her question (87086566): a word typed in the modern spelling must find the rasm as the mushaf writes it.
    @Test fun modernSpellingFindsTheRasmSpelling() {
        val source = listOf(
            ayah(1, "وأقيموا الصلوٰة وآتوا الزكوٰة"),
            ayah(2, "لكم في الحيوٰة الدنيا"),
            ayah(3, "يـٰٓأيها الذين آمنوا"),
            ayah(4, "ولا تقبل منها شيـًٔا"),
            ayah(5, "والتورىٰة والإنجيل"),
        )
        assertEquals(1, QuranSearch.search(source, "الصلاة").total)
        assertEquals(1, QuranSearch.search(source, "الزكاة").total)
        assertEquals(1, QuranSearch.search(source, "الحياة").total)
        assertEquals(1, QuranSearch.search(source, "يا أيها").total)
        assertEquals(1, QuranSearch.search(source, "شيئا").total)
        assertEquals(1, QuranSearch.search(source, "التوراة").total)
        // The rasm spelling itself still finds it, both ways round.
        assertEquals(1, QuranSearch.search(source, "الصلوة").total)
        assertEquals(1, QuranSearch.search(source, "الحيوة").total)
    }

    @Test fun aSurahWordIsStillFoundExactlyOncePerAyah() {
        val source = listOf(
            ayah(1, "فاتوا بسورة من مثله"),
            ayah(2, "سورة أنزلناها"),
            ayah(3, "قل أعوذ برب الناس"),
        )
        assertEquals(2, QuranSearch.search(source, "سورة").total)
    }

    @Test fun blankQueryMatchesNothing() {
        val source = listOf(ayah(1, "بسم الله"))
        assertEquals(0, QuranSearch.search(source, "   ").total)
        assertEquals(0, QuranSearch.search(source, "\u064E").total) // a lone vowel mark folds to nothing
    }
}

package com.yousef.quran

import org.junit.Assert.assertEquals
import org.junit.Test

/** One gloss per word: the fewest words, ties to the first source. */
class ShortestGlossTest {

    @Test
    fun takesTheFewestWords() {
        val two = listOf(
            "السراج في بيان غريب القرآن - الخضيري" to "ماء كثير يخرج من الأرض فينفجر منها عيوناً",
            "التبيان في تفسير غريب القرآن - ابن الهائم" to "ينشق ويخرج",
        )
        assertEquals("ينشق ويخرج", LocalExtras.shortestGloss(two))
    }

    @Test
    fun aTieKeepsTheFirstSource() {
        assertEquals("شرح قصير", LocalExtras.shortestGloss(listOf("أ" to "شرح قصير", "ب" to "شرح آخر")))
    }

    @Test
    fun oneGlossIsLeftAlone() {
        assertEquals("معنى واحد", LocalExtras.shortestGloss(listOf("أ" to "معنى واحد")))
    }

    @Test
    fun emptyGivesEmpty() {
        assertEquals("", LocalExtras.shortestGloss(emptyList()))
    }
}

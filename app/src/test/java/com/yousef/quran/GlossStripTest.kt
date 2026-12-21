package com.yousef.quran

import org.junit.Assert.assertEquals
import org.junit.Test

/** The head is dropped only when it is the word itself; anything else is left byte-identical. */
class GlossStripTest {
    @Test
    fun aHeadThatIsTheWordIsDropped() {
        assertEquals("اليمين، أي جهة الخير والبركة", withoutGlossHead("ٱلْمَيْمَنَةِ", "ٱلميمنة: اليمين، أي جهة الخير والبركة"))
        assertEquals("النهاية والعقبى", withoutGlossHead("ٱلْعَقَبَةَ", "العاقبة: النهاية والعقبى"))
        assertEquals("الإنسان الآدمي", withoutGlossHead("ٱلْإِنسَـٰنَ", "الإنسن: الإنسان الآدمي"))
    }

    @Test
    fun everyHeadGoes() {
        // Her rule: only the explanation is shown, so the head goes even when it is written out differently.
        assertEquals("المالك المربّي", withoutGlossHead("رَبِّ", "الرب: المالك المربّي"))
        assertEquals("الذين حلّ بهم غضب الله", withoutGlossHead("ٱلْمَغْضُوبِ", "المغضوب عليهم: الذين حلّ بهم غضب الله"))
    }

    @Test
    fun aHeadRepeatedAfterTheFirstOneGoesToo() {
        assertEquals("حشرة صغيرة", withoutGlossHead("بَعُوضَةًۭ", "بَعُوضَةًۭ: البعوضة: حشرة صغيرة"))
        // The middle segment is not the word, so it stays: it is part of the explanation.
        assertEquals("جمع يتيم: من فقد أباه صغيرًا", withoutGlossHead("ٱلْيَتَٰمَىٰ", "اليتمى: جمع يتيم: من فقد أباه صغيرًا"))
    }

    @Test
    fun aRowThatWouldBeEmptyIsKept() {
        assertEquals("الكلمة:", withoutGlossHead("الكلمة", "الكلمة:"))
    }
}

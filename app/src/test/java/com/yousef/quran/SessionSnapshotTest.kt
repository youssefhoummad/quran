package com.yousef.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// The review/reading session is encoded for rotation and decoded back from the loaded text.
class SessionSnapshotTest {
    private val page = listOf(
        Ayah(114, "الناس", 1, "قل أعوذ برب الناس", 604, 60),
        Ayah(114, "الناس", 2, "ملك الناس", 604, 60),
        Ayah(114, "الناس", 3, "إله الناس", 604, 60),
    )

    @Test fun sessionRoundTripsThroughTheEncoding() {
        val words = pageWordSpans(page)
        val snap = SessionSnapshot(
            memoActive = true, memoPage = 604, memoStartIndex = 0, memoCursor = 4, memoStuck = -1,
            memoSeeking = false, memoSeekAttempts = 1, memoSkipWords = 0, memoTick = 7,
            memoMarks = mapOf(words[0] to WordMark.Correct, words[1] to WordMark.Wrong),
            memoLive = mapOf(words[4] to WordMark.Unsure),
            memoManual = setOf(page[2]),
            memoWrong = words[5],
            memoRed = setOf(words[1], words[5]),
            readingActive = true, readingPage = 604, readingFirst = 0, readingLast = 3,
            readingLive = 3, readingShown = 2, readingStuck = -1, readingMini = true,
            readingWrong = setOf(words[2]),
        )
        val decoded = decodeSession(encodeSession(snap), page)
        assertTrue(decoded.memoActive)
        assertEquals(604, decoded.memoPage)
        assertEquals(4, decoded.memoCursor)
        assertEquals(7, decoded.memoTick)
        assertEquals(snap.memoMarks, decoded.memoMarks)
        assertEquals(snap.memoLive, decoded.memoLive)
        assertEquals(snap.memoManual, decoded.memoManual)
        assertEquals(snap.memoWrong, decoded.memoWrong)
        assertEquals(snap.memoRed, decoded.memoRed)
        assertTrue(decoded.readingActive)
        assertEquals(3, decoded.readingLast)
        assertEquals(2, decoded.readingShown)
        assertTrue(decoded.readingMini)
        assertEquals(snap.readingWrong, decoded.readingWrong)
    }

    @Test fun aReviewWithoutTheMicrophoneStaysWithoutIt() {
        // The choice is part of the session: after a rotation the review must come back silent, not start listening.
        val words = pageWordSpans(page)
        val silent = SessionSnapshot(memoActive = true, memoPage = 604, memoNoMic = true, memoTick = 3,
            memoMarks = mapOf(words[0] to WordMark.Correct))
        assertTrue(decodeSession(encodeSession(silent), page).memoNoMic)
        val listening = SessionSnapshot(memoActive = true, memoPage = 604, memoTick = 3)
        assertTrue(!decodeSession(encodeSession(listening), page).memoNoMic)
    }

    @Test fun idleSessionEncodesToNoState() {
        val decoded = decodeSession(encodeSession(SessionSnapshot()), page)
        assertTrue(!decoded.memoActive && !decoded.readingActive)
    }

    @Test fun blankAndCorruptSnapshotsRestoreNothing() {
        assertTrue(!decodeSession("", page).memoActive)
        val junk = decodeSession("ma=1;mp=abc;mm=1:1:99.0;mw=5:5:5;broken", page)
        assertTrue(junk.memoActive) // the flag survives
        assertEquals(0, junk.memoPage) // the broken number falls back to the default
        assertTrue(junk.memoMarks.isEmpty()) // an unresolvable word index is dropped
        assertNull(junk.memoWrong) // an unknown ayah is dropped
    }
}

package com.yousef.quran

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecognitionSessionGateTest {
    @Test fun backgroundStopsSessionAndForegroundDoesNotRestartIt() {
        val gate = RecognitionSessionGate()
        assertTrue(gate.start())
        assertTrue(gate.shouldContinue())
        assertTrue(gate.onBackground())
        assertFalse(gate.shouldContinue())
        assertFalse(gate.start())
        gate.onForeground()
        assertFalse(gate.shouldContinue())
        assertTrue(gate.start()) // Restart requires a new user action after returning.
        assertTrue(gate.shouldContinue())
    }

    @Test fun stoppingAnIdleGateDoesNotClaimAnActiveSession() {
        val gate = RecognitionSessionGate()
        assertFalse(gate.onBackground())
        assertFalse(gate.shouldContinue())
    }
}

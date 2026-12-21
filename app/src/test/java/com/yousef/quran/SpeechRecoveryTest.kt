package com.yousef.quran

import android.speech.SpeechRecognizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The two speech paths, decided off-device.
 *
 * Her normal path is the network one: the recognizer is asked without EXTRA_PREFER_OFFLINE, so the service uses the
 * network while it is there. The on-device model is the fallback, tried once and only after the network attempt failed.
 * The "حزمة اللغة غير متوفرة" message is only for a real language error on the network attempt.
 */
class SpeechRecoveryTest {

    private val sdk34 = 34

    @Test
    fun aNetworkFailureFallsBackToTheDeviceOnce() {
        assertEquals(SpeechRecovery.Offline,
            speechRecovery(SpeechRecognizer.ERROR_NETWORK, sdk34, offlineAttempt = false, offlineTried = false,
                online = true, triesLeft = true))
        assertEquals(SpeechRecovery.Offline,
            speechRecovery(SpeechRecognizer.ERROR_NETWORK_TIMEOUT, sdk34, offlineAttempt = false, offlineTried = false,
                online = false, triesLeft = true))
        assertEquals(SpeechRecovery.Offline,
            speechRecovery(SpeechRecognizer.ERROR_SERVER, sdk34, offlineAttempt = false, offlineTried = false,
                online = true, triesLeft = true))
    }

    @Test
    fun theDeviceIsNotTriedTwiceInARow() {
        // The offline attempt failed too, but there is a network: wait and listen again.
        assertEquals(SpeechRecovery.Again(SPEECH_NETWORK_WAIT),
            speechRecovery(SpeechRecognizer.ERROR_NETWORK, sdk34, offlineAttempt = true, offlineTried = true,
                online = true, triesLeft = true))
        // Even when the network attempt comes round again, the device is not tried a second time in the session.
        assertEquals(SpeechRecovery.Again(SPEECH_NETWORK_WAIT),
            speechRecovery(SpeechRecognizer.ERROR_NETWORK, sdk34, offlineAttempt = false, offlineTried = true,
                online = true, triesLeft = true))
    }

    @Test
    fun withNoConnectionSheIsToldThat() {
        assertEquals(SpeechRecovery.Stop(SPEECH_NO_CONNECTION),
            speechRecovery(SpeechRecognizer.ERROR_NETWORK, sdk34, offlineAttempt = true, offlineTried = true,
                online = false, triesLeft = true))
    }

    @Test
    fun aLanguageErrorOnTheNetworkAttemptIsTheRealCause() {
        // The service itself has no Arabic: the message is true, and the network attempt is what produced it.
        // With a connection the honest words are that this phone cannot recognise Arabic, not that the pack is missing
        // because of the connection; with no connection the pack is the thing she is told about.
        assertEquals(SpeechRecovery.Stop(SPEECH_NO_ARABIC),
            speechRecovery(SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE, sdk34, offlineAttempt = false, offlineTried = false,
                online = true, triesLeft = true))
        assertEquals(SpeechRecovery.Stop(SPEECH_NO_ARABIC),
            speechRecovery(SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED, sdk34, offlineAttempt = false, offlineTried = false,
                online = true, triesLeft = true))
        assertEquals(SpeechRecovery.Stop(SPEECH_NO_PACK),
            speechRecovery(SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE, sdk34, offlineAttempt = false, offlineTried = false,
                online = false, triesLeft = true))
    }

    @Test
    fun everyLanguageFailureEndsOnTheOnePlainSentence() {
        // Whatever the route - on-device or network, online or not - a language failure ends on the same short line:
        // this phone cannot do Arabic speech, and the review works without the microphone. No pack instructions.
        assertEquals(SpeechRecovery.Stop(SPEECH_NO_ARABIC),
            speechRecovery(SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE, sdk34, offlineAttempt = true, offlineTried = true,
                online = false, triesLeft = true))
        assertEquals(SpeechRecovery.Stop(SPEECH_NO_ARABIC),
            speechRecovery(SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED, sdk34, offlineAttempt = true, offlineTried = true,
                online = true, triesLeft = true))
        assertTrue("the line says the review works without the microphone", SPEECH_NO_ARABIC.contains("بدون ميكروفون"))
        assertFalse("and asks her to install nothing", SPEECH_NO_ARABIC.contains("إعدادات") || SPEECH_NO_ARABIC.contains("الحزمة"))
    }

    @Test
    fun silenceAndNoMatchSimplyListenAgain() {
        assertEquals(SpeechRecovery.Restart,
            speechRecovery(SpeechRecognizer.ERROR_NO_MATCH, sdk34, false, false, true, true))
        assertEquals(SpeechRecovery.Restart,
            speechRecovery(SpeechRecognizer.ERROR_SPEECH_TIMEOUT, sdk34, false, false, true, true))
    }

    @Test
    fun theQuickRetriesAreLimited() {
        assertEquals(SpeechRecovery.Again(SPEECH_BUSY_WAIT),
            speechRecovery(SpeechRecognizer.ERROR_RECOGNIZER_BUSY, sdk34, false, false, true, triesLeft = true))
        assertEquals(SpeechRecovery.Stop(SPEECH_GAVE_UP),
            speechRecovery(SpeechRecognizer.ERROR_RECOGNIZER_BUSY, sdk34, false, false, true, triesLeft = false))
        assertEquals(SpeechRecovery.Stop(SPEECH_GAVE_UP),
            speechRecovery(SpeechRecognizer.ERROR_CLIENT, sdk34, false, false, true, triesLeft = false))
    }

    @Test
    fun thePermissionAndAudioMessagesAreUnchanged() {
        assertEquals(SpeechRecovery.Stop(SPEECH_NO_PERMISSION),
            speechRecovery(SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS, sdk34, false, false, true, true))
        assertEquals(SpeechRecovery.Stop(SPEECH_NO_AUDIO),
            speechRecovery(SpeechRecognizer.ERROR_AUDIO, sdk34, false, false, true, true))
    }

    @Test
    fun languageErrorsOnlyExistFromApi33() {
        assertTrue(isLanguageError(SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE, 33))
        assertFalse(isLanguageError(SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE, 32))
        assertFalse(isLanguageError(SpeechRecognizer.ERROR_NETWORK, 34))
    }
}

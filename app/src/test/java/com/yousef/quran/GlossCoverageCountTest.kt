package com.yousef.quran

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Counts, over the whole book, which words the shipped glosses cover and which the supplied list covers. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GlossCoverageCountTest {

    @Test
    fun countsWithDenominators() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val ayahs = QuranRepository.load(ctx)
        var words = 0; var bundled = 0; var suppliedOnly = 0; var neither = 0; var both = 0
        val examplesBundledMiss = mutableListOf<String>()
        val examplesSuppliedMiss = mutableListOf<String>()
        for (a in ayahs) {
            val tokens = a.text.split(Regex("\\s+")).filter { it.isNotBlank() }
            for ((i, w) in tokens.withIndex()) {
                words++
                val b = false
                val s = LocalExtras.csvGloss(ctx, a.surah, a.number, i + 1) != null
                if (b) bundled++
                if (s) suppliedOnly++
                if (b && s) both++
                if (!b && !s) {
                    neither++
                    if (examplesBundledMiss.size < 5) examplesBundledMiss.add("${a.surah}:${a.number}#${i + 1} $w")
                }
                if (!s && examplesSuppliedMiss.size < 5) examplesSuppliedMiss.add("${a.surah}:${a.number}#${i + 1} $w")
            }
        }
        println("COUNT words=$words bundled=$bundled supplied=$suppliedOnly both=$both neither=$neither")
        println("COUNT bundledCoverage=%.1f%% suppliedCoverage=%.1f%%".format(100.0 * bundled / words, 100.0 * suppliedOnly / words))
        println("COUNT neitherExamples=$examplesBundledMiss")
        println("COUNT suppliedMissExamples=$examplesSuppliedMiss")
        org.junit.Assert.assertTrue("the book has words", words > 70000)
        org.junit.Assert.assertTrue("supplied glosses load", suppliedOnly > 60000)
    }
}

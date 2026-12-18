package fr.nanou974.melobilles.core

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AudioTest {
    @Test
    fun pentatonicOctaveDoublesTheFrequency() {
        assertEquals(PentatonicScale.frequency(0) * 2, PentatonicScale.frequency(5), 1e-9)
        assertEquals(PentatonicScale.frequency(0) * 4, PentatonicScale.frequency(10), 1e-9)
    }

    @Test
    fun pitchRisesWithTheDegree() {
        for (d in 0 until 14) {
            assertTrue(PentatonicScale.frequency(d + 1) > PentatonicScale.frequency(d))
        }
    }

    @Test
    fun plotNotesGoFromLowOnTheLeftToHighOnTheRight() {
        assertEquals(0, PentatonicScale.plotDegree(0.1f))
        assertEquals(PentatonicScale.PLOT_DEGREES - 1, PentatonicScale.plotDegree(8.9f))
        assertTrue(PentatonicScale.plotDegree(2f) < PentatonicScale.plotDegree(7f))
    }

    @Test
    fun slotNotesRiseWithTheGain() {
        val degrees = BoardLayout.SLOT_GAINS.map { PentatonicScale.slotDegree(it) }
        val center = degrees[BoardLayout.SLOT_COUNT / 2]
        assertEquals(degrees.max(), center)
        assertTrue(PentatonicScale.slotDegree(8) > PentatonicScale.slotDegree(4))
        assertTrue(PentatonicScale.slotDegree(4) > PentatonicScale.slotDegree(1))
        // Les notes de cases restent plus aiguës que les notes de plots les plus graves.
        assertTrue(degrees.min() >= PentatonicScale.SLOT_FIRST_DEGREE)
    }

    @Test
    fun synthesizedNotesAreAudibleAndDoNotClip() {
        val notes = listOf(ToneSynth.marimba(440.0), ToneSynth.bell(880.0))
        for (samples in notes) {
            val peak = samples.maxOf { abs(it.toInt()) }
            assertTrue(peak > 3000, "note trop faible : $peak")
            assertTrue(peak < Short.MAX_VALUE, "note écrêtée")
            assertEquals(0, samples.last().toInt(), "la note doit finir en silence (pas de claquement)")
        }
    }

    @Test
    fun wavFileHasTheExpectedHeaderAndSize() {
        val samples = ToneSynth.marimba(440.0, 0.1)
        val wav = WavEncoder.encode(samples)
        assertEquals("RIFF", String(wav, 0, 4, Charsets.US_ASCII))
        assertEquals("WAVE", String(wav, 8, 4, Charsets.US_ASCII))
        assertEquals(44 + samples.size * 2, wav.size)
    }
}

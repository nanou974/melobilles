package fr.nanou974.melobilles.core

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ThemesTest {
    @Test
    fun themeChangesEveryFiveLevelsThenCycles() {
        assertEquals(0, ThemeSchedule.index(1, 4))
        assertEquals(0, ThemeSchedule.index(5, 4))
        assertEquals(1, ThemeSchedule.index(6, 4))
        assertEquals(3, ThemeSchedule.index(20, 4))
        assertEquals(0, ThemeSchedule.index(21, 4))
        assertEquals(1, ThemeSchedule.cycle(21, 4))
    }

    @Test
    fun everyInstrumentMakesAudibleNonClippingNotes() {
        for (instrument in Instrument.entries) {
            for (degree in 0 until PentatonicScale.PLOT_DEGREES) {
                val samples = instrument.render(PentatonicScale.frequency(degree))
                val peak = samples.maxOf { abs(it.toInt()) }
                assertTrue(peak > 3000, "$instrument degré $degree trop faible : $peak")
                assertTrue(peak < Short.MAX_VALUE, "$instrument degré $degree écrête")
            }
        }
    }
}

class MelodyTest {
    @Test
    fun frereJacquesHasTheRightNotesAndLoops() {
        val m = Melody.FRERE_JACQUES
        assertEquals(32, m.semitones.size)
        assertEquals(listOf(0, 2, 4, 0), m.semitones.take(4))
        val player = MelodyPlayer(m)
        repeat(m.semitones.size) { player.advance() }
        assertEquals(m.semitones.first(), player.peek())
    }

    @Test
    fun notesAreInAMajorScale() {
        val major = setOf(0, 2, 4, 5, 7, 9, 11)
        for (n in Melody.FRERE_JACQUES.semitones) assertTrue(Math.floorMod(n, 12) in major)
    }
}

class MelodiesTest {
    @Test
    fun everyMelodyIsPlayableAndAudibleAndNamed() {
        for (m in Melodies.ALL) {
            assertTrue(m.semitones.size in 20..80, "${m.name} : ${m.semitones.size} notes")
            assertTrue(m.distinctNotes.size <= 16, "${m.name} : trop de notes différentes")
            val f = m.distinctNotes.map { m.frequency(it) }
            assertTrue(f.min() > 200.0 && f.max() < 1700.0, "${m.name} : tessiture ${f.min()}–${f.max()} Hz")
        }
        assertEquals(Melodies.ALL.size, Melodies.ALL.map { it.name }.toSet().size)
    }

    @Test
    fun theMelodyChangesWithEveryLevelAndLoops() {
        assertEquals(Melody.FRERE_JACQUES, Melodies.forLevel(1))
        assertTrue(Melodies.forLevel(2) !== Melodies.forLevel(1))
        assertEquals(Melodies.forLevel(1), Melodies.forLevel(1 + Melodies.ALL.size))
    }

    @Test
    fun parserReadsAccidentalsAndOctaves() {
        assertEquals(listOf(0, 1, 11, -2, 14), Melody.parse("t", "C4 C#4 B4 Bb3 D5").semitones)
    }
}

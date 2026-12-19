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

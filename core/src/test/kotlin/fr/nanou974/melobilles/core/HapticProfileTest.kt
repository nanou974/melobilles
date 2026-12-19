package fr.nanou974.melobilles.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HapticProfileTest {
    private val max = BoardLayout.SLOT_GAINS.max()

    @Test
    fun theCenterSlotVibratesLongestAndStrongest() {
        val center = HapticProfile.slot(max, max)
        assertEquals(HapticProfile.SLOT_MAX_MS, center.durationMs)
        assertEquals(HapticProfile.SLOT_MAX_AMPLITUDE, center.amplitude)
    }

    @Test
    fun vibrationGrowsWithTheGain() {
        val gains = BoardLayout.SLOT_GAINS.distinct().sorted().map { HapticProfile.slot(it, max) }
        for (i in 1 until gains.size) {
            assertTrue(gains[i].durationMs > gains[i - 1].durationMs)
            assertTrue(gains[i].amplitude > gains[i - 1].amplitude)
        }
    }

    @Test
    fun theWeakestSlotStillGivesAClearlyFeltShake() {
        val weakest = HapticProfile.slot(1, max)
        assertEquals(HapticProfile.SLOT_MIN_MS, weakest.durationMs)
        assertTrue(weakest.durationMs >= 50 && weakest.amplitude >= 150)
    }

    @Test
    fun amplitudesStayWithinAndroidLimits() {
        for (g in 1..1000) {
            val v = HapticProfile.slot(g, 1000)
            assertTrue(v.amplitude in 1..255 && v.durationMs > 0)
        }
    }

    @Test
    fun plotTicksAreShortAndSoft() {
        assertTrue(HapticProfile.PLOT.durationMs < HapticProfile.SLOT_MIN_MS)
        assertTrue(HapticProfile.PLOT.amplitude < HapticProfile.SLOT_MIN_AMPLITUDE)
    }
}

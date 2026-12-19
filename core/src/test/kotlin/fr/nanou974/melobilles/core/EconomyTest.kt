package fr.nanou974.melobilles.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EconomyTest {
    @Test
    fun theFirstBallCostsTheBasePrice() {
        assertEquals(EconomyConfig.BASE_PRICE, Economy.ballPrice(0))
    }

    @Test
    fun everyBallCostsAtLeastAsMuchAsThePreviousOne() {
        var previous = 0.0
        for (n in 0L..5000L) {
            val price = Economy.ballPrice(n)
            assertTrue(price >= previous, "le prix baisse à l'achat n°$n")
            previous = price
        }
        assertTrue(Economy.ballPrice(100) > Economy.ballPrice(0), "le prix doit réellement monter")
    }

    @Test
    fun slotGainsStartAtTheBoardGainsAndGrowWithTheLevel() {
        for (slot in 0 until BoardLayout.SLOT_COUNT) {
            assertEquals(BoardLayout.SLOT_GAINS[slot] * EconomyConfig.GAIN_UNIT, Economy.slotGain(slot, 1))
            assertTrue(Economy.slotGain(slot, 2) > Economy.slotGain(slot, 1))
        }
        // La case du centre rapporte toujours le plus, les bords le moins.
        for (level in 1..50) {
            val center = Economy.slotGain(BoardLayout.SLOT_COUNT / 2, level)
            assertTrue(center >= Economy.slotGain(0, level))
            assertTrue(center >= Economy.slotGain(1, level))
        }
    }

    @Test
    fun levelsAreConsistentWithTheXpThresholds() {
        assertEquals(1, Economy.levelFor(0.0))
        assertEquals(1, Economy.levelFor(EconomyConfig.FIRST_LEVEL_XP - 0.001))
        assertEquals(2, Economy.levelFor(EconomyConfig.FIRST_LEVEL_XP))
        for (level in 1..200) {
            val start = Economy.xpForLevel(level)
            assertEquals(level, Economy.levelFor(start), "seuil du niveau $level")
            if (level > 1) assertEquals(level - 1, Economy.levelFor(start - 1e-6 * (1 + start)))
        }
    }

    @Test
    fun levelProgressGoesFromZeroToOne() {
        assertEquals(0.0, Economy.levelProgress(0.0))
        val mid = (Economy.xpForLevel(3) + Economy.xpForLevel(4)) / 2
        assertEquals(0.5, Economy.levelProgress(mid), 1e-9)
        assertTrue(Economy.levelProgress(Economy.xpForLevel(5) - 1e-9) < 1.0)
    }

    @Test
    fun theFirstLevelComesAfterAboutSixtyBalls() {
        val ballsNeeded = EconomyConfig.FIRST_LEVEL_XP / Economy.TYPICAL_AVERAGE_GAIN_LEVEL_1
        assertTrue(ballsNeeded in 40.0..90.0, "premier niveau après $ballsNeeded billes")
    }

    /** Le rythme voulu : lent. À une bille toutes les 2 s, le niveau 5 demande environ 20 min, le niveau 20 des dizaines d'heures. */
    @Test
    fun progressionIsSlowAndKeepsSlowingDown() {
        fun ballsToReach(target: Int): Double {
            var balls = 0.0
            for (level in 1 until target) {
                val gain = Economy.TYPICAL_AVERAGE_GAIN_LEVEL_1 * Math.pow(EconomyConfig.GAIN_GROWTH, (level - 1).toDouble())
                balls += (Economy.xpForLevel(level + 1) - Economy.xpForLevel(level)) / gain
            }
            return balls
        }
        assertTrue(ballsToReach(6) in 300.0..1500.0, "niveau 6 : ${ballsToReach(6)} billes")
        assertTrue(ballsToReach(11) > 1200.0, "niveau 11 : ${ballsToReach(11)} billes")
        assertTrue(ballsToReach(21) > 8000.0, "niveau 21 : ${ballsToReach(21)} billes")
        var previous = 0.0
        for (level in 2..60) {
            val step = ballsToReach(level) - ballsToReach(level - 1)
            assertTrue(step >= previous, "chaque niveau demande au moins autant de billes que le précédent")
            previous = step
        }
    }

    /**
     * Garde-fou central de l'économie : à chaque niveau, une bille lâchée près du centre doit rapporter nettement plus
     * que son prix, sinon la progression finirait par s'arrêter. On suit le joueur qui enchaîne les billes.
     */
    @Test
    fun theAverageGainAlwaysBeatsThePriceAtEveryLevel() {
        val avgFactor = Economy.TYPICAL_AVERAGE_GAIN_LEVEL_1 / (BoardLayout.SLOT_GAINS.sum() / BoardLayout.SLOT_COUNT.toDouble())
        var xp = 0.0
        var purchases = 0L
        var worstRatio = Double.MAX_VALUE
        var lastLevel = 1
        while (lastLevel < 40) {
            val level = Economy.levelFor(xp)
            val gain = Economy.TYPICAL_AVERAGE_GAIN_LEVEL_1 * EconomyConfig.GAIN_GROWTH.let { Math.pow(it, (level - 1).toDouble()) }
            val ratio = gain / Economy.ballPrice(purchases)
            worstRatio = minOf(worstRatio, ratio)
            xp += gain
            purchases++
            lastLevel = level
            if (purchases > 5_000_000) break
        }
        assertTrue(lastLevel >= 40, "le niveau 40 doit être atteignable")
        assertTrue(worstRatio >= 1.2, "marge gain/prix trop faible : $worstRatio (facteur $avgFactor)")
    }
}

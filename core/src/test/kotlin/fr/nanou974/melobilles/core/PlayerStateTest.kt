package fr.nanou974.melobilles.core

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PlayerStateTest {
    @Test
    fun aNewPlayerStartsWithTheDocumentedBalanceAndStock() {
        val p = PlayerState()
        assertEquals(25.0, p.balance)
        assertEquals(0, p.stock)
        assertEquals(1, p.level)
        assertEquals(15.0, p.price)
    }

    @Test
    fun buyingDeductsThePriceAndAddsOneBall() {
        val p = PlayerState(Snapshot(balance = 30.0, stock = 0))
        assertTrue(p.buy())
        assertEquals(15.0, p.balance)
        assertEquals(1, p.stock)
        assertEquals(1, p.purchases)
        assertTrue(p.price >= 15.0)
    }

    @Test
    fun youCannotBuyWithoutEnoughBillets() {
        val p = PlayerState(Snapshot(balance = 2.0, stock = 0))
        assertFalse(p.buy())
        assertEquals(2.0, p.balance)
        assertEquals(0, p.stock)
    }

    @Test
    fun aBallCanOnlyBeUsedOnce() {
        val p = PlayerState(Snapshot(stock = 1))
        assertTrue(p.takeBall())
        assertFalse(p.takeBall())
        assertEquals(1, p.ballsDropped)
    }

    @Test
    fun landingPaysTheSlotGainAndGivesExperience() {
        val p = PlayerState(Snapshot(balance = 0.0))
        val landing = p.onBallLanded(3)
        assertEquals(40.0, landing.gain)
        assertEquals(40.0, p.balance)
        assertEquals(40.0, p.xp)
        assertEquals(1, p.landedInSlot(3).toInt())
        assertEquals(40.0, p.bestGain)
    }

    @Test
    fun reachingTheXpThresholdLevelsUpOnce() {
        val p = PlayerState(Snapshot(xp = EconomyConfig.FIRST_LEVEL_XP - 20.0))
        val landing = p.onBallLanded(3) // +40
        assertTrue(landing.leveledUp)
        assertEquals(2, landing.level)
        assertFalse(p.onBallLanded(0).leveledUp)
    }

    @Test
    fun rescueBallIsOfferedOnlyWhenTrulyStuck() {
        // Reste du stock, des billes en jeu, ou assez de Billets : pas de secours.
        assertFalse(PlayerState(Snapshot(balance = 0.0, stock = 1)).rescueIfStuck(0))
        assertFalse(PlayerState(Snapshot(balance = 0.0, stock = 0)).rescueIfStuck(2))
        assertFalse(PlayerState(Snapshot(balance = 50.0, stock = 0)).rescueIfStuck(0))
        // À sec : une bille est offerte.
        val stuck = PlayerState(Snapshot(balance = 1.0, stock = 0))
        assertTrue(stuck.rescueIfStuck(0))
        assertEquals(1, stuck.stock)
        assertEquals(1, stuck.rescues)
        assertEquals(0L, stuck.purchases, "une bille de secours n'est pas un achat")
        assertFalse(stuck.rescueIfStuck(0), "une seule bille de secours à la fois")
    }

    /** Un joueur qui lâche toutes ses billes puis rachète ce qu'il peut ne se retrouve jamais bloqué. */
    @Test
    fun aPlayerCanNeverGetStuck() {
        val random = Random(99)
        // Cases tirées comme une cloche autour du centre, avec une part de malchance aux bords.
        val weights = intArrayOf(3, 8, 22, 34, 22, 8, 3)
        fun randomSlot(): Int {
            var r = random.nextInt(weights.sum())
            for (i in weights.indices) { r -= weights[i]; if (r < 0) return i }
            return 3
        }
        repeat(20) { trial ->
            val p = PlayerState(Snapshot(balance = if (trial % 2 == 0) 0.0 else 7.0, stock = 0))
            var inPlay = 0
            repeat(5000) {
                p.rescueIfStuck(inPlay)
                if (p.takeBall()) inPlay++
                else if (!p.buy() && inPlay == 0) throw AssertionError("bloqué : solde ${p.balance}, prix ${p.price}")
                // Une bille arrive.
                if (inPlay > 0 && random.nextInt(2) == 0) { p.onBallLanded(randomSlot()); inPlay-- }
            }
            assertTrue(p.ballsLanded > 1000)
            assertTrue(p.level > 5, "la progression doit continuer : niveau ${p.level}")
        }
    }

    @Test
    fun snapshotRoundTripKeepsEverything() {
        val p = PlayerState()
        repeat(30) { p.onBallLanded(it % 7); p.buy() }
        p.takeBall()
        p.addPlayTime(123.5)
        val snap = p.snapshot()
        val again = PlayerState(snap).snapshot()
        assertEquals(snap, again)
        assertEquals(p.level, PlayerState(snap).level)
    }

    @Test
    fun saveCodecRoundTrips() {
        val p = PlayerState()
        repeat(200) { p.onBallLanded(it % 7); if (it % 3 == 0) p.buy() }
        p.addPlayTime(3600.25)
        val text = SaveCodec.encode(p.snapshot())
        assertEquals(p.snapshot(), SaveCodec.decode(text))
    }

    @Test
    fun saveCodecRejectsGarbageAndNeverGuesses() {
        assertNull(SaveCodec.decode(""))
        assertNull(SaveCodec.decode("n'importe quoi"))
        assertNull(SaveCodec.decode("melobilles-save\nversion=99\nbalance=5"))
        assertNull(SaveCodec.decode("melobilles-save\nversion=1\nbalance=-5"))
        assertNull(SaveCodec.decode("melobilles-save\nversion=1\nbalance=NaN"))
        assertNull(SaveCodec.decode("melobilles-save\nversion=1\nstock=abc"))
        assertNull(SaveCodec.decode("melobilles-save\nversion=1\nlandedPerSlot=1,2,3"))
        assertNotNull(SaveCodec.decode("melobilles-save\nversion=1"), "les valeurs absentes prennent leur valeur de départ")
    }

    @Test
    fun launchingDeductsThePriceOrRefuses() {
        val p = PlayerState(Snapshot(balance = 20.0, stock = 0))
        assertTrue(p.launch())
        assertEquals(5.0, p.balance)
        assertFalse(p.launch())
        assertEquals(5.0, p.balance)
        assertEquals(0, p.stock)
    }
}

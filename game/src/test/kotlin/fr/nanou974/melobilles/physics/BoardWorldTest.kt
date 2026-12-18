package fr.nanou974.melobilles.physics

import com.badlogic.gdx.physics.box2d.Box2D
import com.badlogic.gdx.utils.GdxNativesLoader
import fr.nanou974.melobilles.core.BoardLayout
import kotlin.random.Random
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BoardWorldTest {
    @BeforeTest
    fun loadNatives() {
        GdxNativesLoader.load()
        Box2D.init()
    }

    /**
     * Lâche [count] billes et simule jusqu'à ce qu'elles soient toutes tombées.
     * Les billes sont lâchées autour de [centerX], avec un écart aléatoire de ± [spread].
     */
    private fun simulate(
        count: Int,
        seed: Int,
        centerX: Float = BoardLayout.WIDTH / 2f,
        spread: Float = 1f,
        interval: Float = 0.3f,
    ): Pair<BoardWorld, IntArray> {
        val random = Random(seed)
        val board = BoardWorld(random)
        val perSlot = IntArray(BoardLayout.SLOT_COUNT)
        var simulated = 0f
        var nextDrop = 0f
        while ((board.dropped < count || board.balls.isNotEmpty()) && simulated < 900f) {
            if (board.dropped < count && simulated >= nextDrop) {
                board.drop(centerX + (random.nextFloat() - 0.5f) * 2f * spread)
                nextDrop += interval
            }
            board.update(BoardWorld.STEP)
            for (e in board.events) if (e is BoardEvent.SlotHit) perSlot[e.slot.index]++
            board.events.clear()
            simulated += BoardWorld.STEP
        }
        return board to perSlot
    }

    @Test
    fun everyBallEndsUpInASlot() {
        val (board, perSlot) = simulate(count = 300, seed = 42)
        assertEquals(300, board.dropped)
        assertEquals(0, board.removedIdle, "billes coincées en : ${board.idlePositions}")
        assertEquals(300, board.landed, "toutes les billes doivent atterrir dans une case")
        assertEquals(300, perSlot.sum())
        assertTrue(board.balls.isEmpty())
        board.dispose()
    }

    @Test
    fun ballsDroppedNearTheCenterGatherInTheMiddleSlots() {
        val (board, perSlot) = simulate(count = 400, seed = 7)
        val total = perSlot.sum().toFloat()
        val middleThree = perSlot[2] + perSlot[3] + perSlot[4]
        val edges = perSlot[0] + perSlot[BoardLayout.SLOT_COUNT - 1]
        assertTrue(middleThree / total > 0.6f, "les 3 cases du milieu doivent recevoir plus de 60 % des billes : ${perSlot.toList()}")
        assertTrue(edges / total < 0.15f, "les 2 cases des bords doivent recevoir moins de 15 % des billes : ${perSlot.toList()}")
        assertTrue(perSlot[3] > perSlot[0] * 2, "la case du centre doit être bien plus atteinte qu'un bord : ${perSlot.toList()}")
        board.dispose()
    }

    @Test
    fun averageGainOfACenterDropBeatsTheStartingPrice() {
        val (board, perSlot) = simulate(count = 400, seed = 9)
        val average = BoardLayout.SLOT_GAINS.indices.sumOf { perSlot[it] * BoardLayout.SLOT_GAINS[it] } / perSlot.sum().toFloat()
        // Prix de départ d'une bille blanche : 3 Billets. Le gain moyen doit rester nettement au-dessus.
        assertTrue(average > 3.5f, "gain moyen trop faible : $average (répartition ${perSlot.toList()})")
        board.dispose()
    }

    @Test
    fun aBallTakesAPleasantTimeToFall() {
        val board = BoardWorld(Random(4))
        board.drop(BoardLayout.WIDTH / 2f)
        var t = 0f
        while (board.balls.isNotEmpty() && t < 60f) {
            board.update(BoardWorld.STEP)
            board.events.clear()
            t += BoardWorld.STEP
        }
        assertTrue(t in 2f..9f, "durée de chute : $t s (visé : entre 2 et 9 s, lent mais pas ennuyeux)")
        board.dispose()
    }

    @Test
    fun whereYouDropMattersButEveryDropEndsInASlot() {
        val (left, perSlotLeft) = simulate(count = 100, seed = 11, centerX = 1f, spread = 0.4f)
        val (right, perSlotRight) = simulate(count = 100, seed = 12, centerX = 8f, spread = 0.4f)
        assertEquals(0, left.removedIdle, "billes coincées à gauche : ${left.idlePositions}")
        assertEquals(0, right.removedIdle, "billes coincées à droite : ${right.idlePositions}")
        assertTrue(perSlotLeft.take(3).sum() > 80, "lâcher à gauche : ${perSlotLeft.toList()}")
        assertTrue(perSlotRight.takeLast(3).sum() > 80, "lâcher à droite : ${perSlotRight.toList()}")
        left.dispose()
        right.dispose()
    }

    @Test
    fun ballsDroppedAtTheVeryEdgesDoNotGetStuck() {
        for (x in listOf(0f, 0.3f, BoardLayout.WIDTH - 0.3f, BoardLayout.WIDTH)) {
            val (board, _) = simulate(count = 60, seed = 21, centerX = x, spread = 0.15f)
            assertEquals(0, board.removedIdle, "billes coincées pour un lâcher en x = $x : ${board.idlePositions}")
            assertEquals(60, board.landed)
            board.dispose()
        }
    }

    @Test
    fun pegsBumpAndSlotsShakeOnContact() {
        val board = BoardWorld(Random(1))
        board.drop(BoardLayout.WIDTH / 2f)
        var plotHits = 0
        var slotHits = 0
        var simulated = 0f
        while (board.balls.isNotEmpty() && simulated < 60f) {
            board.update(BoardWorld.STEP)
            for (e in board.events) {
                when (e) {
                    is BoardEvent.PlotHit -> { plotHits++; assertTrue(e.peg.bump > 0.8f); assertTrue(e.speed > 0f) }
                    is BoardEvent.SlotHit -> { slotHits++; assertTrue(e.slot.shake > 0.9f) }
                }
            }
            board.events.clear()
            simulated += BoardWorld.STEP
        }
        assertTrue(plotHits >= 3, "la bille doit toucher plusieurs plots, elle en a touché $plotHits")
        assertEquals(1, slotHits)
        board.dispose()
    }

    @Test
    fun anIdleBallDisappearsAfterTenSecondsAndOnlyThen() {
        val board = BoardWorld(Random(3))
        // Une bille lâchée à l'écart des plots tombe jusqu'au fond ; on en pose une autre en équilibre : voir ci-dessous.
        board.drop(BoardLayout.WIDTH / 2f)
        val ball = board.balls.first()
        // On la « gèle » : vitesse nulle et gravité annulée pour reproduire une bille parfaitement immobile.
        ball.body.gravityScale = 0f
        ball.body.setLinearVelocity(0f, 0f)
        var simulated = 0f
        while (simulated < 9.5f) {
            board.update(BoardWorld.STEP)
            simulated += BoardWorld.STEP
        }
        assertEquals(1, board.balls.size, "elle ne doit pas disparaître avant 10 s")
        while (simulated < 10.5f) {
            board.update(BoardWorld.STEP)
            simulated += BoardWorld.STEP
        }
        assertTrue(board.balls.isEmpty(), "elle doit disparaître après 10 s d'immobilité")
        assertEquals(1, board.removedIdle)
        board.dispose()
    }

    @Test
    fun aBallHitByAnotherOneKeepsItsLife() {
        val board = BoardWorld(Random(5))
        // Zone libre entre les plots et les cases : y = 2,8.
        board.drop(2f)
        val resting = board.balls.first()
        resting.body.setTransform(2f, 2.8f, 0f)
        resting.body.gravityScale = 0f
        resting.body.setLinearVelocity(0f, 0f)
        var simulated = 0f
        while (simulated < 8f) {
            board.update(BoardWorld.STEP)
            simulated += BoardWorld.STEP
        }
        assertTrue(resting.idleTime > 7f, "elle doit être immobile depuis plus de 7 s : ${resting.idleTime}")

        // Une seconde bille la percute de côté (sans gravité, pour ne pas l'envoyer dans une case).
        board.drop(2f)
        val hitter = board.balls.last()
        hitter.body.setTransform(2.9f, 2.8f, 0f)
        hitter.body.gravityScale = 0f
        hitter.body.setLinearVelocity(-4f, 0f)
        while (simulated < 8.5f) {
            board.update(BoardWorld.STEP)
            simulated += BoardWorld.STEP
        }
        assertTrue(resting.idleTime < 1f, "le choc doit remettre le compteur à zéro : ${resting.idleTime}")

        // Sans le choc, elle aurait disparu à 10 s : elle est toujours là à 12 s, ou alors elle a bougé en continu.
        while (simulated < 12f) {
            board.update(BoardWorld.STEP)
            simulated += BoardWorld.STEP
        }
        assertTrue(board.balls.contains(resting), "elle ne doit pas avoir disparu")
        board.dispose()
    }
}

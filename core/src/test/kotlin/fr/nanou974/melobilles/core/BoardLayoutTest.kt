package fr.nanou974.melobilles.core

import kotlin.math.hypot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BoardLayoutTest {
    @Test
    fun pegsAlternateFullAndShiftedRows() {
        val pegs = BoardLayout.pegs()
        val fullRows = (BoardLayout.PEG_ROWS + 1) / 2
        val shiftedRows = BoardLayout.PEG_ROWS / 2
        assertEquals(
            fullRows * BoardLayout.PEGS_PER_FULL_ROW + shiftedRows * (BoardLayout.PEGS_PER_FULL_ROW - 1),
            pegs.size,
        )
    }

    @Test
    fun theGridIsSymmetricLeftToRight() {
        val pegs = BoardLayout.pegs()
        for (p in pegs) {
            assertTrue(
                pegs.any { kotlin.math.abs(it.x - (BoardLayout.WIDTH - p.x)) < 1e-3f && kotlin.math.abs(it.y - p.y) < 1e-3f },
                "pas de plot symétrique pour $p",
            )
        }
    }

    @Test
    fun pegsStayInsideTheWalls() {
        for (p in BoardLayout.pegs()) {
            assertTrue(p.x - BoardLayout.PEG_RADIUS > 0f, "plot trop à gauche : $p")
            assertTrue(p.x + BoardLayout.PEG_RADIUS < BoardLayout.WIDTH, "plot trop à droite : $p")
            assertTrue(p.y < BoardLayout.DROP_Y - BoardLayout.BALL_RADIUS * 2)
        }
    }

    @Test
    fun aBallCanFallBetweenTheEdgePegsAndTheWalls() {
        // Sinon la bille se coince entre la paroi et le plot, ou tient en équilibre sur lui.
        val needed = 2 * BoardLayout.BALL_RADIUS + 0.08f
        for (p in BoardLayout.pegs()) {
            assertTrue(p.x - BoardLayout.PEG_RADIUS >= needed, "passage trop étroit à gauche de $p")
            assertTrue(BoardLayout.WIDTH - p.x - BoardLayout.PEG_RADIUS >= needed, "passage trop étroit à droite de $p")
        }
    }

    @Test
    fun aBallCanAlwaysPassBetweenTwoPegs() {
        val pegs = BoardLayout.pegs()
        val needed = 2 * BoardLayout.BALL_RADIUS + 2 * BoardLayout.PEG_RADIUS + 0.1f
        for (i in pegs.indices) for (j in i + 1 until pegs.size) {
            val d = hypot(pegs[i].x - pegs[j].x, pegs[i].y - pegs[j].y)
            assertTrue(d >= needed, "plots trop proches : ${pegs[i]} et ${pegs[j]} (distance $d)")
        }
    }

    @Test
    fun slotGainsArePeakedAtTheCenterAndSymmetric() {
        val gains = BoardLayout.SLOT_GAINS
        assertEquals(BoardLayout.SLOT_COUNT, gains.size)
        assertEquals(gains.max(), gains[BoardLayout.SLOT_COUNT / 2])
        for (i in gains.indices) assertEquals(gains[i], gains[gains.size - 1 - i])
    }

    @Test
    fun slotIndexMatchesSlotCenters() {
        for (i in 0 until BoardLayout.SLOT_COUNT) {
            assertEquals(i, BoardLayout.slotIndexAt(BoardLayout.slotCenterX(i)))
        }
        assertEquals(0, BoardLayout.slotIndexAt(-5f))
        assertEquals(BoardLayout.SLOT_COUNT - 1, BoardLayout.slotIndexAt(50f))
    }

    @Test
    fun dropPositionIsClampedInsideTheBoard() {
        assertTrue(BoardLayout.clampDropX(-3f) > BoardLayout.BALL_RADIUS)
        assertTrue(BoardLayout.clampDropX(99f) < BoardLayout.WIDTH - BoardLayout.BALL_RADIUS)
        assertEquals(4.5f, BoardLayout.clampDropX(4.5f))
    }
}

package fr.nanou974.melobilles

import com.badlogic.gdx.physics.box2d.Box2D
import com.badlogic.gdx.utils.GdxNativesLoader
import fr.nanou974.melobilles.core.BoardLayout
import fr.nanou974.melobilles.core.PlayerState
import fr.nanou974.melobilles.core.SaveCodec
import fr.nanou974.melobilles.physics.BoardWorld
import kotlin.random.Random
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GameSessionTest {
    @BeforeTest
    fun loadNatives() {
        GdxNativesLoader.load()
        Box2D.init()
    }

    /** Un joueur automate : lâche au centre dès qu'il peut, achète quand le stock est vide. */
    private fun play(minutes: Int, seed: Int): GameSession {
        val random = Random(seed)
        val session = GameSession(BoardWorld(random))
        val dt = BoardWorld.STEP
        var t = 0f
        var stuckFor = 0f
        while (t < minutes * 60f) {
            val p = session.player
            session.tryDrop(BoardLayout.WIDTH / 2f + (random.nextFloat() - 0.5f) * 2f)
            session.update(dt)
            session.board.events.clear()
            session.events.clear()
            val idle = p.stock == 0 && session.board.balls.isEmpty() && !p.canBuy
            stuckFor = if (idle) stuckFor + dt else 0f
            assertTrue(stuckFor < 0.1f, "joueur bloqué à ${t}s")
            t += dt
        }
        return session
    }

    @Test
    fun aPlayerNeverGetsStuckAndKeepsProgressing() {
        val s = play(minutes = 4, seed = 1)
        assertTrue(s.player.level >= 2, "niveau atteint : ${s.player.level}")
        assertTrue(s.player.ballsLanded > 50)
    }

    @Test
    fun theSaveSurvivesARoundTrip() {
        val s = play(minutes = 1, seed = 2)
        val snap = s.snapshot()
        val again = SaveCodec.decode(SaveCodec.encode(snap))!!
        assertEquals(snap, again)
        assertEquals(snap, PlayerState(again).snapshot())
    }

    @Test
    fun freeBallsEarnNothing() {
        val session = GameSession(BoardWorld(Random(3)))
        session.dropFree(BoardLayout.WIDTH / 2f)
        repeat(60 * 20) { session.update(BoardWorld.STEP); session.board.events.clear() }
        assertEquals(0L, session.player.ballsLanded)
        assertEquals(0, session.player.stock)
        assertEquals(25.0, session.player.balance)
    }

    @Test
    fun eachDropDeductsThePriceWithoutDelay() {
        val session = GameSession(BoardWorld(Random(4)))
        assertEquals(DropResult.OK, session.tryDrop(4f))
        assertEquals(10.0, session.player.balance)
        assertEquals(DropResult.NO_FUNDS, session.tryDrop(4f))
        assertEquals(10.0, session.player.balance)
    }
}

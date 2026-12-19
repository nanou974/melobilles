package fr.nanou974.melobilles.physics

import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.physics.box2d.Body
import com.badlogic.gdx.physics.box2d.BodyDef
import com.badlogic.gdx.physics.box2d.CircleShape
import com.badlogic.gdx.physics.box2d.Contact
import com.badlogic.gdx.physics.box2d.ContactImpulse
import com.badlogic.gdx.physics.box2d.ContactListener
import com.badlogic.gdx.physics.box2d.Fixture
import com.badlogic.gdx.physics.box2d.FixtureDef
import com.badlogic.gdx.physics.box2d.Manifold
import com.badlogic.gdx.physics.box2d.PolygonShape
import com.badlogic.gdx.physics.box2d.World
import fr.nanou974.melobilles.core.BoardLayout
import fr.nanou974.melobilles.core.Point
import fr.nanou974.melobilles.core.PentatonicScale
import kotlin.math.min
import kotlin.random.Random

/** Une bille en jeu. */
class Ball(val body: Body, val paying: Boolean = true) {
    /** Temps passé (en secondes) sans bouger ni être touchée. */
    var idleTime = 0f
    var removed = false
}

/** Un plot fixe. [bump] va de 1 (vient d'être touché) à 0 (au repos), pour l'animation. */
class Peg(val x: Float, val y: Float, val degree: Int) {
    var bump = 0f
}

/** Une case du bas. [shake] va de 1 (vient de recevoir une bille) à 0, pour la vibration visuelle. */
class Slot(val index: Int, val gain: Int) {
    var shake = 0f
}

/** Ce qui s'est passé pendant la simulation, à jouer en son, vibration ou animation. */
sealed interface BoardEvent {
    data class PlotHit(val peg: Peg, val speed: Float) : BoardEvent
    data class SlotHit(val slot: Slot, val paying: Boolean = true) : BoardEvent
}

/** Réglages de la physique : c'est ici que se joue le « toucher » du jeu. */
data class BoardTuning(
    val gravity: Float = 24f,
    val ballRestitution: Float = 0.4f,
    val pegRestitution: Float = 0.9f,
    val ballFriction: Float = 0.2f,
    /** Air « épais » : la vitesse latérale s'éteint à chaque rangée, d'où une chute lente et apaisante. */
    val linearDamping: Float = 4f,
    val angularDamping: Float = 0f,
    val pegFriction: Float = 0.1f,
)

/**
 * Le tableau physique : parois, plots, cases et billes.
 * Aucune dépendance au rendu ni au son : il peut être simulé sans écran (voir les tests).
 */
class BoardWorld(
    private val random: Random = Random.Default,
    private val tuning: BoardTuning = BoardTuning(),
    private val pegPoints: List<Point> = BoardLayout.pegs(),
) {
    val world = World(Vector2(0f, -tuning.gravity), true)
    val balls = ArrayList<Ball>()
    val pegs: List<Peg>
    val slots: List<Slot>

    /** Événements à consommer après chaque [update] (puis à vider par l'appelant). */
    val events = ArrayList<BoardEvent>()

    var dropped = 0
        private set
    var landed = 0
        private set
    var removedIdle = 0
        private set

    /** Positions où des billes ont été retirées pour immobilité (diagnostic et tests). */
    val idlePositions = ArrayList<Vector2>()

    private val toRemove = ArrayList<Ball>()
    private var accumulator = 0f

    init {
        buildWalls()
        pegs = buildPegs()
        slots = buildSlots()
        world.setContactListener(Listener())
    }

    /** Lâche une bille à la position [x] (en haut du tableau). */
    fun drop(x: Float, paying: Boolean = true) {
        val def = BodyDef().apply {
            type = BodyDef.BodyType.DynamicBody
            // Léger décalage aléatoire : évite qu'une bille reste en équilibre sur un plot, et casse la régularité de la grille.
            position.set(BoardLayout.clampDropX(x) + (random.nextFloat() - 0.5f) * 0.1f, BoardLayout.DROP_Y)
        }
        val body = world.createBody(def)
        body.linearDamping = tuning.linearDamping
        body.angularDamping = tuning.angularDamping
        val shape = CircleShape().apply { radius = BoardLayout.BALL_RADIUS }
        body.createFixture(
            FixtureDef().apply {
                this.shape = shape
                density = 1f
                friction = tuning.ballFriction
                restitution = tuning.ballRestitution
            },
        )
        shape.dispose()
        val ball = Ball(body, paying)
        body.userData = ball
        balls += ball
        dropped++
    }

    /** Avance la simulation de [dt] secondes (pas fixe de 1/60 s en interne). */
    fun update(dt: Float) {
        accumulator += min(dt, MAX_FRAME_TIME)
        var steps = 0
        while (accumulator >= STEP && steps < MAX_STEPS_PER_FRAME) {
            step()
            accumulator -= STEP
            steps++
        }
        if (steps == MAX_STEPS_PER_FRAME) accumulator = 0f

        val decay = min(dt, MAX_FRAME_TIME)
        for (peg in pegs) peg.bump = (peg.bump - decay * BUMP_DECAY).coerceAtLeast(0f)
        for (slot in slots) slot.shake = (slot.shake - decay * SHAKE_DECAY).coerceAtLeast(0f)
    }

    fun dispose() {
        world.dispose()
    }

    private fun step() {
        world.step(STEP, VELOCITY_ITERATIONS, POSITION_ITERATIONS)

        for (ball in balls) {
            if (ball.removed) continue
            if (ball.body.linearVelocity.len2() < IDLE_SPEED * IDLE_SPEED) {
                ball.idleTime += STEP
                if (ball.idleTime >= IDLE_LIMIT) {
                    ball.removed = true
                    toRemove += ball
                    removedIdle++
                    idlePositions += Vector2(ball.body.position)
                }
            } else {
                ball.idleTime = 0f
            }
        }

        if (toRemove.isNotEmpty()) {
            for (ball in toRemove) world.destroyBody(ball.body)
            balls.removeAll(toRemove.toSet())
            toRemove.clear()
        }
    }

    private fun buildWalls() {
        val body = world.createBody(BodyDef())
        val wallHalfWidth = 0.25f
        val wallHalfHeight = (BoardLayout.HEIGHT + 2f) / 2f
        box(body, -wallHalfWidth, wallHalfHeight - 1f, wallHalfWidth, wallHalfHeight)
        box(body, BoardLayout.WIDTH + wallHalfWidth, wallHalfHeight - 1f, wallHalfWidth, wallHalfHeight)
        box(body, BoardLayout.WIDTH / 2f, -0.25f, BoardLayout.WIDTH, 0.25f)
    }

    private fun buildPegs(): List<Peg> {
        val body = world.createBody(BodyDef())
        return pegPoints.map { point ->
            val peg = Peg(point.x, point.y, PentatonicScale.plotDegree(point.x))
            val shape = CircleShape().apply {
                radius = BoardLayout.PEG_RADIUS
                position = Vector2(point.x, point.y)
            }
            val fixture = body.createFixture(
                FixtureDef().apply {
                    this.shape = shape
                    friction = tuning.pegFriction
                    restitution = tuning.pegRestitution
                },
            )
            fixture.userData = peg
            shape.dispose()
            peg
        }
    }

    private fun buildSlots(): List<Slot> {
        val body = world.createBody(BodyDef())
        // Cloisons entre les cases, avec un petit bouchon rond en haut pour qu'aucune bille n'y reste en équilibre.
        for (i in 1 until BoardLayout.SLOT_COUNT) {
            val x = i * BoardLayout.SLOT_WIDTH
            box(body, x, BoardLayout.SLOT_WALL_HEIGHT / 2f, 0.04f, BoardLayout.SLOT_WALL_HEIGHT / 2f)
            val cap = CircleShape().apply {
                radius = 0.06f
                position = Vector2(x, BoardLayout.SLOT_WALL_HEIGHT)
            }
            body.createFixture(FixtureDef().apply { shape = cap; restitution = 0.3f })
            cap.dispose()
        }
        // Un capteur par case : il détecte l'arrivée d'une bille sans la bloquer.
        return List(BoardLayout.SLOT_COUNT) { i ->
            val slot = Slot(i, BoardLayout.SLOT_GAINS[i])
            val shape = PolygonShape().apply {
                setAsBox(BoardLayout.SLOT_WIDTH / 2f - 0.06f, 0.3f, Vector2(BoardLayout.slotCenterX(i), 0.55f), 0f)
            }
            val fixture = body.createFixture(FixtureDef().apply { this.shape = shape; isSensor = true })
            fixture.userData = slot
            shape.dispose()
            slot
        }
    }

    private fun box(body: Body, cx: Float, cy: Float, halfWidth: Float, halfHeight: Float) {
        val shape = PolygonShape().apply { setAsBox(halfWidth, halfHeight, Vector2(cx, cy), 0f) }
        body.createFixture(FixtureDef().apply { this.shape = shape; friction = 0.1f; restitution = 0.3f })
        shape.dispose()
    }

    private inner class Listener : ContactListener {
        override fun beginContact(contact: Contact) {
            handle(contact.fixtureA, contact.fixtureB)
            handle(contact.fixtureB, contact.fixtureA)
        }

        private fun handle(self: Fixture, other: Fixture) {
            val ball = self.body.userData as? Ball ?: return
            when (val target = other.userData) {
                is Peg -> {
                    ball.idleTime = 0f
                    target.bump = 1f
                    events += BoardEvent.PlotHit(target, ball.body.linearVelocity.len())
                }
                is Slot -> if (!ball.removed) {
                    ball.removed = true
                    toRemove += ball
                    landed++
                    target.shake = 1f
                    events += BoardEvent.SlotHit(target, ball.paying)
                }
                else -> (other.body.userData as? Ball)?.let { ball.idleTime = 0f; it.idleTime = 0f }
            }
        }

        override fun endContact(contact: Contact) = Unit
        override fun preSolve(contact: Contact, oldManifold: Manifold) = Unit
        override fun postSolve(contact: Contact, impulse: ContactImpulse) = Unit
    }

    companion object {
        const val STEP = 1f / 60f
        const val MAX_FRAME_TIME = 0.1f
        const val MAX_STEPS_PER_FRAME = 5
        const val VELOCITY_ITERATIONS = 6
        const val POSITION_ITERATIONS = 2

        /** Une bille est « immobile » en dessous de cette vitesse (unités par seconde). */
        const val IDLE_SPEED = 0.05f

        /** Une bille immobile et non touchée disparaît après ce délai (cahier des charges : 10 s). */
        const val IDLE_LIMIT = 10f

        private const val BUMP_DECAY = 6f
        private const val SHAKE_DECAY = 3f
    }
}

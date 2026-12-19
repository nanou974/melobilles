package fr.nanou974.melobilles

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Matrix4
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.viewport.ExtendViewport
import fr.nanou974.melobilles.audio.NoteBank
import fr.nanou974.melobilles.core.BoardLayout
import fr.nanou974.melobilles.core.HapticProfile
import fr.nanou974.melobilles.core.PentatonicScale
import fr.nanou974.melobilles.physics.BoardEvent
import fr.nanou974.melobilles.physics.BoardWorld
import fr.nanou974.melobilles.platform.Haptics
import fr.nanou974.melobilles.platform.NoHaptics
import kotlin.random.Random

/**
 * Prototype de l'étape 1 : tableau, plots, 7 cases, lâcher de billes au doigt, notes et vibrations.
 *
 * Commandes :
 * - toucher l'écran (un doigt) : lâche une bille à la position du doigt, au plus une toutes les 0,5 s ;
 * - toucher avec un second doigt (ou touche S sur ordinateur) : rafale de 40 billes, pour le test de charge ;
 * - [demo] : lâche des billes automatiquement, pour les captures d'écran et les mesures.
 */
class MeloBillesGame(
    private val haptics: Haptics = NoHaptics,
    private val demo: Boolean = false,
) : ApplicationAdapter() {
    private val viewport = ExtendViewport(BoardLayout.WIDTH, BoardLayout.HEIGHT)
    private val hudMatrix = Matrix4()
    private val layout = GlyphLayout()
    private val random = Random.Default

    private lateinit var shapes: ShapeRenderer
    private lateinit var batch: SpriteBatch
    private lateinit var worldFont: BitmapFont
    private lateinit var hudFont: BitmapFont
    private lateinit var board: BoardWorld
    private lateinit var notes: NoteBank

    private var clock = 0f
    private var lastDrop = -10f
    private var lastPlotTick = -10f

    /** Instant jusqu'auquel une secousse de case est en cours : on ne la coupe pas avec des tics de plot. */
    private var slotRumbleUntil = -10f
    private var slotRumbleAmplitude = 0
    private var autoDropTimer = 0f
    private var plotHitsLastSecond = 0
    private var plotHitsCounter = 0
    private var plotRateTimer = 0f

    override fun create() {
        shapes = ShapeRenderer()
        batch = SpriteBatch()
        worldFont = newFont().apply { data.setScale(WORLD_FONT_SCALE) }
        hudFont = newFont().apply { data.setScale(hudScale()) }
        board = BoardWorld()
        notes = NoteBank()

        Gdx.input.inputProcessor = object : InputAdapter() {
            override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                if (pointer == 0) {
                    val world = viewport.unproject(Vector2(screenX.toFloat(), screenY.toFloat()))
                    tryDrop(world.x)
                } else {
                    burst()
                }
                return true
            }

            override fun keyDown(keycode: Int): Boolean {
                if (keycode == Input.Keys.S) burst()
                return true
            }
        }
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, false)
        viewport.camera.position.set(BoardLayout.WIDTH / 2f, BoardLayout.HEIGHT / 2f, 0f)
        viewport.camera.update()
        hudMatrix.setToOrtho2D(0f, 0f, width.toFloat(), height.toFloat())
    }

    override fun render() {
        val delta = Gdx.graphics.deltaTime
        clock += delta
        notes.beginFrame(delta)

        if (demo) {
            autoDropTimer += delta
            if (autoDropTimer >= 0.12f) {
                autoDropTimer = 0f
                board.drop(random.nextFloat() * BoardLayout.WIDTH)
            }
        }

        board.update(delta)
        consumeEvents()
        updateRates(delta)
        draw()
    }

    private fun tryDrop(x: Float) {
        if (clock - lastDrop < DROP_DELAY) return
        lastDrop = clock
        board.drop(x)
    }

    private fun burst() {
        repeat(BURST_SIZE) { board.drop(random.nextFloat() * BoardLayout.WIDTH) }
    }

    private fun consumeEvents() {
        for (event in board.events) {
            when (event) {
                is BoardEvent.PlotHit -> {
                    plotHitsCounter++
                    val volume = (event.speed / 14f).coerceIn(0.15f, 1f)
                    notes.playPlot(event.peg.degree, volume, panFor(event.peg.x))
                    if (clock >= slotRumbleUntil && clock - lastPlotTick >= HapticProfile.PLOT_MIN_INTERVAL) {
                        lastPlotTick = clock
                        haptics.vibrate(HapticProfile.PLOT.durationMs, HapticProfile.PLOT.amplitude)
                    }
                }
                is BoardEvent.SlotHit -> {
                    val slot = event.slot
                    val degree = PentatonicScale.slotDegree(slot.gain)
                    notes.playSlot(degree, SLOT_VOLUME, panFor(BoardLayout.slotCenterX(slot.index)))
                    val rumble = HapticProfile.slot(slot.gain, BoardLayout.SLOT_GAINS.max())
                    // Une secousse plus faible ne remplace pas une secousse plus forte encore en cours.
                    if (clock >= slotRumbleUntil || rumble.amplitude >= slotRumbleAmplitude) {
                        slotRumbleUntil = clock + rumble.durationMs / 1000f
                        slotRumbleAmplitude = rumble.amplitude
                        haptics.vibrate(rumble.durationMs, rumble.amplitude)
                    }
                }
            }
        }
        board.events.clear()
    }

    private fun panFor(x: Float): Float = ((x / BoardLayout.WIDTH) - 0.5f) * 0.8f

    private fun updateRates(delta: Float) {
        plotRateTimer += delta
        if (plotRateTimer >= 1f) {
            plotHitsLastSecond = plotHitsCounter
            plotHitsCounter = 0
            plotRateTimer = 0f
        }
    }

    // ───────────────────────────── Rendu ─────────────────────────────

    private fun draw() {
        Gdx.gl.glClearColor(BACKGROUND.r, BACKGROUND.g, BACKGROUND.b, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        viewport.camera.update()
        shapes.projectionMatrix = viewport.camera.combined
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        drawBoardPanel()
        drawSlots()
        drawPegs()
        drawBalls()
        shapes.end()

        batch.projectionMatrix = viewport.camera.combined
        batch.begin()
        drawSlotLabels()
        batch.end()

        batch.projectionMatrix = hudMatrix
        batch.begin()
        drawHud()
        batch.end()
    }

    private fun drawBoardPanel() {
        shapes.color = PANEL
        shapes.rect(0f, 0f, BoardLayout.WIDTH, BoardLayout.HEIGHT)
        shapes.color = WALL
        shapes.rect(-0.08f, 0f, 0.08f, BoardLayout.HEIGHT)
        shapes.rect(BoardLayout.WIDTH, 0f, 0.08f, BoardLayout.HEIGHT)
    }

    private fun drawSlots() {
        val maxGain = BoardLayout.SLOT_GAINS.max().toFloat()
        for (slot in board.slots) {
            val left = slot.index * BoardLayout.SLOT_WIDTH
            val t = slot.gain / maxGain
            val wobble = kotlin.math.sin(clock * 70f) * 0.07f * slot.shake
            shapes.color = SLOT_LOW.cpy().lerp(SLOT_HIGH, t).lerp(Color.WHITE, 0.45f * slot.shake)
            shapes.rect(left + 0.07f, 0f + wobble, BoardLayout.SLOT_WIDTH - 0.14f, 0.7f)
        }
        shapes.color = DIVIDER
        for (i in 1 until BoardLayout.SLOT_COUNT) {
            shapes.rect(i * BoardLayout.SLOT_WIDTH - 0.04f, 0f, 0.08f, BoardLayout.SLOT_WALL_HEIGHT)
            shapes.circle(i * BoardLayout.SLOT_WIDTH, BoardLayout.SLOT_WALL_HEIGHT, 0.06f, 12)
        }
    }

    private fun drawPegs() {
        for (peg in board.pegs) {
            // Le plot grossit puis reprend sa taille.
            val grow = 1f + 0.7f * peg.bump
            shapes.color = PEG.cpy().lerp(Color.WHITE, 0.5f * peg.bump)
            shapes.circle(peg.x, peg.y, BoardLayout.PEG_RADIUS * grow, 20)
        }
    }

    private fun drawBalls() {
        shapes.color = Color.WHITE
        for (ball in board.balls) {
            val p = ball.body.position
            shapes.circle(p.x, p.y, BoardLayout.BALL_RADIUS, 24)
        }
    }

    private fun drawSlotLabels() {
        worldFont.color = LABEL
        for (slot in board.slots) {
            layout.setText(worldFont, slot.gain.toString())
            worldFont.draw(
                batch,
                layout,
                BoardLayout.slotCenterX(slot.index) - layout.width / 2f,
                0.35f + layout.height / 2f,
            )
        }
    }

    private fun drawHud() {
        val margin = 12f * hudScale()
        val top = Gdx.graphics.height - margin
        hudFont.color = HUD
        hudFont.draw(
            batch,
            "FPS ${Gdx.graphics.framesPerSecond} · billes ${board.balls.size} · lâchées ${board.dropped} · " +
                "arrivées ${board.landed} · notes/s $plotHitsLastSecond",
            margin,
            top,
        )
        hudFont.draw(batch, "Touchez pour lâcher une bille · 2e doigt : rafale de test", margin, top - hudFont.lineHeight * 1.3f)
    }

    private fun hudScale(): Float = Gdx.graphics.density.coerceAtLeast(1f)

    private fun newFont(): BitmapFont {
        val font = BitmapFont()
        font.setUseIntegerPositions(false)
        font.region.texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        return font
    }

    override fun dispose() {
        notes.dispose()
        board.dispose()
        shapes.dispose()
        batch.dispose()
        worldFont.dispose()
        hudFont.dispose()
    }

    private companion object {
        /** Délai minimum entre deux lâchers au doigt (cahier des charges : une demi-seconde). */
        const val DROP_DELAY = 0.5f
        const val BURST_SIZE = 40

        /** Le texte par défaut fait 15 pixels ; en unités du monde (tableau de 9 × 16) il faut le réduire. */
        const val WORLD_FONT_SCALE = 0.022f

        /** Volume des cloches des cases (adouci après les premiers essais). */
        const val SLOT_VOLUME = 0.7f

        val BACKGROUND: Color = Color.valueOf("141b30")
        val PANEL: Color = Color.valueOf("1c2541")
        val WALL: Color = Color.valueOf("2f3d6b")
        val PEG: Color = Color.valueOf("8da2d8")
        val DIVIDER: Color = Color.valueOf("3b4a80")
        val SLOT_LOW: Color = Color.valueOf("33437a")
        val SLOT_HIGH: Color = Color.valueOf("ffd98a")
        val LABEL: Color = Color.valueOf("0f1630")
        val HUD: Color = Color(1f, 1f, 1f, 0.75f)
    }
}

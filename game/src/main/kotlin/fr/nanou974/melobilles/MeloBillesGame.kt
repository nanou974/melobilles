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
import com.badlogic.gdx.utils.viewport.FitViewport
import fr.nanou974.melobilles.audio.NoteBank
import fr.nanou974.melobilles.core.BoardLayout
import fr.nanou974.melobilles.core.CompactNumber
import fr.nanou974.melobilles.core.Economy
import fr.nanou974.melobilles.core.PlayerState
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
    private val viewport = FitViewport(BoardLayout.WIDTH, BoardLayout.HEIGHT)
    private val hudMatrix = Matrix4()
    private val layout = GlyphLayout()
    private val random = Random.Default

    private lateinit var shapes: ShapeRenderer
    private lateinit var batch: SpriteBatch
    private lateinit var worldFont: BitmapFont
    private lateinit var hudFont: BitmapFont
    private lateinit var board: BoardWorld
    private lateinit var notes: NoteBank
    private lateinit var session: GameSession
    private lateinit var store: SaveStore
    private val save = !demo

    private class Toast(val text: String, val until: Float, val color: Color)
    private val toasts = ArrayList<Toast>()
    private val pendingNotes = ArrayList<Pair<Float, Int>>()
    private var shownBalance = 0.0
    private var autoSaveTimer = 0f
    private var buyHeldSince = -1f
    private var lastRepeatBuy = 0f
    private var hintUntil = -10f
    private var topBarPx = 0f
    private var bottomBarPx = 0f
    private var buyButton = com.badlogic.gdx.math.Rectangle()

    private var clock = 0f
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
        store = SaveStore()
        val loaded = if (save) store.load() else null
        session = GameSession(board, if (loaded != null) PlayerState(loaded) else PlayerState())
        shownBalance = session.player.balance

        Gdx.input.inputProcessor = object : InputAdapter() {
            override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                val py = Gdx.graphics.height - screenY.toFloat()
                if (pointer == 0 && buyButton.contains(screenX.toFloat(), py)) {
                    buyHeldSince = clock
                    lastRepeatBuy = clock
                    buyOne()
                } else if (pointer == 0 && py > bottomBarPx && py < Gdx.graphics.height - topBarPx) {
                    val world = viewport.unproject(Vector2(screenX.toFloat(), screenY.toFloat()))
                    tryDrop(world.x)
                } else if (pointer >= 1) {
                    burst()
                }
                return true
            }

            override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                if (pointer == 0) buyHeldSince = -1f
                return true
            }

            override fun keyDown(keycode: Int): Boolean {
                if (keycode == Input.Keys.S) burst()
                return true
            }
        }
    }

    override fun resize(width: Int, height: Int) {
        val d = hudScale()
        topBarPx = 56f * d
        bottomBarPx = 112f * d
        val areaH = (height - topBarPx - bottomBarPx).coerceAtLeast(1f)
        val scale = minOf(width / BoardLayout.WIDTH, areaH / BoardLayout.HEIGHT)
        val w = (BoardLayout.WIDTH * scale).toInt()
        val h = (BoardLayout.HEIGHT * scale).toInt()
        viewport.setWorldSize(BoardLayout.WIDTH, BoardLayout.HEIGHT)
        viewport.setScreenBounds((width - w) / 2, bottomBarPx.toInt() + ((areaH - h) / 2).toInt(), w, h)
        viewport.camera.position.set(BoardLayout.WIDTH / 2f, BoardLayout.HEIGHT / 2f, 0f)
        viewport.camera.viewportWidth = BoardLayout.WIDTH
        viewport.camera.viewportHeight = BoardLayout.HEIGHT
        viewport.camera.update()
        hudMatrix.setToOrtho2D(0f, 0f, width.toFloat(), height.toFloat())
        val bw = minOf(width - 24f * d, 320f * d)
        buyButton.set((width - bw) / 2f, 14f * d, bw, 64f * d)
    }

    override fun render() {
        val delta = Gdx.graphics.deltaTime
        clock += delta
        notes.beginFrame(delta)

        if (demo) {
            autoDropTimer += delta
            if (autoDropTimer >= 0.12f) {
                autoDropTimer = 0f
                session.dropFree(random.nextFloat() * BoardLayout.WIDTH)
            }
        }

        session.update(delta)
        consumeEvents()
        consumeSessionEvents()
        updateUi(delta)
        updateRates(delta)
        draw()
    }

    private fun tryDrop(x: Float) {
        when (session.tryDrop(x)) {
            DropResult.NO_STOCK -> {
                hintUntil = clock + 2.5f
            }
            else -> Unit
        }
    }

    private fun buyOne() {
        if (session.buy()) {
            notes.playPlot(7, 0.6f, 0f)
            haptics.vibrate(HapticProfile.PLOT.durationMs, HapticProfile.PLOT.amplitude)
        } else {
            hintUntil = clock + 2.5f
        }
    }

    /** Rafale de billes de test (sans coût ni gain) pour la mesure de charge. */
    private fun burst() {
        repeat(BURST_SIZE) { session.dropFree(random.nextFloat() * BoardLayout.WIDTH) }
    }

    private fun consumeSessionEvents() {
        for (e in session.events) {
            when (e) {
                is SessionEvent.Landed -> if (e.landing.leveledUp) {
                    toasts += Toast("Niveau ${e.landing.level}", clock + 2.5f, LEVEL_COLOR)
                    for ((i, degree) in intArrayOf(5, 6, 7, 8).withIndex()) pendingNotes += (clock + 0.12f * i) to degree
                }
                SessionEvent.Rescue -> toasts += Toast("Bille offerte", clock + 2.5f, RESCUE_COLOR)
            }
        }
        session.events.clear()
    }

    private fun updateUi(delta: Float) {
        shownBalance += (session.player.balance - shownBalance) * (1f - Math.exp(-10.0 * delta).toFloat())
        if (kotlin.math.abs(session.player.balance - shownBalance) < 0.5) shownBalance = session.player.balance
        toasts.removeAll { it.until < clock }
        val it = pendingNotes.iterator()
        while (it.hasNext()) {
            val (at, degree) = it.next()
            if (clock >= at) {
                notes.playSlot(degree, 0.6f, 0f)
                it.remove()
            }
        }
        if (buyHeldSince >= 0f && clock - buyHeldSince > 0.5f && clock - lastRepeatBuy > 0.12f) {
            lastRepeatBuy = clock
            buyOne()
        }
        if (save) {
            autoSaveTimer += delta
            if (autoSaveTimer >= 15f) {
                autoSaveTimer = 0f
                saveNow()
            }
        }
    }

    private fun saveNow() {
        if (!save || !session.dirty) return
        store.save(session.snapshot())
        session.markSaved()
    }

    override fun pause() = saveNow()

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

        viewport.apply()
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

        com.badlogic.gdx.graphics.glutils.HdpiUtils.glViewport(0, 0, Gdx.graphics.width, Gdx.graphics.height)
        shapes.projectionMatrix = hudMatrix
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        drawHudShapes()
        shapes.end()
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
            layout.setText(worldFont, CompactNumber.format(Economy.slotGain(slot.index, session.player.level)))
            worldFont.draw(
                batch,
                layout,
                BoardLayout.slotCenterX(slot.index) - layout.width / 2f,
                0.35f + layout.height / 2f,
            )
        }
    }

    private fun drawHudShapes() {
        val w = Gdx.graphics.width.toFloat()
        val h = Gdx.graphics.height.toFloat()
        val d = hudScale()
        shapes.color = BAR
        shapes.rect(0f, h - topBarPx, w, topBarPx)
        shapes.rect(0f, 0f, w, bottomBarPx)
        // Barre d'expérience
        val barW = w * 0.34f
        shapes.color = XP_BACK
        shapes.rect(12f * d, h - topBarPx + 10f * d, barW, 8f * d)
        shapes.color = XP_FRONT
        shapes.rect(12f * d, h - topBarPx + 10f * d, barW * session.player.levelProgress.toFloat(), 8f * d)
        // Bouton d'achat
        val p = session.player
        val held = buyHeldSince >= 0f
        shapes.color = if (p.canBuy) (if (held) BUY_PRESSED else BUY) else BUY_OFF
        shapes.rect(buyButton.x, buyButton.y, buyButton.width, buyButton.height)
        // Icône de bille du stock
        shapes.color = Color.WHITE
        shapes.circle(18f * d + 8f * d, bottomBarPx - 14f * d - 8f * d, 7f * d, 20)
    }

    private fun text(str: String, x: Float, y: Float, size: Float, color: Color, align: Int = 0, width: Float = 0f) {
        hudFont.data.setScale(hudScale() * size)
        hudFont.color = color
        layout.setText(hudFont, str)
        val px = when (align) {
            1 -> x + (width - layout.width) / 2f
            2 -> x + width - layout.width
            else -> x
        }
        hudFont.draw(batch, layout, px, y)
    }

    private fun drawHud() {
        val d = hudScale()
        val w = Gdx.graphics.width.toFloat()
        val h = Gdx.graphics.height.toFloat()
        val p = session.player
        text("Niveau ${p.level}", 12f * d, h - 12f * d, 1.3f, HUD_STRONG)
        text("${CompactNumber.format(shownBalance)} Billets", 0f, h - 12f * d, 1.3f, HUD_STRONG, 2, w - 12f * d)
        // Stock
        text("x ${p.stock}", 40f * d, bottomBarPx - 10f * d, 1.3f, HUD_STRONG)
        text("FPS ${Gdx.graphics.framesPerSecond} · billes ${board.balls.size}", 0f, bottomBarPx - 12f * d, 0.8f, HUD, 2, w - 12f * d)
        // Bouton d'achat
        text("Acheter une bille", buyButton.x, buyButton.y + buyButton.height - 12f * d, 1.2f, BUY_TEXT, 1, buyButton.width)
        text("${CompactNumber.format(p.price)} Billets", buyButton.x, buyButton.y + buyButton.height - 36f * d, 1.0f, BUY_TEXT, 1, buyButton.width)
        // Aide et annonces
        if (clock < hintUntil) {
            val msg = if (p.stock <= 0) "Plus de bille : achetez-en une ci-dessous" else "Pas assez de Billets"
            text(msg, 0f, bottomBarPx + 36f * d, 1.0f, HUD_STRONG, 1, w)
        }
        var y = h * 0.62f
        for (t in toasts) {
            val fade = ((t.until - clock) / 0.5f).coerceIn(0f, 1f)
            text(t.text, 0f, y, 2.0f, Color(t.color.r, t.color.g, t.color.b, fade), 1, w)
            y -= 40f * d
        }
    }

    private fun hudScale(): Float = Gdx.graphics.density.coerceAtLeast(1f)

    private fun newFont(): BitmapFont {
        val font = BitmapFont()
        font.setUseIntegerPositions(false)
        font.region.texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        return font
    }

    override fun dispose() {
        saveNow()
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
        val HUD: Color = Color(1f, 1f, 1f, 0.55f)
        val HUD_STRONG: Color = Color(1f, 1f, 1f, 0.92f)
        val BAR: Color = Color.valueOf("0f1426")
        val XP_BACK: Color = Color.valueOf("2a3560")
        val XP_FRONT: Color = Color.valueOf("8da2d8")
        val BUY: Color = Color.valueOf("e8a33d")
        val BUY_PRESSED: Color = Color.valueOf("f5bd6a")
        val BUY_OFF: Color = Color.valueOf("4a4f66")
        val BUY_TEXT: Color = Color.valueOf("1b1205")
        val LEVEL_COLOR: Color = Color.valueOf("ffd98a")
        val RESCUE_COLOR: Color = Color.valueOf("9be3b5")
    }
}

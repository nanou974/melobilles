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
import fr.nanou974.melobilles.core.ThemeSchedule
import fr.nanou974.melobilles.platform.Haptics
import fr.nanou974.melobilles.theme.Backdrops
import fr.nanou974.melobilles.theme.PegStyle
import fr.nanou974.melobilles.theme.Palette
import fr.nanou974.melobilles.theme.Theme
import fr.nanou974.melobilles.theme.Themes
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
    private val startTheme: Int = -1,
    private val startDark: Boolean = false,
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
    private var hintUntil = -10f
    private var topBarPx = 0f
    private var melody = fr.nanou974.melobilles.core.MelodyPlayer(fr.nanou974.melobilles.core.Melodies.forLevel(1))
    private var theme: Theme = Themes.ALL[0]
    private var pal: Palette = theme.palette(false)
    private var darkMode = false
    private var debugTheme = -1
    private var pendingTheme: Theme? = null
    private var transition = -1f
    private var bottomBarPx = 0f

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
        if (startTheme >= 0) {
            theme = Themes.ALL[startTheme % Themes.ALL.size]
            debugTheme = Themes.ALL.indexOf(theme)
        }
        darkMode = startDark
        pal = theme.palette(darkMode)
        store = SaveStore()
        val loaded = if (save) store.load() else null
        session = GameSession(board, if (loaded != null) PlayerState(loaded) else PlayerState())
        melody = fr.nanou974.melobilles.core.MelodyPlayer(fr.nanou974.melobilles.core.Melodies.forLevel(session.player.level))
        notes = NoteBank(theme.instrument, melody.melody)
        shownBalance = session.player.balance

        Gdx.input.inputProcessor = object : InputAdapter() {
            override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                val py = Gdx.graphics.height - screenY.toFloat()
                if (pointer == 0 && py >= Gdx.graphics.height - topBarPx) {
                    // Provisoire (avant les réglages de l'étape 4) : gauche = thème suivant, droite = clair / sombre.
                    if (screenX < Gdx.graphics.width / 2) {
                        debugTheme = (currentThemeIndex() + 1) % Themes.ALL.size
                    } else {
                        darkMode = !darkMode
                        pal = theme.palette(darkMode)
                    }
                } else if (pointer == 0 && py > bottomBarPx && py < Gdx.graphics.height - topBarPx) {
                    val world = viewport.unproject(Vector2(screenX.toFloat(), screenY.toFloat()))
                    tryDrop(world.x)
                } else if (pointer >= 1) {
                    burst()
                }
                return true
            }

            override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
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
        bottomBarPx = 44f * d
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
        if (session.tryDrop(x) == DropResult.NO_FUNDS) hintUntil = clock + 2.5f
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

    private fun currentThemeIndex(): Int = Themes.ALL.indexOf(theme)

    private fun updateTheme(delta: Float) {
        // Une nouvelle mélodie à chaque niveau : elle repart du début.
        val wantedMelody = fr.nanou974.melobilles.core.Melodies.forLevel(session.player.level)
        if (wantedMelody !== melody.melody) {
            melody = fr.nanou974.melobilles.core.MelodyPlayer(wantedMelody)
            notes.setVoice(theme.instrument, wantedMelody)
            toasts += Toast(wantedMelody.name, clock + 3f, MELODY_COLOR)
        }
        if (transition < 0f) {
            val wanted = Themes.ALL[
                if (debugTheme >= 0) debugTheme else ThemeSchedule.index(session.player.level, Themes.ALL.size),
            ]
            if (wanted !== theme) {
                pendingTheme = wanted
                transition = 0f
                toasts += Toast("Thème : ${wanted.name}", clock + 3f, LEVEL_COLOR)
            }
        } else {
            transition += delta
            if (transition >= TRANSITION_HALF && pendingTheme != null) {
                theme = pendingTheme!!
                pal = theme.palette(darkMode)
                notes.setVoice(theme.instrument, melody.melody)
                pendingTheme = null
            }
            if (transition >= 2 * TRANSITION_HALF) transition = -1f
        }
    }

    private fun updateUi(delta: Float) {
        updateTheme(delta)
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
                    // Chaque choc joue la note suivante de la mélodie : le rythme vient des billes.
                    if (notes.playPlot(melody.peek(), volume, panFor(event.peg.x))) melody.advance()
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
        Gdx.gl.glClearColor(pal.screen.r, pal.screen.g, pal.screen.b, 1f)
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

        if (transition >= 0f) {
            val a = (1f - kotlin.math.abs(transition / TRANSITION_HALF - 1f)).coerceIn(0f, 1f)
            shapes.projectionMatrix = hudMatrix
            shapes.begin(ShapeRenderer.ShapeType.Filled)
            shapes.color = Color(pal.screen.r, pal.screen.g, pal.screen.b, a)
            shapes.rect(0f, 0f, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
            shapes.end()
        }
    }

    private fun drawBoardPanel() {
        Backdrops.draw(shapes, theme.backdrop, darkMode, clock)
        shapes.color = pal.veil
        shapes.rect(0f, 0f, BoardLayout.WIDTH, BoardLayout.HEIGHT)
        shapes.color = pal.wall
        shapes.rect(-0.08f, 0f, 0.08f, BoardLayout.HEIGHT)
        shapes.rect(BoardLayout.WIDTH, 0f, 0.08f, BoardLayout.HEIGHT)
    }

    private fun drawSlots() {
        val maxGain = BoardLayout.SLOT_GAINS.max().toFloat()
        for (slot in board.slots) {
            val left = slot.index * BoardLayout.SLOT_WIDTH
            val t = slot.gain / maxGain
            val wobble = kotlin.math.sin(clock * 70f) * 0.07f * slot.shake
            shapes.color = pal.slotLow.cpy().lerp(pal.slotHigh, t).lerp(Color.WHITE, 0.45f * slot.shake)
            shapes.rect(left + 0.07f, 0f + wobble, BoardLayout.SLOT_WIDTH - 0.14f, 0.7f)
        }
        shapes.color = pal.divider
        for (i in 1 until BoardLayout.SLOT_COUNT) {
            shapes.rect(i * BoardLayout.SLOT_WIDTH - 0.04f, 0f, 0.08f, BoardLayout.SLOT_WALL_HEIGHT)
            shapes.circle(i * BoardLayout.SLOT_WIDTH, BoardLayout.SLOT_WALL_HEIGHT, 0.06f, 12)
        }
    }

    private fun drawPegs() {
        for (peg in board.pegs) {
            // Le plot grossit puis reprend sa taille.
            val grow = 1f + 0.7f * peg.bump
            shapes.color = pal.peg.cpy().lerp(Color.WHITE, 0.5f * peg.bump)
            val r = BoardLayout.PEG_RADIUS * grow
            when (theme.pegStyle) {
                PegStyle.CIRCLE -> shapes.circle(peg.x, peg.y, r, 20)
                PegStyle.PEBBLE -> shapes.ellipse(peg.x - r * 1.2f, peg.y - r * 0.9f, r * 2.4f, r * 1.8f, 20)
                PegStyle.ROCK -> shapes.circle(peg.x, peg.y, r * 1.1f, 5)
                PegStyle.MOSS -> {
                    shapes.circle(peg.x, peg.y, r, 20)
                    shapes.color = pal.peg.cpy().lerp(Color.valueOf("8fcf6b"), 0.6f)
                    shapes.circle(peg.x, peg.y + r * 0.45f, r * 0.55f, 12)
                }
            }
        }
    }

    private fun drawBalls() {
        if (pal.ballRim.a > 0f) {
            shapes.color = pal.ballRim
            for (ball in board.balls) {
                val p = ball.body.position
                shapes.circle(p.x, p.y, BoardLayout.BALL_RADIUS * 1.18f, 24)
            }
        }
        shapes.color = pal.ball
        for (ball in board.balls) {
            val p = ball.body.position
            shapes.circle(p.x, p.y, BoardLayout.BALL_RADIUS, 24)
        }
    }

    private fun drawSlotLabels() {
        worldFont.color = pal.label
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
        shapes.color = pal.bar
        shapes.rect(0f, h - topBarPx, w, topBarPx)
        shapes.rect(0f, 0f, w, bottomBarPx)
        // Barre d'expérience
        val barW = w * 0.34f
        shapes.color = pal.xpBack
        shapes.rect(12f * d, h - topBarPx + 10f * d, barW, 8f * d)
        shapes.color = pal.xpFront
        shapes.rect(12f * d, h - topBarPx + 10f * d, barW * session.player.levelProgress.toFloat(), 8f * d)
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
        text("Niveau ${p.level}", 12f * d, h - 12f * d, 1.3f, pal.text)
        text("${CompactNumber.format(shownBalance)} Billets", 0f, h - 12f * d, 1.3f, pal.text, 2, w - 12f * d)
        val price = CompactNumber.format(p.price)
        val ok = p.stock > 0 || p.canBuy
        text(if (p.stock > 0) "Bille offerte" else "Bille : $price Billets", 12f * d, bottomBarPx - 24f * d, 1.2f, if (ok) pal.text else pal.textDim)
        text("FPS ${Gdx.graphics.framesPerSecond} · billes ${board.balls.size}", 0f, bottomBarPx - 28f * d, 0.8f, pal.textDim, 2, w - 12f * d)
        // Aide et annonces
        if (clock < hintUntil) {
            val msg = "Pas assez de Billets"
            text(msg, 0f, bottomBarPx + 36f * d, 1.0f, pal.text, 1, w)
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
        const val BURST_SIZE = 40

        /** Le texte par défaut fait 15 pixels ; en unités du monde (tableau de 9 × 16) il faut le réduire. */
        const val WORLD_FONT_SCALE = 0.022f

        /** Volume des cloches des cases (adouci après les premiers essais). */
        const val SLOT_VOLUME = 0.7f

        const val TRANSITION_HALF = 0.6f

        val MELODY_COLOR: Color = Color.valueOf("c9d6ff")
        val LEVEL_COLOR: Color = Color.valueOf("ffd98a")
        val RESCUE_COLOR: Color = Color.valueOf("9be3b5")
    }
}

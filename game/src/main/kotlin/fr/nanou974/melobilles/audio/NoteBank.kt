package fr.nanou974.melobilles.audio

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.audio.Sound
import com.badlogic.gdx.utils.Disposable
import fr.nanou974.melobilles.core.BoardLayout
import fr.nanou974.melobilles.core.Instrument
import fr.nanou974.melobilles.core.Melody
import fr.nanou974.melobilles.core.PentatonicScale
import fr.nanou974.melobilles.core.ToneSynth
import fr.nanou974.melobilles.core.WavEncoder

/**
 * Les notes du jeu, fabriquées par le code au démarrage (aucun fichier audio dans l'application).
 * Chaque note est écrite dans un petit fichier WAV du cache de l'application, puis chargée comme un son.
 */
class NoteBank(instrument: Instrument = Instrument.PIANO, melody: Melody = Melody.FRERE_JACQUES) : Disposable {
    private var melody = melody
    private var instrument = instrument

    private val plotSounds = HashMap<Int, Sound>()
    private val slotSounds = HashMap<Int, Sound>()
    private val lastPlayed = HashMap<Sound, Float>()
    private var clock = 0f
    private var playedThisFrame = 0
    private var lastPlotTime = -10f

    init {
        loadPlots()
        for (gain in BoardLayout.SLOT_GAINS.distinct()) {
            val degree = PentatonicScale.slotDegree(gain)
            if (degree !in slotSounds) {
                slotSounds[degree] = load("slot-$degree", ToneSynth.bell(PentatonicScale.frequency(degree)))
            }
        }
    }

    private fun loadPlots() {
        for (note in melody.distinctNotes) {
            plotSounds[note] = load("plot-$note", instrument.render(melody.frequency(note)))
        }
    }

    /** Change l'instrument (changement de thème) et/ou la mélodie (changement de niveau) des plots. */
    fun setVoice(instrument: Instrument, melody: Melody) {
        if (instrument == this.instrument && melody === this.melody) return
        this.instrument = instrument
        this.melody = melody
        plotSounds.values.forEach { it.dispose() }
        plotSounds.clear()
        lastPlayed.clear()
        loadPlots()
    }

    /** À appeler une fois par image : fait avancer l'horloge et libère le quota de sons de l'image. */
    fun beginFrame(delta: Float) {
        clock += delta
        playedThisFrame = 0
    }

    /** Joue la note [semitone] d'un plot. Renvoie faux si elle n'a pas pu l'être (trop de sons à la fois) : la mélodie ne l'avance pas. */
    fun playPlot(semitone: Int, volume: Float, pan: Float): Boolean {
        if (clock - lastPlotTime < MIN_PLOT_INTERVAL) return false
        val sound = plotSounds[semitone] ?: return false
        if (playedThisFrame >= MAX_SOUNDS_PER_FRAME) return false
        lastPlotTime = clock
        playedThisFrame++
        sound.play(volume, 1f, pan)
        return true
    }

    fun playSlot(degree: Int, volume: Float, pan: Float) {
        slotSounds[degree]?.let { play(it, volume, pan, 0f) }
    }

    private fun play(sound: Sound, volume: Float, pan: Float, minDelay: Float) {
        if (playedThisFrame >= MAX_SOUNDS_PER_FRAME) return
        val last = lastPlayed[sound]
        if (last != null && clock - last < minDelay) return
        lastPlayed[sound] = clock
        playedThisFrame++
        sound.play(volume, 1f, pan)
    }

    private fun load(name: String, samples: ShortArray): Sound {
        val file = Gdx.files.local("notes/$name.wav")
        file.writeBytes(WavEncoder.encode(samples), false)
        return Gdx.audio.newSound(file)
    }

    override fun dispose() {
        plotSounds.values.forEach { it.dispose() }
        slotSounds.values.forEach { it.dispose() }
    }

    private companion object {
        /** Une même note ne se rejoue pas plus vite que cela : évite la saturation quand les billes sont nombreuses. */
        const val MIN_PLOT_INTERVAL = 0.04f
        const val MAX_SOUNDS_PER_FRAME = 8
    }
}

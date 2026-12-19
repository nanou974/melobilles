package fr.nanou974.melobilles.core

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/** Synthèse de notes courtes, sans aucun fichier audio. Les échantillons sont en 16 bits, mono. */
object ToneSynth {
    const val SAMPLE_RATE = 22050
    private const val FADE_OUT_SECONDS = 0.03

    /** Note boisée et douce, type marimba. */
    fun marimba(frequency: Double, seconds: Double = 0.7): ShortArray = render(seconds) { t ->
        val attack = 1.0 - exp(-t / 0.002)
        val body = sin(2 * PI * frequency * t) * exp(-t / 0.22)
        val knock = 0.35 * sin(2 * PI * frequency * 4.0 * t) * exp(-t / 0.05)
        0.6 * attack * (body + knock)
    }

    /** Piano doux : fondamentale riche, déclin moyen. */
    fun piano(frequency: Double, seconds: Double = 0.9): ShortArray = render(seconds) { t ->
        val attack = 1.0 - exp(-t / 0.003)
        val v = sin(2 * PI * frequency * t) * exp(-t / 0.45) +
            0.35 * sin(2 * PI * frequency * 2 * t) * exp(-t / 0.25) +
            0.12 * sin(2 * PI * frequency * 3 * t) * exp(-t / 0.15)
        0.55 * attack * v
    }

    /** Boîte à musique : notes claires et brèves, partiels élevés qui s'éteignent vite. */
    fun musicBox(frequency: Double, seconds: Double = 0.8): ShortArray = render(seconds) { t ->
        val attack = 1.0 - exp(-t / 0.001)
        val v = sin(2 * PI * frequency * 2 * t) * exp(-t / 0.35) +
            0.4 * sin(2 * PI * frequency * 5.04 * t) * exp(-t / 0.08)
        0.42 * attack * v
    }

    /** Handpan : son rond et chaud, attaque douce, longue résonance. */
    fun handpan(frequency: Double, seconds: Double = 1.0): ShortArray = render(seconds) { t ->
        val attack = 1.0 - exp(-t / 0.008)
        val v = sin(2 * PI * frequency * t) * exp(-t / 0.5) +
            0.45 * sin(2 * PI * frequency * 2.0 * t) * exp(-t / 0.3) +
            0.15 * sin(2 * PI * frequency * 3.01 * t) * exp(-t / 0.18)
        0.6 * attack * v
    }

    /** Harpe : corde pincée, harmoniques décroissantes. */
    fun harp(frequency: Double, seconds: Double = 1.0): ShortArray = render(seconds) { t ->
        val attack = 1.0 - exp(-t / 0.002)
        var v = 0.0
        for (n in 1..5) v += (1.0 / n) * sin(2 * PI * frequency * n * t) * exp(-t / (0.6 / (1 + 0.5 * (n - 1))))
        0.45 * attack * v
    }

    /** Note de cloche douce (peu d'aigus, attaque arrondie) : utilisée pour les cases. */
    fun bell(frequency: Double, seconds: Double = 1.2): ShortArray {
        val partials = doubleArrayOf(1.0, 2.0, 2.76, 5.4)
        val amplitudes = doubleArrayOf(1.0, 0.3, 0.12, 0.03)
        return render(seconds) { t ->
            val attack = 1.0 - exp(-t / 0.004)
            var sum = 0.0
            for (i in partials.indices) {
                sum += amplitudes[i] * sin(2 * PI * frequency * partials[i] * t) * exp(-t / (0.6 / (1 + i * 0.6)))
            }
            0.4 * attack * sum
        }
    }

    private fun render(seconds: Double, sample: (Double) -> Double): ShortArray {
        val count = (seconds * SAMPLE_RATE).toInt()
        val fadeStart = count - (FADE_OUT_SECONDS * SAMPLE_RATE).toInt()
        val out = ShortArray(count)
        for (n in 0 until count) {
            var v = sample(n.toDouble() / SAMPLE_RATE)
            if (n >= fadeStart) v *= (count - n).toDouble() / (count - fadeStart)
            out[n] = (v.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }
}

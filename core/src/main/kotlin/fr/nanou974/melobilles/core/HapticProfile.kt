package fr.nanou974.melobilles.core

import kotlin.math.ln

/** Une vibration : durée en millisecondes et intensité de 1 à 255. */
data class Vibration(val durationMs: Int, val amplitude: Int)

/** Les vibrations du jeu : un tic discret sur chaque plot, une secousse plus ou moins forte par case. */
object HapticProfile {
    val PLOT = Vibration(durationMs = 12, amplitude = 80)

    /** Deux tics de plot sont espacés d'au moins ce délai (en secondes). */
    const val PLOT_MIN_INTERVAL = 0.05f

    const val SLOT_MIN_MS = 60
    const val SLOT_MAX_MS = 400
    const val SLOT_MIN_AMPLITUDE = 170
    const val SLOT_MAX_AMPLITUDE = 255

    /**
     * Vibration d'une case selon son gain : la plus faible dure [SLOT_MIN_MS] ms, celle du centre (gain maximal)
     * dure [SLOT_MAX_MS] ms et vibre à pleine puissance. L'échelle suit le logarithme du gain, comme la hauteur des notes.
     */
    fun slot(gain: Int, maxGain: Int): Vibration {
        val strength = if (maxGain <= 1) 1.0 else (ln(gain.toDouble()) / ln(maxGain.toDouble())).coerceIn(0.0, 1.0)
        return Vibration(
            durationMs = (SLOT_MIN_MS + (SLOT_MAX_MS - SLOT_MIN_MS) * strength).toInt(),
            amplitude = (SLOT_MIN_AMPLITUDE + (SLOT_MAX_AMPLITUDE - SLOT_MIN_AMPLITUDE) * strength).toInt(),
        )
    }
}

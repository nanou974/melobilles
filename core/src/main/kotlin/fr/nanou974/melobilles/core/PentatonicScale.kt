package fr.nanou974.melobilles.core

import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow

/**
 * Gamme pentatonique majeure : toutes les combinaisons de notes sonnent juste ensemble,
 * ce qui garantit un résultat mélodieux quoi qu'il arrive sur le tableau.
 */
object PentatonicScale {
    private val SEMITONES = intArrayOf(0, 2, 4, 7, 9)
    private const val DEGREES_PER_OCTAVE = 5

    /** Do central (C4). */
    const val BASE_HZ = 261.63

    /** Nombre de degrés (sur 2 octaves) répartis de gauche à droite sur les plots. */
    const val PLOT_DEGREES = 10

    /** Premier degré des notes de cases : une octave au-dessus des plots les plus graves (Do5 à Sol5, autour de 520 à 780 Hz). */
    const val SLOT_FIRST_DEGREE = 5

    fun frequency(degree: Int, baseHz: Double = BASE_HZ): Double {
        val octave = Math.floorDiv(degree, DEGREES_PER_OCTAVE)
        val index = Math.floorMod(degree, DEGREES_PER_OCTAVE)
        return baseHz * 2.0.pow((SEMITONES[index] + 12 * octave) / 12.0)
    }

    /** Degré d'un plot selon sa position : grave à gauche, aigu à droite. */
    fun plotDegree(x: Float): Int =
        floor(x / BoardLayout.WIDTH * PLOT_DEGREES).toInt().coerceIn(0, PLOT_DEGREES - 1)

    /** Degré d'une case : plus le gain est élevé, plus la note est aiguë. */
    fun slotDegree(gain: Int): Int {
        require(gain >= 1) { "Le gain d'une case est au moins 1" }
        return SLOT_FIRST_DEGREE + floor(ln(gain.toDouble()) / ln(2.0)).toInt()
    }
}

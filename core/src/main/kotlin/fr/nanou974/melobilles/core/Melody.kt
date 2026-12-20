package fr.nanou974.melobilles.core

import kotlin.math.pow

/**
 * Une mélodie : des notes données en demi-tons à partir du Do central (0 = Do, 2 = Ré, 4 = Mi...).
 * Les silences et les durées sont volontairement absents : c'est le choc des billes qui fait le rythme.
 */
class Melody(val name: String, val semitones: List<Int>) {
    val distinctNotes: List<Int> = semitones.distinct().sorted()

    fun frequency(semitone: Int, octaveShift: Int = 1): Double =
        PentatonicScale.BASE_HZ * 2.0.pow((semitone + 12 * octaveShift) / 12.0)

    companion object {
        /** Frère Jacques (chanson traditionnelle, domaine public), en Do majeur. */
        val FRERE_JACQUES = Melody(
            "Frère Jacques",
            buildList {
                repeat(2) { addAll(listOf(0, 2, 4, 0)) }
                repeat(2) { addAll(listOf(4, 5, 7)) }
                repeat(2) { addAll(listOf(7, 9, 7, 5, 4, 0)) }
                repeat(2) { addAll(listOf(0, -5, 0)) }
            },
        )
    }
}

/** Joue une mélodie note après note, en boucle : chaque appel à [peek] puis [advance] passe à la note suivante. */
class MelodyPlayer(val melody: Melody) {
    var position = 0
        private set

    fun peek(): Int = melody.semitones[position]

    fun advance() {
        position = (position + 1) % melody.semitones.size
    }
}

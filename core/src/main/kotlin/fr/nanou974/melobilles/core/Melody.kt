package fr.nanou974.melobilles.core

import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Une mélodie : des notes données en demi-tons à partir du Do central (0 = Do4, 2 = Ré4, 12 = Do5...).
 * Les silences et les durées sont volontairement absents : c'est le choc des billes qui fait le rythme.
 */
class Melody(val name: String, val semitones: List<Int>) {
    val distinctNotes: List<Int> = semitones.distinct().sorted()

    /** Octave de décalage choisie pour que la mélodie sonne autour du Do5 (clair, sans être strident). */
    val octaveShift: Int = ((12.0 - semitones.average()) / 12.0).roundToInt()

    fun frequency(semitone: Int): Double = PentatonicScale.BASE_HZ * 2.0.pow((semitone + 12 * octaveShift) / 12.0)

    companion object {
        /** Lit des notes écrites « C4 D#4 Bb3 » (Do4 = 0 ; # dièse, b bémol). */
        fun parse(name: String, notes: String): Melody {
            val base = mapOf('C' to 0, 'D' to 2, 'E' to 4, 'F' to 5, 'G' to 7, 'A' to 9, 'B' to 11)
            val list = notes.trim().split(Regex("\\s+")).map { token ->
                var semitone = base.getValue(token[0])
                var i = 1
                while (token[i] == '#' || token[i] == 'b') {
                    semitone += if (token[i] == '#') 1 else -1
                    i++
                }
                semitone + 12 * (token.substring(i).toInt() - 4)
            }
            return Melody(name, list)
        }

        /** Frère Jacques (chanson traditionnelle, domaine public), en Do majeur. */
        val FRERE_JACQUES = parse(
            "Frère Jacques",
            "C4 D4 E4 C4 C4 D4 E4 C4 E4 F4 G4 E4 F4 G4 G4 A4 G4 F4 E4 C4 G4 A4 G4 F4 E4 C4 C4 G3 C4 C4 G3 C4",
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

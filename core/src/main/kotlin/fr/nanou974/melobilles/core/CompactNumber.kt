package fr.nanou974.melobilles.core

import java.util.Locale
import kotlin.math.roundToLong

/** Affichage court des grands nombres : 1 234 → « 1,23k », 5 600 000 → « 5,6M »... avec un point décimal neutre. */
object CompactNumber {
    private val SUFFIXES = listOf("", "k", "M", "B", "T", "Qa", "Qi", "Sx", "Sp", "Oc", "No", "Dc")

    fun format(value: Double): String {
        if (value.isNaN()) return "0"
        if (value < 0) return "-" + format(-value)
        if (value.isInfinite()) return "∞"
        if (value < 999.5) return value.roundToLong().toString()

        var scaled = value
        var tier = 0
        while (scaled >= 999.5 && tier < SUFFIXES.size - 1) {
            scaled /= 1000.0
            tier++
        }
        if (scaled >= 999.5) {
            return String.format(Locale.ROOT, "%.2e", value).replace("e+", "e")
        }
        val text = when {
            scaled < 10 -> String.format(Locale.ROOT, "%.2f", scaled)
            scaled < 100 -> String.format(Locale.ROOT, "%.1f", scaled)
            else -> String.format(Locale.ROOT, "%.0f", scaled)
        }
        return text.trimEnd('0').trimEnd('.') + SUFFIXES[tier]
    }
}

package fr.nanou974.melobilles.core

import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.round

/** Réglages de l'économie : tout se règle ici, à un seul endroit. */
object EconomyConfig {
    const val START_BALANCE = 25.0
    const val START_STOCK = 0

    /**
     * Les gains des cases du tableau sont des proportions (1, 2, 4, 8...) ; elles sont multipliées par cette unité.
     * Des montants plus grands donnent des prix plus fins (une hausse de 5 % se voit sur 15 Billets, pas sur 3).
     */
    const val GAIN_UNIT = 5.0

    /** Prix de la première bille blanche, en Billets. */
    const val BASE_PRICE = 15.0

    /**
     * Le prix suit `BASE_PRICE × (1 + achats / PRICE_SCALE) ^ PRICE_EXPONENT` : chaque bille coûte un peu plus cher
     * que la précédente, mais la hausse reste lente. Une hausse exponentielle (+2 % par achat) finirait par dépasser
     * les gains, qui ne croissent qu'avec le niveau : le jeu ne doit jamais s'essouffler.
     */
    const val PRICE_SCALE = 1500.0
    const val PRICE_EXPONENT = 1.5

    /** Les gains des 7 cases sont multipliés par ce facteur à chaque niveau. */
    const val GAIN_GROWTH = 1.5

    /** Expérience nécessaire pour passer du niveau 1 au niveau 2. */
    const val FIRST_LEVEL_XP = 1200.0

    /**
     * L'expérience demandée croît plus vite (×1,8) que les gains (×1,5) : le nombre de billes à lâcher par niveau
     * augmente de 20 % à chaque niveau (environ 60 billes au niveau 1, 450 au niveau 10, 3 000 au niveau 20).
     */
    const val XP_GROWTH = 1.8

    const val MAX_LEVEL = 1000
}

/** Calculs de l'économie, sans aucun état. */
object Economy {
    /** Prix de la prochaine bille blanche quand on en a déjà acheté [purchases]. */
    fun ballPrice(purchases: Long): Double =
        round(EconomyConfig.BASE_PRICE * (1.0 + purchases / EconomyConfig.PRICE_SCALE).pow(EconomyConfig.PRICE_EXPONENT))

    /** Gain d'une bille qui tombe dans la case [slot] au niveau [level]. */
    fun slotGain(slot: Int, level: Int): Double =
        round(BoardLayout.SLOT_GAINS[slot] * EconomyConfig.GAIN_UNIT * EconomyConfig.GAIN_GROWTH.pow(level - 1)).coerceAtLeast(1.0)

    /** Gain moyen d'une bille lâchée près du centre au niveau 1, mesuré par simulation (voir les tests de la physique). */
    const val TYPICAL_AVERAGE_GAIN_LEVEL_1 = 4.0 * EconomyConfig.GAIN_UNIT

    /** Expérience totale à atteindre pour arriver au niveau [level] (0 pour le niveau 1). */
    fun xpForLevel(level: Int): Double {
        if (level <= 1) return 0.0
        val g = EconomyConfig.XP_GROWTH
        return EconomyConfig.FIRST_LEVEL_XP * (g.pow(level - 1) - 1.0) / (g - 1.0)
    }

    fun levelFor(xp: Double): Int {
        if (xp <= 0.0 || xp.isNaN()) return 1
        val g = EconomyConfig.XP_GROWTH
        var level = (ln(xp * (g - 1.0) / EconomyConfig.FIRST_LEVEL_XP + 1.0) / ln(g)).toInt() + 1
        level = level.coerceIn(1, EconomyConfig.MAX_LEVEL)
        while (level > 1 && xpForLevel(level) > xp) level--
        while (level < EconomyConfig.MAX_LEVEL && xpForLevel(level + 1) <= xp) level++
        return level
    }

    /** Avancement dans le niveau actuel, de 0 à 1. */
    fun levelProgress(xp: Double): Double {
        val level = levelFor(xp)
        if (level >= EconomyConfig.MAX_LEVEL) return 1.0
        val start = xpForLevel(level)
        val end = xpForLevel(level + 1)
        return ((xp - start) / (end - start)).coerceIn(0.0, 1.0)
    }
}

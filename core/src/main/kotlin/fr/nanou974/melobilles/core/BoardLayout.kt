package fr.nanou974.melobilles.core

import kotlin.math.floor

/** Point du tableau, en unités du monde (1 unité = largeur de 1/9 du tableau). */
data class Point(val x: Float, val y: Float)

/**
 * Disposition du tableau (thème « Papier » : plots en quinconce régulier sur toute la largeur).
 * Toutes les dimensions sont en unités du monde physique ; le tableau fait 9 × 16 unités.
 *
 * Les valeurs ont été choisies par simulation (voir les tests du module `game`) : avec un triangle de plots,
 * les billes sont éjectées vers les côtés ; avec une grille qui remplit la largeur, elles se regroupent
 * en cloche autour du point de chute.
 */
object BoardLayout {
    const val WIDTH = 9f
    const val HEIGHT = 16f

    const val SLOT_COUNT = GameInfo.BOARD_SLOTS
    const val SLOT_WIDTH = WIDTH / SLOT_COUNT
    const val SLOT_WALL_HEIGHT = 1.8f

    const val BALL_RADIUS = 0.17f
    const val PEG_RADIUS = 0.1f

    /** Nombre de rangées de plots (une rangée sur deux est décalée d'un demi-écart). */
    const val PEG_ROWS = 11

    /** Distance entre la paroi et le premier plot des rangées « pleines » (assez pour qu'une bille passe). */
    const val PEG_MARGIN = 0.6f

    /** Les rangées « pleines » ont 10 plots, les rangées décalées en ont 9. */
    const val PEGS_PER_FULL_ROW = 10
    const val PEG_SPACING_X = (WIDTH - 2 * PEG_MARGIN) / (PEGS_PER_FULL_ROW - 1)
    const val PEG_SPACING_Y = 0.95f
    const val FIRST_ROW_Y = 14.2f

    /** Hauteur à laquelle une bille est lâchée. */
    const val DROP_Y = 15.3f

    /** Gains des 7 cases au niveau 1, du bord gauche au bord droit. */
    val SLOT_GAINS: IntArray = intArrayOf(1, 2, 4, 8, 4, 2, 1)

    fun pegs(): List<Point> {
        val pegs = ArrayList<Point>()
        for (row in 0 until PEG_ROWS) {
            val y = FIRST_ROW_Y - row * PEG_SPACING_Y
            if (row % 2 == 0) {
                for (i in 0 until PEGS_PER_FULL_ROW) pegs += Point(PEG_MARGIN + i * PEG_SPACING_X, y)
            } else {
                for (i in 0 until PEGS_PER_FULL_ROW - 1) pegs += Point(PEG_MARGIN + PEG_SPACING_X / 2f + i * PEG_SPACING_X, y)
            }
        }
        return pegs
    }

    fun slotCenterX(index: Int): Float = (index + 0.5f) * SLOT_WIDTH

    fun slotIndexAt(x: Float): Int = floor(x / SLOT_WIDTH).toInt().coerceIn(0, SLOT_COUNT - 1)

    /** Position horizontale d'une bille lâchée, gardée à l'intérieur des parois. */
    fun clampDropX(x: Float): Float = x.coerceIn(BALL_RADIUS + 0.05f, WIDTH - BALL_RADIUS - 0.05f)
}

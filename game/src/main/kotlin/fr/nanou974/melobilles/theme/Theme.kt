package fr.nanou974.melobilles.theme

import com.badlogic.gdx.graphics.Color
import fr.nanou974.melobilles.core.Instrument

enum class PegStyle { CIRCLE, PEBBLE, ROCK, MOSS }
enum class BackdropKind { PAPER, FOREST, BEACH, MOUNTAIN }

/** Les couleurs d'un thème dans un mode (clair ou sombre). */
class Palette(
    val screen: Color,
    val bar: Color,
    val text: Color,
    val textDim: Color,
    val wall: Color,
    val peg: Color,
    val ball: Color,
    val ballRim: Color,
    val slotLow: Color,
    val slotHigh: Color,
    val divider: Color,
    val label: Color,
    /** Voile posé sur le décor pour que plots et billes restent lisibles (la transparence compte). */
    val veil: Color,
    val xpBack: Color,
    val xpFront: Color,
)

class Theme(
    val id: String,
    val name: String,
    val instrument: Instrument,
    val pegStyle: PegStyle,
    val backdrop: BackdropKind,
    val light: Palette,
    val dark: Palette,
) {
    fun palette(darkMode: Boolean) = if (darkMode) dark else light
}

private fun c(hex: String, alpha: Float = 1f): Color = Color.valueOf(hex).also { it.a = alpha }

object Themes {
    val ALL: List<Theme> = listOf(
        Theme(
            "paper", "Papier", Instrument.PIANO, PegStyle.CIRCLE, BackdropKind.PAPER,
            light = Palette(
                screen = c("e9e3d3"), bar = c("f4efe2"), text = c("2b2a27"), textDim = c("2b2a27", 0.55f),
                wall = c("cdc4ad"), peg = c("55534e"), ball = c("ffffff"), ballRim = c("8a8576"),
                slotLow = c("d9d1bc"), slotHigh = c("e8b04a"), divider = c("b5ab92"), label = c("2b2a27"),
                veil = c("f7f2e6", 0.0f), xpBack = c("d9d1bc"), xpFront = c("55534e"),
            ),
            dark = Palette(
                screen = c("141b30"), bar = c("0f1426"), text = c("ffffff", 0.92f), textDim = c("ffffff", 0.55f),
                wall = c("2f3d6b"), peg = c("8da2d8"), ball = c("ffffff"), ballRim = c("ffffff", 0f),
                slotLow = c("33437a"), slotHigh = c("ffd98a"), divider = c("3b4a80"), label = c("0f1630"),
                veil = c("1c2541", 0.0f), xpBack = c("2a3560"), xpFront = c("8da2d8"),
            ),
        ),
        Theme(
            "forest", "Forêt", Instrument.MUSIC_BOX, PegStyle.MOSS, BackdropKind.FOREST,
            light = Palette(
                screen = c("c9dfb8"), bar = c("e3efd6"), text = c("1f3320"), textDim = c("1f3320", 0.55f),
                wall = c("6f8f5a"), peg = c("f7ecc8"), ball = c("d8f58a"), ballRim = c("3f6b2a"),
                slotLow = c("a9c98f"), slotHigh = c("f2c14e"), divider = c("5c7a48"), label = c("1f3320"),
                veil = c("f1f8e4", 0.30f), xpBack = c("b8d3a2"), xpFront = c("3f6b2a"),
            ),
            dark = Palette(
                screen = c("0a1711"), bar = c("07100c"), text = c("e6f5da", 0.92f), textDim = c("e6f5da", 0.55f),
                wall = c("27402f"), peg = c("c9a36b"), ball = c("d8f58a"), ballRim = c("d8f58a", 0f),
                slotLow = c("23402c"), slotHigh = c("f2d27a"), divider = c("2f5a3c"), label = c("0a1711"),
                veil = c("08130d", 0.30f), xpBack = c("1d3326"), xpFront = c("8fcf6b"),
            ),
        ),
        Theme(
            "beach", "Plage", Instrument.HANDPAN, PegStyle.PEBBLE, BackdropKind.BEACH,
            light = Palette(
                screen = c("bfe3ee"), bar = c("fbf1dc"), text = c("2a3a44"), textDim = c("2a3a44", 0.55f),
                wall = c("d9b97a"), peg = c("56534e"), ball = c("ffd3df"), ballRim = c("c2708a"),
                slotLow = c("f0d9a8"), slotHigh = c("f28f6b"), divider = c("c9a867"), label = c("3a2d1a"),
                veil = c("ffffff", 0.12f), xpBack = c("ecdcb6"), xpFront = c("2f8fb0"),
            ),
            dark = Palette(
                screen = c("08161f"), bar = c("060f15"), text = c("e8f4f8", 0.92f), textDim = c("e8f4f8", 0.55f),
                wall = c("4a3d28"), peg = c("b9b2a8"), ball = c("ffd3df"), ballRim = c("ffd3df", 0f),
                slotLow = c("3d3322"), slotHigh = c("f2a07a"), divider = c("6b5a38"), label = c("14100a"),
                veil = c("06121a", 0.28f), xpBack = c("1c2e3a"), xpFront = c("4fb3d6"),
            ),
        ),
        Theme(
            "mountain", "Montagne", Instrument.HARP, PegStyle.ROCK, BackdropKind.MOUNTAIN,
            light = Palette(
                screen = c("cfe2f0"), bar = c("ecf3f8"), text = c("22313f"), textDim = c("22313f", 0.55f),
                wall = c("8497ab"), peg = c("26323f"), ball = c("e6f7ff"), ballRim = c("4f7ea6"),
                slotLow = c("b7c9da"), slotHigh = c("f0b45a"), divider = c("73879b"), label = c("1c2a36"),
                veil = c("ffffff", 0.14f), xpBack = c("c5d5e3"), xpFront = c("4f7ea6"),
            ),
            dark = Palette(
                screen = c("0b121b"), bar = c("070c13"), text = c("e8f1fa", 0.92f), textDim = c("e8f1fa", 0.55f),
                wall = c("2a3a4d"), peg = c("a9b6c9"), ball = c("e6f7ff"), ballRim = c("e6f7ff", 0f),
                slotLow = c("2a3a4d"), slotHigh = c("f3c673"), divider = c("3d516a"), label = c("0b121b"),
                veil = c("08101a", 0.30f), xpBack = c("1d2a3a"), xpFront = c("7fb2dc"),
            ),
        ),
    )
}

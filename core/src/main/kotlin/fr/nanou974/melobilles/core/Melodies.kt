package fr.nanou974.melobilles.core

/**
 * Les mélodies du jeu, une par niveau (voir le cahier des charges, §6.2 bis). Chaque morceau est réduit à sa ligne
 * principale ; seules des œuvres du domaine public sont utilisées. Quand le niveau dépasse la liste, elle recommence.
 */
object Melodies {
    val ALL: List<Melody> = listOf(
        Melody.FRERE_JACQUES,
        Melody.parse(
            "Au clair de la lune",
            "C4 C4 C4 D4 E4 D4 C4 E4 D4 D4 C4 C4 C4 C4 D4 E4 D4 C4 E4 D4 D4 C4 " +
                "D4 D4 D4 D4 A3 A3 D4 C4 B3 A3 G3 C4 C4 C4 D4 E4 D4 C4 E4 D4 D4 C4",
        ),
        Melody.parse(
            "Ah ! vous dirai-je, maman",
            "C4 C4 G4 G4 A4 A4 G4 F4 F4 E4 E4 D4 D4 C4 G4 G4 F4 F4 E4 E4 D4 G4 G4 F4 F4 E4 E4 D4 " +
                "C4 C4 G4 G4 A4 A4 G4 F4 F4 E4 E4 D4 D4 C4",
        ),
        Melody.parse(
            "Berceuse (Brahms)",
            "E4 E4 G4 E4 E4 G4 E4 G4 C5 B4 A4 A4 G4 D4 E4 F4 D4 D4 E4 F4 D4 F4 B4 A4 G4 B4 C5 " +
                "E4 E4 G4 E4 E4 G4 E4 G4 C5 B4 A4 A4 G4 D4 E4 F4 D4 F4 B4 G4 C5",
        ),
        Melody.parse(
            "Vive le vent",
            "E4 E4 E4 E4 E4 E4 E4 G4 C4 D4 E4 F4 F4 F4 F4 F4 E4 E4 E4 E4 D4 D4 E4 D4 G4 " +
                "E4 E4 E4 E4 E4 E4 E4 G4 C4 D4 E4 F4 F4 F4 F4 F4 E4 E4 E4 G4 G4 F4 D4 C4",
        ),
        Melody.parse(
            "Menuet en sol",
            "D5 G4 A4 B4 C5 D5 G4 G4 E5 C5 D5 E5 F#5 G5 G4 G4 C5 D5 C5 B4 A4 B4 C5 B4 A4 G4 " +
                "F#4 G4 A4 B4 G4 B4 A4 D5 G4 A4 B4 C5 D5 G4 G4",
        ),
        Melody.parse(
            "Ode à la joie",
            "E4 E4 F4 G4 G4 F4 E4 D4 C4 C4 D4 E4 E4 D4 D4 E4 E4 F4 G4 G4 F4 E4 D4 C4 C4 D4 E4 D4 C4 C4 " +
                "D4 D4 E4 C4 D4 E4 F4 E4 C4 D4 E4 F4 E4 D4 C4 D4 G3 E4 E4 F4 G4 G4 F4 E4 D4 C4 C4 D4 E4 D4 C4 C4",
        ),
        Melody.parse(
            "Greensleeves",
            "A4 C5 D5 E5 F5 E5 D5 B4 G4 A4 B4 C5 A4 A4 G#4 A4 B4 G#4 E4 " +
                "A4 C5 D5 E5 F5 E5 D5 B4 G4 A4 B4 C5 B4 A4 G#4 F#4 G#4 A4 A4",
        ),
        Melody.parse(
            "Canon (Pachelbel)",
            "E5 D5 C5 B4 A4 G4 A4 B4 C5 B4 A4 G4 F4 E4 F4 G4 " +
                "E5 D5 C5 B4 A4 G4 A4 B4 C5 B4 A4 G4 F4 E4 F4 G4 C5 E5 G5 G5 F5 E5 E5 D5 C5 C5 B4 A4",
        ),
        Melody.parse(
            "Au matin (Grieg)",
            "E5 D5 B4 A4 F#4 A4 B4 D5 E5 D5 B4 A4 F#4 A4 B4 D5 " +
                "E5 D5 B4 A4 F#4 A4 B4 D5 E5 F#5 B5 A5 F#5 E5 D5 B4 A4 B4 D5 E5",
        ),
    )

    fun forLevel(level: Int): Melody = ALL[(level.coerceAtLeast(1) - 1) % ALL.size]
}

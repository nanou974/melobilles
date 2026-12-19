package fr.nanou974.melobilles.core

/** Instrument des plots : chaque thème a le sien. */
enum class Instrument(val render: (Double) -> ShortArray) {
    PIANO({ ToneSynth.piano(it) }),
    MARIMBA({ ToneSynth.marimba(it) }),
    MUSIC_BOX({ ToneSynth.musicBox(it) }),
    HANDPAN({ ToneSynth.handpan(it) }),
    HARP({ ToneSynth.harp(it) }),
}

/** Quel thème correspond à quel niveau : un nouveau thème tous les 5 niveaux, puis le cycle reprend. */
object ThemeSchedule {
    const val LEVELS_PER_THEME = 5

    fun index(level: Int, themeCount: Int): Int =
        ((level.coerceAtLeast(1) - 1) / LEVELS_PER_THEME) % themeCount

    /** Numéro du cycle (0 au premier tour, 1 au deuxième...) : servira aux variantes de couleur. */
    fun cycle(level: Int, themeCount: Int): Int =
        ((level.coerceAtLeast(1) - 1) / LEVELS_PER_THEME) / themeCount
}

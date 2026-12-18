package fr.nanou974.melobilles.platform

/** Vibrations du téléphone. Chaque plateforme fournit sa propre version. */
interface Haptics {
    /**
     * @param durationMs durée de la vibration en millisecondes
     * @param amplitude intensité de 1 à 255 (ignorée si l'appareil ne sait pas la régler)
     */
    fun vibrate(durationMs: Int, amplitude: Int)
}

/** Aucune vibration (bureau, tests). */
object NoHaptics : Haptics {
    override fun vibrate(durationMs: Int, amplitude: Int) = Unit
}

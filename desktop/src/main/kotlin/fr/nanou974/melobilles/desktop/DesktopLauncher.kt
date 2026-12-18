package fr.nanou974.melobilles.desktop

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration
import fr.nanou974.melobilles.MeloBillesGame

/** Lanceur bureau, pour développer et tester sans téléphone. Fenêtre au format portrait. */
fun main() {
    val config = Lwjgl3ApplicationConfiguration().apply {
        setTitle("MéloBilles")
        setWindowedMode(450, 800)
        useVsync(true)
        setForegroundFPS(60)
    }
    Lwjgl3Application(MeloBillesGame(), config)
}

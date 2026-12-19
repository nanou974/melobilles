package fr.nanou974.melobilles.desktop

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration
import fr.nanou974.melobilles.MeloBillesGame

/**
 * Lanceur bureau, pour développer et tester sans téléphone. Fenêtre au format portrait.
 * Option `--demo` : lâche des billes automatiquement (captures d'écran, mesures).
 */
fun main(args: Array<String>) {
    val config = Lwjgl3ApplicationConfiguration().apply {
        setTitle("MéloBilles")
        setWindowedMode(450, 800)
        useVsync(true)
        setForegroundFPS(60)
    }
    Lwjgl3Application(MeloBillesGame(
        demo = "--demo" in args,
        startTheme = args.firstOrNull { it.startsWith("--theme=") }?.substringAfter("=")?.toIntOrNull() ?: -1,
        startDark = "--dark" in args,
    ), config)
}

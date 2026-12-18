package fr.nanou974.melobilles.android

import android.os.Bundle
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import fr.nanou974.melobilles.MeloBillesGame

class AndroidLauncher : AndroidApplication() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val config = AndroidApplicationConfiguration().apply {
            useImmersiveMode = true
            useAccelerometer = false
            useCompass = false
            maxSimultaneousSounds = 24
        }
        initialize(MeloBillesGame(haptics = AndroidHaptics(this)), config)
    }
}

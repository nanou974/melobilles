package fr.nanou974.melobilles

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.glutils.ShapeRenderer

/**
 * Écran de départ (étape 0) : fond bleu nuit et une bille blanche qui tombe en boucle.
 * Sert uniquement à vérifier que le rendu fonctionne sur bureau et sur Android.
 */
class MeloBillesGame : ApplicationAdapter() {
    private lateinit var shapes: ShapeRenderer
    private lateinit var camera: OrthographicCamera
    private var ballY = WORLD_HEIGHT

    override fun create() {
        shapes = ShapeRenderer()
        camera = OrthographicCamera()
    }

    override fun resize(width: Int, height: Int) {
        val worldWidth = WORLD_HEIGHT * width / height
        camera.setToOrtho(false, worldWidth, WORLD_HEIGHT)
    }

    override fun render() {
        ballY -= Gdx.graphics.deltaTime * 6f
        if (ballY < -1f) ballY = WORLD_HEIGHT + 1f

        Gdx.gl.glClearColor(BACKGROUND.r, BACKGROUND.g, BACKGROUND.b, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        camera.update()
        shapes.projectionMatrix = camera.combined
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.color = Color.WHITE
        shapes.circle(camera.viewportWidth / 2f, ballY, 0.6f, 48)
        shapes.end()
    }

    override fun dispose() {
        shapes.dispose()
    }

    private companion object {
        const val WORLD_HEIGHT = 16f
        val BACKGROUND = Color.valueOf("1c2541")
    }
}

package fr.nanou974.melobilles.theme

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import fr.nanou974.melobilles.core.BoardLayout
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Les décors, dessinés par le code (aucune image) dans le repère du tableau (9 × 16, y vers le haut).
 * En mode sombre, toutes les couleurs du décor sont tirées vers la nuit.
 */
object Backdrops {
    private val NIGHT = Color.valueOf("060b16")
    private val tmp = Color()
    private val tmp2 = Color()

    private lateinit var s: ShapeRenderer
    private var dark = false
    private var time = 0f

    private fun col(hex: String, alpha: Float = 1f): Color {
        tmp.set(Color.valueOf(hex))
        if (dark) tmp.lerp(NIGHT, 0.62f)
        tmp.a = alpha
        return tmp
    }

    private fun col2(hex: String, alpha: Float = 1f): Color {
        tmp2.set(Color.valueOf(hex))
        if (dark) tmp2.lerp(NIGHT, 0.62f)
        tmp2.a = alpha
        return tmp2
    }

    private fun gradient(y0: Float, y1: Float, bottom: String, top: String) {
        val b = Color(col(bottom))
        val t = Color(col2(top))
        s.rect(0f, y0, W, y1 - y0, b, b, t, t)
    }

    private const val W = BoardLayout.WIDTH
    private const val H = BoardLayout.HEIGHT

    fun draw(shapes: ShapeRenderer, kind: BackdropKind, darkMode: Boolean, t: Float) {
        s = shapes
        dark = darkMode
        time = t
        when (kind) {
            BackdropKind.PAPER -> paper()
            BackdropKind.FOREST -> forest()
            BackdropKind.BEACH -> beach()
            BackdropKind.MOUNTAIN -> mountain()
        }
    }

    private fun paper() {
        if (dark) {
            s.color = Color.valueOf("1c2541")
            s.rect(0f, 0f, W, H)
        } else {
            s.color = Color.valueOf("f6f1e4")
            s.rect(0f, 0f, W, H)
            // lignes de cahier très discrètes
            s.color = Color(0.55f, 0.5f, 0.4f, 0.10f)
            var y = 1.2f
            while (y < H) {
                s.rect(0f, y, W, 0.02f)
                y += 0.8f
            }
        }
    }

    private fun forest() {
        gradient(0f, H, "7fa56a", "dff0c8")
        // lueur du soleil à travers le feuillage
        s.color = col("fff6c2", 0.35f)
        s.circle(6.8f, 14.2f, 2.4f, 40)
        s.color = col("fff6c2", 0.25f)
        s.circle(6.8f, 14.2f, 1.5f, 40)
        // arbres lointains, puis proches
        trees(listOf(0.8f, 2.6f, 4.3f, 6.0f, 7.9f), 0.55f, "93b77f", 0.4f, 0f)
        trees(listOf(0.2f, 1.7f, 3.6f, 5.2f, 7.1f, 8.6f), 0.9f, "4f7a3f", 0.8f, 1f)
        // sol
        gradient(0f, 1.2f, "2f4f2a", "4f7a3f")
        // lucioles
        for (i in 0 until 14) {
            val fx = (i * 1.37f + sin(time * 0.3f + i) * 0.6f).mod(W)
            val fy = 2f + (i * 2.17f).mod(11f) + sin(time * 0.5f + i * 2f) * 0.5f
            val glow = 0.35f + 0.35f * sin(time * 1.5f + i * 1.7f)
            s.color = col("fff3a0", glow.coerceIn(0.05f, 0.7f))
            s.circle(fx, fy, 0.09f, 10)
            s.color = col("fff3a0", glow * 0.25f)
            s.circle(fx, fy, 0.22f, 12)
        }
    }

    private fun trees(xs: List<Float>, trunkW: Float, hex: String, alpha: Float, sway: Float) {
        for ((i, x) in xs.withIndex()) {
            val wob = sin(time * 0.4f + i) * 0.04f * sway
            s.color = col(hex, alpha)
            s.rect(x - trunkW / 2f, 0f, trunkW, H * (0.55f + (i % 3) * 0.12f))
            // houppiers : amas de cercles en haut
            val top = H * (0.55f + (i % 3) * 0.12f)
            s.circle(x + wob, top, 1.1f + trunkW, 20)
            s.circle(x - 0.7f + wob, top - 0.4f, 0.85f + trunkW * 0.6f, 20)
            s.circle(x + 0.7f + wob, top - 0.45f, 0.8f + trunkW * 0.6f, 20)
        }
    }

    private fun beach() {
        val horizon = 9.2f
        gradient(horizon, H, "ffe3c4", "7fc9ec")
        // soleil
        s.color = col("fff1c2", 0.9f)
        s.circle(6.7f, 12.6f, 1.0f, 40)
        s.color = col("fff1c2", 0.25f)
        s.circle(6.7f, 12.6f, 1.7f, 40)
        // nuages
        for (i in 0 until 3) {
            val x = ((time * (0.12f + i * 0.04f)) + i * 3.4f).mod(W + 4f) - 2f
            val y = 13.4f - i * 1.1f
            s.color = col("ffffff", 0.75f)
            s.circle(x, y, 0.45f, 16); s.circle(x + 0.55f, y + 0.1f, 0.55f, 16); s.circle(x + 1.1f, y, 0.42f, 16)
        }
        // mouettes
        for (i in 0 until 2) {
            val x = ((time * 0.35f) + i * 4f).mod(W + 2f) - 1f
            val y = 11.2f + i * 0.9f + sin(time * 0.8f + i) * 0.2f
            val flap = sin(time * 4f + i) * 0.12f
            s.color = col("5a6b78")
            s.rectLine(x - 0.3f, y + flap, x, y, 0.05f)
            s.rectLine(x, y, x + 0.3f, y + flap, 0.05f)
        }
        // mer
        gradient(4.3f, horizon, "2c9bc4", "7fd0e4")
        for (i in 0 until 6) {
            val y = 4.6f + i * 0.75f
            val shift = sin(time * 0.7f + i) * 0.35f
            s.color = col("ffffff", 0.22f)
            var x = -1f + shift
            while (x < W) {
                s.rect(x, y + sin(x + time) * 0.04f, 0.8f, 0.05f)
                x += 1.6f
            }
        }
        // écume et sable
        s.color = col("ffffff", 0.55f)
        s.rect(0f, 4.15f + sin(time * 0.9f) * 0.12f, W, 0.16f)
        gradient(0f, 4.3f, "e6c98d", "f4e2b3")
        // coquillages : petits points
        s.color = col("f3a6b6", 0.8f)
        for (i in 0 until 5) s.circle(0.9f + i * 1.9f, 0.7f + (i % 2) * 1.2f, 0.07f, 8)
    }

    private fun mountain() {
        gradient(0f, H, "dcebf5", "6aa5d6")
        // soleil pâle
        s.color = col("fffbe8", 0.8f)
        s.circle(2.0f, 13.4f, 0.8f, 32)
        // montagnes lointaines puis proches
        peaks(floatArrayOf(-0.5f, 2.2f, 5.0f, 7.8f), floatArrayOf(10.2f, 11.8f, 10.8f, 11.4f), 3.6f, "9db8d1", "ffffff", 0.7f)
        mist(6.0f, 0.5f)
        peaks(floatArrayOf(0.8f, 4.2f, 7.4f), floatArrayOf(8.4f, 9.2f, 8.0f), 4.2f, "61798f", "f2f7fb", 0.9f)
        mist(3.2f, 0.8f)
        // sapins au pied
        for (i in 0 until 7) {
            val x = 0.6f + i * 1.3f
            val h = 1.1f + (i % 3) * 0.4f
            s.color = col("2f4f3a")
            s.triangle(x - 0.35f, 0f, x + 0.35f, 0f, x, h)
            s.triangle(x - 0.28f, h * 0.5f, x + 0.28f, h * 0.5f, x, h * 1.25f)
        }
        // aigle
        val ex = ((time * 0.3f)).mod(W + 2f) - 1f
        val ey = 12.3f + sin(time * 0.5f) * 0.4f
        s.color = col("2b2f36")
        s.rectLine(ex - 0.28f, ey - 0.05f + sin(time * 3f) * 0.05f, ex, ey, 0.05f)
        s.rectLine(ex, ey, ex + 0.28f, ey - 0.05f + sin(time * 3f) * 0.05f, 0.05f)
    }

    private fun peaks(xs: FloatArray, tops: FloatArray, halfBase: Float, rock: String, snow: String, alpha: Float) {
        for (i in xs.indices) {
            s.color = col(rock, alpha)
            s.triangle(xs[i] - halfBase, 0f, xs[i] + halfBase, 0f, xs[i], tops[i])
            // calotte neigeuse : sommet du triangle
            val k = 0.78f
            val sy = tops[i] * k
            val dx = halfBase * (1f - k)
            s.color = col(snow, alpha)
            s.triangle(xs[i] - dx, sy, xs[i] + dx, sy, xs[i], tops[i])
        }
    }

    private fun mist(y: Float, strength: Float) {
        for (i in 0 until 3) {
            val x = ((time * (0.15f + i * 0.05f)) + i * 3.5f).mod(W + 6f) - 3f
            s.color = col("ffffff", 0.22f * strength)
            s.ellipse(x - 2.2f, y + i * 0.35f, 4.4f, 0.8f)
        }
    }

    @Suppress("unused")
    private fun pulse(speed: Float) = abs(sin(time * speed * PI.toFloat()))
}

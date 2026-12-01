package dev.kevin.kevcloche.ui.scene

import androidx.compose.ui.graphics.Color
import dev.kevin.kevcloche.domain.model.Quarter
import dev.kevin.kevcloche.domain.model.Sky

/** Couleurs du décor et des objets de la photo (le décor reste pâle, les détails à lire sont francs). */
internal object SceneColors {
    val SkyDay = Color(0xFF9ED6F2)
    val SkyDayLow = Color(0xFFD7EEF8)
    val SkyNight = Color(0xFF1C2550)
    val SkyNightLow = Color(0xFF34407A)
    val SkyRain = Color(0xFF9AA4B0)
    val SkyRainNight = Color(0xFF2B3142)
    val Sun = Color(0xFFFFC83D)
    val Moon = Color(0xFFFFF2C8)
    val Star = Color(0xFFFFF7DD)
    val Cloud = Color(0xFFE6EAEE)
    val CloudDark = Color(0xFF6F7884)
    val Rain = Color(0xFF5B8FC9)
    val Outline = Color(0xFF3B2414)
    val Metal = Color(0xFFB8BEC4)
    val MetalDark = Color(0xFF6F767D)
    val Wood = Color(0xFF9A6236)
    val WoodDark = Color(0xFF6B3F1F)
    val Glass = Color(0xFFA9DDF2)
    val GlassDark = Color(0xFF2E3B4E)
    val Paper = Color(0xFFFFFCF5)
    val Gold = Color(0xFFF2B33D)
    val Red = Color(0xFFC8432C)
    val Green = Color(0xFF3D8B4A)
    val Tea = Color(0xFFB5651D)
}

/** Le décor d'un quartier : façades, sol et leurs détails, sans rien qui compte pour l'enquête. */
private class QuarterLook(
    val walls: List<Color>,
    val trim: Color,
    val ground: Color,
    val groundLine: Color,
)

private fun look(quarter: Quarter): QuarterLook =
    when (quarter) {
        Quarter.MARCHE ->
            QuarterLook(
                walls = listOf(Color(0xFFE9B97A), Color(0xFFD98F5B), Color(0xFFEFD2A0)),
                trim = Color(0xFFB5602F),
                ground = Color(0xFFD9A066),
                groundLine = Color(0xFFC48650),
            )
        Quarter.CARREFOUR ->
            QuarterLook(
                walls = listOf(Color(0xFFE5DCCB), Color(0xFFB9D3CF), Color(0xFFF0C987)),
                trim = Color(0xFF7D8A8C),
                ground = Color(0xFF9A9A96),
                groundLine = Color(0xFFF4F1E8),
            )
        Quarter.MARIAGE ->
            QuarterLook(
                walls = listOf(Color(0xFFF5D6DC), Color(0xFFF7E7C4), Color(0xFFE6C9E8)),
                trim = Color(0xFFC0587A),
                ground = Color(0xFFEBD9BE),
                groundLine = Color(0xFFD7BF99),
            )
        Quarter.ECOLE ->
            QuarterLook(
                walls = listOf(Color(0xFFF3D46B), Color(0xFFF3D46B), Color(0xFFE7C24E)),
                trim = Color(0xFF3D7A3A),
                ground = Color(0xFFE2BE85),
                groundLine = Color(0xFFCCA46A),
            )
        Quarter.PORT ->
            QuarterLook(
                walls = listOf(Color(0xFFD5E8F2), Color(0xFFF2F2EC), Color(0xFF9CC7DD)),
                trim = Color(0xFF2F6FA8),
                ground = Color(0xFFE8D3A8),
                groundLine = Color(0xFF7FB3D5),
            )
        Quarter.NUIT ->
            QuarterLook(
                walls = listOf(Color(0xFFD9A87A), Color(0xFFB88A9E), Color(0xFFC9B48A)),
                trim = Color(0xFF8C4A2F),
                ground = Color(0xFFC79866),
                groundLine = Color(0xFFAF7F55),
            )
    }

/** Le ciel : il dit à la fois le moment (jour, nuit) et le temps (sec, pluie). */
internal fun Pen.drawSky(sky: Sky) {
    val top =
        when {
            sky.rain && sky.night -> SceneColors.SkyRainNight
            sky.rain -> SceneColors.SkyRain
            sky.night -> SceneColors.SkyNight
            else -> SceneColors.SkyDay
        }
    val low =
        if (sky.night) {
            SceneColors.SkyNightLow
        } else if (sky.rain) {
            SceneColors.Cloud
        } else {
            SceneColors.SkyDayLow
        }
    rect(top, 0f, 0f, 100f, 12f)
    rect(low, 0f, 12f, 100f, 8f)
    if (sky.night) {
        listOf(8f to 4f, 22f to 9f, 37f to 3f, 55f to 7f, 64f to 2.5f, 92f to 10f).forEach { (x, y) ->
            if (!sky.rain || x < 30f) circle(SceneColors.Star, x, y, 0.7f)
        }
        circle(SceneColors.Moon, 80f, 7f, 4.5f)
        circle(if (sky.rain) SceneColors.SkyRainNight else SceneColors.SkyNight, 82.2f, 5.6f, 3.8f)
    } else if (!sky.rain) {
        for (i in 0 until RAYS) {
            val a = i * 2 * kotlin.math.PI.toFloat() / RAYS
            val dx = kotlin.math.cos(a)
            val dy = kotlin.math.sin(a)
            line(SceneColors.Sun, 82f + 6f * dx, 8f + 6f * dy, 82f + 8f * dx, 8f + 8f * dy, 0.9f)
        }
        circle(SceneColors.Sun, 82f, 8f, 4.5f)
        cloud(SceneColors.Cloud, 24f, 7f, 1f)
    }
    if (sky.rain) {
        cloud(SceneColors.CloudDark, 20f, 6f, 1.2f)
        cloud(SceneColors.CloudDark, 58f, 5f, 1.4f)
        for (x in 6..96 step 7) line(SceneColors.Rain, x.toFloat(), 11f, x - 1.5f, 16f, 0.7f)
    }
}

private fun Pen.cloud(
    c: Color,
    x: Float,
    y: Float,
    s: Float,
) {
    oval(c, x, y + 1f * s, 16f * s, 5f * s)
    circle(c, x - 3f * s, y, 3f * s)
    circle(c, x + 2.5f * s, y - 1f * s, 3.8f * s)
}

/** Façades (bande du milieu) et sol (bas de la photo) du quartier. Ce [Pen] assombrit la nuit. */
internal fun Pen.drawBackdrop(quarter: Quarter) {
    val q = look(quarter)
    // Façades : quatre maisons côte à côte, de hauteurs un peu différentes.
    val heights = listOf(21f, 19f, 22f, 20f)
    for (i in 0 until FACADES) {
        val left = i * 25f
        val top = 48f - heights[i]
        rect(q.walls[i % q.walls.size], left, top, 25f, heights[i])
        rect(q.trim, left, top, 25f, 1.6f)
        line(q.trim.copy(alpha = 0.35f), left, top, left, 48f, 0.5f)
    }
    rect(q.trim, 0f, 46.5f, 100f, 1.5f)
    // Sol.
    rect(q.ground, 0f, 48f, 100f, 52f)
    when (quarter) {
        Quarter.CARREFOUR -> for (x in 4..96 step 12) rect(q.groundLine, x.toFloat(), 74.5f, 6f, 2f)
        Quarter.PORT -> {
            rect(q.groundLine, 0f, 48f, 100f, 2.5f)
            for (x in 0..100 step 10) curve(SceneColors.Paper, x.toFloat(), 49f, x + 2.5f, 48f, x + 5f, 49f, 0.4f)
        }
        Quarter.MARIAGE -> {
            for (x in 0..100 step 8) poly(if (x % 16 == 0) q.trim else SceneColors.Gold, x.toFloat(), 26f, x + 4f, 30f, x + 8f, 26f)
            line(q.trim, 0f, 26f, 100f, 26f, 0.4f)
        }
        Quarter.ECOLE -> rect(q.trim, 0f, 43f, 100f, 1.2f)
        else -> for (x in 0..100 step 9) line(q.groundLine, x.toFloat(), 50f + (x % 3) * 9f, x + 3f, 51f + (x % 3) * 9f, 0.6f)
    }
}

private const val FACADES = 4
private const val RAYS = 8

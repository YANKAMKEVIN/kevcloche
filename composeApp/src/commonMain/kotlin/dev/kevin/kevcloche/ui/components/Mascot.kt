package dev.kevin.kevcloche.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import dev.kevin.kevcloche.ui.theme.ClocheColors

/** Humeurs de Zaïna, l'inspectrice mangouste. */
enum class Mood { HAPPY, CHEER, PROUD, SAD, THINK }

/**
 * Zaïna, l'inspectrice mangouste : museau pointu, masque sombre autour des yeux, chapeau à bord et
 * loupe à la patte. Dessinée en code, elle reste nette à toutes les tailles et change de pose selon
 * l'humeur : contente, ravie, fière, déçue ou pensive (la loupe devant l'œil).
 */
@Composable
fun Mascot(
    mood: Mood,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.clearAndSetSemantics {}) { MascotPainter(this, mood).draw() }
}

private class MascotPainter(
    private val scope: DrawScope,
    private val mood: Mood,
) {
    private val u = scope.size.minDimension / UNITS
    private val left = (scope.size.width - UNITS * u) / 2
    private val top = (scope.size.height - UNITS * u) / 2

    private fun at(
        x: Float,
        y: Float,
    ) = Offset(left + x * u, top + y * u)

    private fun oval(
        color: Color,
        cx: Float,
        cy: Float,
        w: Float,
        h: Float,
    ) = scope.drawOval(color, at(cx - w / 2, cy - h / 2), Size(w * u, h * u))

    private fun line(
        color: Color,
        a: Offset,
        b: Offset,
        width: Float,
    ) = scope.drawLine(color, a, b, width * u, StrokeCap.Round)

    private fun curve(
        x0: Float,
        y0: Float,
        cx: Float,
        cy: Float,
        x1: Float,
        y1: Float,
    ): Path =
        Path().apply {
            moveTo(left + x0 * u, top + y0 * u)
            quadraticTo(left + cx * u, top + cy * u, left + x1 * u, top + y1 * u)
        }

    fun draw() {
        oval(ClocheColors.Shadow, 50f, 93f, 64f, 8f)
        tail()
        coat()
        ears()
        head()
        eyes()
        mouth()
        hat()
        loupe()
    }

    private fun tail() {
        val path = curve(66f, 86f, 92f, 82f, 88f, 52f)
        scope.drawPath(path, MascotColors.Fur, style = Stroke(9f * u, cap = StrokeCap.Round))
        oval(MascotColors.FurDark, 88f, 51f, 9f, 10f)
    }

    private fun coat() {
        scope.drawRoundRect(MascotColors.CoatDark, at(26f, 60f), Size(48 * u, 33 * u), CornerRadius(14 * u))
        scope.drawRoundRect(MascotColors.Coat, at(28f, 62f), Size(44 * u, 29 * u), CornerRadius(12 * u))
        // Revers du manteau et col de fourrure.
        line(MascotColors.CoatDark, at(50f, 63f), at(42f, 78f), 2.2f)
        line(MascotColors.CoatDark, at(50f, 63f), at(58f, 78f), 2.2f)
        oval(MascotColors.Muzzle, 50f, 63f, 16f, 7f)
        oval(MascotColors.Button, 50f, 82f, 3.4f, 3.4f)
    }

    private fun ears() {
        val drop = if (mood == Mood.SAD) 6f else 0f
        for (x in listOf(27f, 73f)) {
            val side = if (x < 50f) -drop / 2 else drop / 2
            oval(MascotColors.FurDark, x + side, 35f + drop, 13f, 11f)
            oval(MascotColors.EarInside, x + side, 35.5f + drop, 6.5f, 5.5f)
        }
    }

    private fun head() {
        oval(MascotColors.FurDark, 50f, 43f, 48f, 40f)
        oval(MascotColors.Fur, 50f, 43f, 45f, 37f)
        oval(MascotColors.Muzzle, 50f, 52f, 26f, 17f)
        // Le masque sombre de la mangouste autour des yeux.
        oval(MascotColors.FurDark, 39f, 40f, 15f, 12f)
        oval(MascotColors.FurDark, 61f, 40f, 15f, 12f)
        oval(ClocheColors.Ink, 50f, 47.5f, 8f, 5.5f)
        oval(ClocheColors.White.copy(alpha = 0.5f), 48.6f, 46.6f, 2.4f, 1.4f)
    }

    private fun eyes() {
        for ((i, x) in listOf(39f, 61f).withIndex()) {
            when {
                mood == Mood.CHEER -> scope.drawPath(curve(x - 4f, 41f, x, 35f, x + 4f, 41f), ClocheColors.Ink, style = stroke(2.4f))
                else -> {
                    val big = mood == Mood.THINK && i == 1
                    val r = if (big) 6.5f else 5f
                    oval(ClocheColors.White, x, 40f, r * 2, r * 2)
                    val look = if (mood == Mood.SAD) 1.2f else 0f
                    oval(ClocheColors.Ink, x, 40.5f + look, r * 1.1f, r * 1.1f)
                    oval(ClocheColors.White, x - 1.2f, 39f + look, 1.6f, 1.6f)
                    // Paupières mi-closes de la fierté.
                    if (mood == Mood.PROUD) scope.drawRect(MascotColors.FurDark, at(x - r, 40f - r - 0.5f), Size(r * 2 * u, r * u))
                }
            }
        }
        when (mood) {
            Mood.SAD -> {
                line(ClocheColors.Ink, at(33f, 33f), at(43f, 31f), 1.8f)
                line(ClocheColors.Ink, at(67f, 33f), at(57f, 31f), 1.8f)
            }
            Mood.THINK -> line(ClocheColors.Ink, at(33f, 32f), at(43f, 33.5f), 1.8f)
            else -> Unit
        }
    }

    private fun mouth() {
        val ink = ClocheColors.Ink
        when (mood) {
            Mood.HAPPY -> scope.drawPath(curve(45f, 53f, 50f, 58f, 55f, 53f), ink, style = stroke(1.8f))
            Mood.CHEER -> {
                val open = curve(44f, 52.5f, 50f, 62f, 56f, 52.5f).apply { close() }
                scope.drawPath(open, ink)
                oval(MascotColors.Tongue, 50f, 57f, 5.5f, 3f)
            }
            Mood.PROUD -> scope.drawPath(curve(45f, 54f, 51f, 57f, 56f, 52f), ink, style = stroke(1.8f))
            Mood.SAD -> scope.drawPath(curve(45f, 57f, 50f, 52.5f, 55f, 57f), ink, style = stroke(1.8f))
            Mood.THINK -> line(ink, at(46f, 55f), at(53f, 54f), 1.8f)
        }
    }

    private fun hat() {
        oval(MascotColors.HatDark, 50f, 25f, 50f, 9f)
        scope.drawRoundRect(MascotColors.Hat, at(35f, 9f), Size(30 * u, 17 * u), CornerRadius(7 * u))
        scope.drawRect(MascotColors.Band, at(35f, 19f), Size(30 * u, 4 * u))
        oval(MascotColors.Hat, 50f, 24f, 46f, 6f)
    }

    private fun loupe() {
        val (cx, cy, r) =
            when (mood) {
                Mood.THINK -> Triple(61f, 40f, 9.5f)
                Mood.CHEER -> Triple(82f, 30f, 8f)
                Mood.PROUD -> Triple(80f, 48f, 8f)
                Mood.HAPPY, Mood.SAD -> Triple(78f, 70f, 7f)
            }
        val handle = at(cx - r * 0.75f, cy + r * 1.9f)
        line(MascotColors.HatDark, at(cx - r * 0.6f, cy + r * 0.8f), handle, 3.4f)
        oval(MascotColors.Fur, (handle.x - left) / u, (handle.y - top) / u + 1f, 7f, 6f)
        if (mood != Mood.THINK) oval(ClocheColors.White.copy(alpha = 0.45f), cx, cy, r * 2, r * 2)
        scope.drawCircle(ClocheColors.GoldDeep, r * u, at(cx, cy), style = stroke(2.6f))
    }

    private fun stroke(width: Float) = Stroke(width * u, cap = StrokeCap.Round)
}

private object MascotColors {
    val Fur = Color(0xFFB98F5F)
    val FurDark = Color(0xFF7D5A39)
    val Muzzle = Color(0xFFF0DDBC)
    val EarInside = Color(0xFFD9A08A)
    val Coat = Color(0xFFD9B77A)
    val CoatDark = Color(0xFFA9864B)
    val Button = Color(0xFF6B4A2B)
    val Hat = Color(0xFF8C3B2E)
    val HatDark = Color(0xFF5E241B)
    val Band = Color(0xFFF2B33D)
    val Tongue = Color(0xFFE57B6B)
}

private const val UNITS = 100f

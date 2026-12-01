package dev.kevin.kevcloche.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import dev.kevin.kevcloche.ui.theme.ClocheColors

/** Humeurs de Jaco, le perroquet gris moqueur. */
enum class Mood { HAPPY, CHEER, PROUD, SAD, THINK, MOCK }

/**
 * Jaco, le perroquet gris du Gabon : plumage gris en écailles, masque blanc autour de l'œil, gros bec
 * noir crochu et queue rouge vif. Dessiné en code, il reste net à toutes les tailles et change de pose
 * selon l'humeur : content, ravi (ailes levées), fier, déçu, pensif, ou moqueur (bec ouvert, œil plissé).
 */
@Composable
fun Mascot(
    mood: Mood,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.clearAndSetSemantics {}) { ParrotPainter(this, mood).draw() }
}

private class ParrotPainter(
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
        x0: Float,
        y0: Float,
        x1: Float,
        y1: Float,
        width: Float,
    ) = scope.drawLine(color, at(x0, y0), at(x1, y1), width * u, StrokeCap.Round)

    private fun shape(
        color: Color,
        vararg xy: Float,
    ) {
        val path = Path()
        path.moveTo(left + xy[0] * u, top + xy[1] * u)
        for (k in 2 until xy.size step 2) path.lineTo(left + xy[k] * u, top + xy[k + 1] * u)
        path.close()
        scope.drawPath(path, color)
    }

    private fun arcPath(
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

    /** Penche la tête : pensif à gauche, moqueur à droite. */
    private val tilt =
        when (mood) {
            Mood.THINK -> -3f
            Mood.MOCK -> 3f
            else -> 0f
        }

    fun draw() {
        oval(ClocheColors.Shadow, 50f, 95f, 52f, 6f)
        perch()
        tail()
        body()
        wings()
        head()
        eye()
        beak()
    }

    private fun perch() {
        line(Colors.WoodDark, 18f, 88f, 82f, 88f, 5.4f)
        line(Colors.Wood, 18f, 87.4f, 82f, 87.4f, 3.4f)
        for (x in listOf(43f, 57f)) {
            line(ClocheColors.Ink, x, 82f, x - 2.4f, 88f, 2f)
            line(ClocheColors.Ink, x, 82f, x + 2.4f, 88f, 2f)
        }
    }

    private fun tail() {
        shape(ClocheColors.Ink, 40f, 76f, 60f, 76f, 58f, 97f, 42f, 97f)
        shape(Colors.Tail, 42f, 77f, 58f, 77f, 56.4f, 95.6f, 43.6f, 95.6f)
        line(Colors.TailDark, 50f, 80f, 50f, 94f, 1f)
    }

    private fun body() {
        oval(ClocheColors.Ink, 50f, 62f, 39f, 44f)
        oval(Colors.Grey, 50f, 62f, 36f, 41f)
        oval(Colors.Belly, 50f, 67f, 22f, 28f)
        // Les écailles du plumage, en petits arcs.
        for (row in 0..2) {
            val y = 58f + row * 7f
            for (k in -1..1) {
                val x = 50f + k * 6f + (row % 2) * 3f
                scope.drawPath(arcPath(x - 3f, y, x, y + 3f, x + 3f, y), Colors.GreyDark, style = stroke(0.9f))
            }
        }
    }

    private fun wings() {
        val lift =
            when (mood) {
                Mood.CHEER -> 1
                Mood.PROUD -> 0
                else -> -1
            }
        for (side in listOf(-1f, 1f)) {
            val x = 50f + side * 17f
            if (lift > 0) {
                // Ailes levées de joie.
                shape(ClocheColors.Ink, x - side * 3f, 58f, x + side * 15f, 36f, x + side * 12f, 62f)
                shape(Colors.GreyDark, x - side * 1.6f, 58f, x + side * 13f, 39.4f, x + side * 10.6f, 60.6f)
            } else {
                val drop = if (mood == Mood.SAD) 4f else 0f
                oval(ClocheColors.Ink, x, 64f + drop, 13f, 28f)
                oval(Colors.GreyDark, x, 64f + drop, 10.6f, 25.6f)
                line(Colors.Grey, x, 55f + drop, x, 74f + drop, 1f)
            }
        }
        if (mood == Mood.PROUD) {
            // Fier : une aile sur le ventre, comme une révérence.
            oval(ClocheColors.Ink, 50f, 66f, 18f, 9f)
            oval(Colors.GreyDark, 50f, 66f, 15.6f, 6.6f)
        }
    }

    private fun head() {
        val cx = 50f + tilt
        oval(ClocheColors.Ink, cx, 31f, 36f, 34f)
        oval(Colors.Grey, cx, 31f, 33f, 31f)
        oval(Colors.GreyLight, cx, 24f, 22f, 11f)
        // Le masque blanc autour de l'œil, signature du gris du Gabon.
        oval(Colors.Mask, cx + 4f, 31f, 17f, 15f)
    }

    private fun eye() {
        val x = 54f + tilt
        val y = 30.5f
        when (mood) {
            Mood.CHEER ->
                scope.drawPath(
                    arcPath(x - 3.4f, y + 1.4f, x, y - 3.6f, x + 3.4f, y + 1.4f),
                    ClocheColors.Ink,
                    style = stroke(2.2f),
                )
            Mood.MOCK -> {
                // Œil plissé, sourcil haussé : il se moque gentiment.
                line(ClocheColors.Ink, x - 3.4f, y, x + 3.4f, y + 0.6f, 2.2f)
                line(ClocheColors.Ink, x - 3.6f, y - 5.4f, x + 3.2f, y - 7.4f, 1.8f)
            }
            else -> {
                oval(ClocheColors.Ink, x, y, 8.4f, 8.4f)
                oval(Colors.Iris, x, y, 6.6f, 6.6f)
                val look =
                    if (mood == Mood.THINK) {
                        -1f
                    } else if (mood == Mood.SAD) {
                        0.8f
                    } else {
                        0f
                    }
                oval(ClocheColors.Ink, x + look * 0.6f, y + look, 3.4f, 3.4f)
                oval(ClocheColors.White, x - 0.8f, y - 1.2f, 1.4f, 1.4f)
                if (mood == Mood.PROUD) scope.drawRect(Colors.Mask, at(x - 4.4f, y - 4.6f), Size(8.8f * u, 4f * u))
                if (mood == Mood.SAD) line(ClocheColors.Ink, x - 4f, y - 6.4f, x + 3.4f, y - 4.6f, 1.6f)
                if (mood == Mood.THINK) line(ClocheColors.Ink, x - 3.6f, y - 5.4f, x + 3.6f, y - 5.4f, 1.6f)
            }
        }
    }

    private fun beak() {
        val x = 62f + tilt
        val open =
            when (mood) {
                Mood.CHEER, Mood.MOCK -> 4f
                Mood.HAPPY -> 1.2f
                else -> 0f
            }
        // Bec inférieur, qui s'ouvre selon l'humeur, puis le gros bec supérieur crochu par-dessus.
        shape(ClocheColors.Ink, x - 2.2f, 37f, x + 6.4f, 37.6f + open * 0.4f, x + 3.6f, 43.4f + open, x - 1.6f, 42.4f + open)
        shape(Colors.Beak, x - 1f, 38f, x + 5f, 38.4f + open * 0.4f, x + 3f, 42.2f + open, x - 0.8f, 41.4f + open)
        if (open > 0f) oval(Colors.Tongue, x + 1.6f, 39f + open * 0.5f, 3.6f, 1.6f + open * 0.3f)
        shape(
            ClocheColors.Ink,
            x - 3f,
            28f,
            x + 5f,
            27.4f,
            x + 10.4f,
            31f,
            x + 11.4f,
            37.4f,
            x + 9f,
            44f,
            x + 7.2f,
            38.6f,
            x + 3f,
            37.6f,
            x - 2.6f,
            38.4f,
        )
        shape(
            Colors.Beak,
            x - 1.6f,
            29.4f,
            x + 4.8f,
            28.9f,
            x + 9.2f,
            31.8f,
            x + 10f,
            37.2f,
            x + 9f,
            41.4f,
            x + 6.6f,
            37.4f,
            x + 2.6f,
            36.4f,
            x - 1.4f,
            37f,
        )
        line(Colors.BeakLight, x + 1.4f, 30.6f, x + 6.6f, 31.2f, 1f)
        oval(Colors.GreyLight, x - 2.4f, 31f, 2.6f, 2.2f)
    }

    private fun stroke(width: Float) = Stroke(width * u, cap = StrokeCap.Round)
}

private object Colors {
    val Grey = Color(0xFF9FA3A6)
    val GreyDark = Color(0xFF73787C)
    val GreyLight = Color(0xFFC4C7C9)
    val Belly = Color(0xFFB3B6B8)
    val Mask = Color(0xFFF2F0EA)
    val Iris = Color(0xFFF3E9A8)
    val Beak = Color(0xFF3D3836)
    val BeakLight = Color(0xFF6A6360)
    val Tongue = Color(0xFF8A4D4A)
    val Tail = Color(0xFFD2322B)
    val TailDark = Color(0xFF9C1F1A)
    val Wood = Color(0xFFA9773F)
    val WoodDark = Color(0xFF6F4A24)
}

private const val UNITS = 100f

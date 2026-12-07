package dev.kevin.kevcloche.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.clearAndSetSemantics
import dev.kevin.kevcloche.ui.theme.ClocheColors
import dev.kevin.kevcloche.ui.theme.Dimens

/** Où tombe le centre du verre dans le curseur (en part de sa taille) : c'est lui qui vise. */
object LoupeCursorLens {
    const val X = 0.4f
    const val Y = 0.4f
}

/**
 * Le curseur des leçons : la loupe de la rubrique jeux, posée sur ce qu'il faut toucher. Le verre est
 * clair (on voit l'élément au travers), cerclé d'encre noire sur sa plaque bleue décalée.
 */
@Composable
fun LoupeCursor(modifier: Modifier = Modifier) {
    Canvas(modifier.clearAndSetSemantics {}) {
        val shift = Dimens.plateRest.toPx() * 2
        translate(shift, shift) { loupe(ClocheColors.PressBlue, lens = false) }
        loupe(ClocheColors.PressBlack, lens = true)
    }
}

private fun DrawScope.loupe(
    ink: Color,
    lens: Boolean,
) {
    val s = size.minDimension
    val c = Offset(s * LoupeCursorLens.X, s * LoupeCursorLens.Y)
    val r = s * RADIUS
    if (lens) drawCircle(ClocheColors.Newsprint.copy(alpha = GLASS), r, c)
    drawCircle(ink, r, c, style = Stroke(s * RIM))
    val d = r * DIAGONAL
    drawLine(ink, c + Offset(d, d), Offset(s * HANDLE_END, s * HANDLE_END), s * RIM * 2, StrokeCap.Round)
}

private const val RADIUS = 0.3f
private const val RIM = 0.07f
private const val GLASS = 0.3f
private const val DIAGONAL = 0.7071f
private const val HANDLE_END = 0.92f

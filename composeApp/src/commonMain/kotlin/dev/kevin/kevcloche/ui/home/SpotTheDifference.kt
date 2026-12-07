package dev.kevin.kevcloche.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import dev.kevin.kevcloche.resources.Res
import dev.kevin.kevcloche.resources.home_games
import dev.kevin.kevcloche.ui.components.Press
import dev.kevin.kevcloche.ui.theme.ClocheColors
import dev.kevin.kevcloche.ui.theme.ClocheTheme
import dev.kevin.kevcloche.ui.theme.Dimens
import dev.kevin.kevcloche.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * La rubrique jeux de la page : « Le jeu des erreurs », deux vignettes imprimées en rouge et bleu
 * légèrement décalés. À droite, le battant de la cloche est sorti sur la poutre (impossible !) et la
 * loupe, en curseur, est posée dessus. [elapsed] est l'horloge de l'ouverture ([Press]) : les plaques
 * se recalent, puis les deux cloches tintent une fois. Purement décoratif : rien à toucher ici.
 */
@Composable
fun SpotTheDifference(
    elapsed: () -> Float,
    vignette: Dp,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .width(IntrinsicSize.Max)
            .background(ClocheColors.Newsprint)
            .border(Dimens.frame, ClocheColors.PressBlack)
            .testTag("jeu-des-erreurs"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().background(ClocheColors.PressBlack).padding(horizontal = Spacing.s, vertical = Spacing.xxs)) {
            Text(stringResource(Res.string.home_games).uppercase(), style = ClocheTheme.type.kicker.copy(color = ClocheColors.Newsprint))
        }
        Row(
            Modifier.padding(Spacing.s),
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Vignette(odd = false, elapsed = elapsed, size = vignette)
            Vignette(odd = true, elapsed = elapsed, size = vignette)
        }
    }
}

@Composable
private fun Vignette(
    odd: Boolean,
    elapsed: () -> Float,
    size: Dp,
) {
    Canvas(Modifier.size(size).clearAndSetSemantics {}) {
        val t = elapsed()
        val shift = Press.plateShift(t).toPx()
        val swing = Press.bellDegrees(t)
        val s = this.size.minDimension
        val line = Dimens.rule.toPx()
        drawRect(ClocheColors.PressBlack, Offset(line / 2, line / 2), Size(s - line, s - line), style = Stroke(line))
        translate(shift, shift) { bluePlate(s, swing) }
        redPlate(s, swing, odd)
        if (odd) loupe(s)
    }
}

/** Point d'attache de la cloche sous sa poutre. */
private fun pivot(s: Float) = Offset(s * PIVOT_X, s * PIVOT_Y)

private fun bellPath(s: Float): Path {
    val p = pivot(s)
    return Path().apply {
        moveTo(p.x - s * BELL_HALF, p.y + s * BELL_LIP)
        quadraticTo(p.x - s * BELL_HALF, p.y + s * BELL_TOP, p.x, p.y + s * BELL_TOP)
        quadraticTo(p.x + s * BELL_HALF, p.y + s * BELL_TOP, p.x + s * BELL_HALF, p.y + s * BELL_LIP)
        lineTo(p.x + s * FLARE, p.y + s * BELL_FOOT)
        lineTo(p.x - s * FLARE, p.y + s * BELL_FOOT)
        close()
    }
}

/** La plaque bleue : les aplats (soleil, sol, corps de la cloche). */
private fun DrawScope.bluePlate(
    s: Float,
    swing: Float,
) {
    drawCircle(ClocheColors.PressBlue, s * SUN_R, Offset(s * SUN_X, s * SUN_Y))
    drawRect(ClocheColors.PressBlue, Offset(s * MARGIN, s * GROUND), Size(s * (1 - MARGIN * 2), s * GROUND_H))
    rotate(swing, pivot(s)) { drawPath(bellPath(s), ClocheColors.PressBlue) }
}

/** La plaque rouge : les traits (poutre, rayons, contour de la cloche, battant). */
private fun DrawScope.redPlate(
    s: Float,
    swing: Float,
    odd: Boolean,
) {
    val w = s * STROKE
    val p = pivot(s)
    drawLine(ClocheColors.PressRed, Offset(s * BEAM_FROM, p.y), Offset(s * BEAM_TO, p.y), w * 1.5f, StrokeCap.Round)
    val sun = Offset(s * SUN_X, s * SUN_Y)
    repeat(RAYS) { k ->
        val a = k * 2 * PI / RAYS
        val ray = Offset(cos(a).toFloat(), sin(a).toFloat())
        drawLine(ClocheColors.PressRed, sun + ray * (s * RAY_FROM), sun + ray * (s * RAY_TO), w, StrokeCap.Round)
    }
    rotate(swing, p) {
        drawLine(ClocheColors.PressRed, p, Offset(p.x, p.y + s * BELL_TOP), w, StrokeCap.Round)
        drawPath(bellPath(s), ClocheColors.PressRed, style = Stroke(w))
        if (!odd) drawCircle(ClocheColors.PressRed, s * CLAPPER, Offset(p.x, p.y + s * CLAPPER_Y))
    }
    // L'erreur : le battant est sorti de la cloche et trône sur la poutre.
    if (odd) drawCircle(ClocheColors.PressRed, s * CLAPPER, oddClapper(s))
}

private fun oddClapper(s: Float) = Offset(s * PIVOT_X, s * PIVOT_Y - s * CLAPPER * 1.6f)

/** La loupe, en curseur, posée sur l'erreur (encre noire, à sa place : la plaque de trait). */
private fun DrawScope.loupe(s: Float) {
    val c = oddClapper(s)
    val r = s * LOUPE_R
    drawCircle(ClocheColors.Newsprint.copy(alpha = LENS), r, c)
    drawCircle(ClocheColors.PressBlack, r, c, style = Stroke(s * LOUPE_RIM))
    val d = r * DIAGONAL
    drawLine(ClocheColors.PressBlack, c + Offset(d, d), c + Offset(d + s * HANDLE, d + s * HANDLE), s * LOUPE_RIM * 2, StrokeCap.Round)
}

private const val PIVOT_X = 0.6f
private const val PIVOT_Y = 0.24f
private const val BELL_HALF = 0.17f
private const val BELL_TOP = 0.08f
private const val BELL_LIP = 0.42f
private const val BELL_FOOT = 0.48f
private const val FLARE = 0.23f
private const val CLAPPER = 0.05f
private const val CLAPPER_Y = 0.55f
private const val SUN_X = 0.22f
private const val SUN_Y = 0.24f
private const val SUN_R = 0.09f
private const val RAYS = 8
private const val RAY_FROM = 0.12f
private const val RAY_TO = 0.17f
private const val MARGIN = 0.08f
private const val GROUND = 0.8f
private const val GROUND_H = 0.1f
private const val STROKE = 0.025f
private const val BEAM_FROM = 0.36f
private const val BEAM_TO = 0.86f
private const val LOUPE_R = 0.15f
private const val LOUPE_RIM = 0.03f
private const val LENS = 0.35f
private const val DIAGONAL = 0.7071f
private const val HANDLE = 0.14f

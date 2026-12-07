package dev.kevin.kevcloche.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp
import dev.kevin.kevcloche.ui.theme.ClocheColors
import dev.kevin.kevcloche.ui.theme.ClocheTheme
import dev.kevin.kevcloche.ui.theme.Dimens
import dev.kevin.kevcloche.ui.theme.Spacing

/**
 * Les trois rangs de bouton : l'action (coupon cerclé de rouge, un seul par écran), le secondaire
 * (coupon en pointillés), le discret (un renvoi souligné, posé sur le voile).
 */
enum class ButtonStyle { PRIMARY, SECONDARY, GHOST }

/**
 * Le coupon à découper de la rubrique jeux : un rectangle bordé de pointillés, avec ses ciseaux sur le
 * trait de coupe. Le coupon d'action est cerclé d'un épais cadre rouge, sa plaque bleue légèrement
 * décalée dessous (le repérage de la bichromie) ; le texte reste à l'encre noire sur le papier, pour
 * être lu sans effort (le rouge ne porte jamais de texte). [mention] s'imprime sous le
 * verbe, plus petit (« Scène 12 »). Il s'enfonce sous le doigt, joue le son d'interface et un effleurement.
 */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ButtonStyle = ButtonStyle.SECONDARY,
    enabled: Boolean = true,
    small: Boolean = false,
    mention: String? = null,
) {
    val feedback = LocalUiFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) PRESSED_SCALE else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
    val height = if (small) Dimens.buttonHeightSmall else Dimens.buttonHeight
    val ink =
        when (style) {
            ButtonStyle.PRIMARY, ButtonStyle.SECONDARY -> ClocheColors.PressBlack
            ButtonStyle.GHOST -> ClocheColors.Newsprint
        }
    Box(
        modifier =
            modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.alpha(if (enabled) 1f else DISABLED_ALPHA)
                .clickable(interactionSource = interaction, indication = null, enabled = enabled, role = Role.Button) {
                    feedback()
                    onClick()
                }.drawBehind { if (style != ButtonStyle.GHOST) coupon(style == ButtonStyle.PRIMARY) }
                .defaultMinSize(minHeight = height),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.padding(horizontal = Spacing.xl, vertical = Spacing.xs + Dimens.couponInset + Dimens.couponBand),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val type = ClocheTheme.type.button
            Text(
                text,
                style =
                    type.copy(
                        color = ink,
                        fontSize = if (small) SMALL_SIZE.sp else type.fontSize,
                        textDecoration = if (style == ButtonStyle.GHOST) TextDecoration.Underline else null,
                    ),
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
            if (mention != null) {
                Text(mention, style = ClocheTheme.type.label.copy(color = ink), textAlign = TextAlign.Center, maxLines = 1)
            }
        }
        if (style != ButtonStyle.GHOST) Scissors(Modifier.align(Alignment.TopStart))
    }
}

/** Les pointillés de coupe, et pour l'action le cadre rouge sur sa plaque bleue décalée. */
private fun DrawScope.coupon(primary: Boolean) {
    val inset = Dimens.couponInset.toPx()
    if (primary) {
        val shift = Dimens.plateRest.toPx()
        val band = Dimens.couponBand.toPx()
        val block = Size(size.width - inset * 2, size.height - inset * 2)
        drawRect(ClocheColors.PressBlue, Offset(inset + shift, inset + shift), block)
        drawRect(ClocheColors.PressRed, Offset(inset, inset), block)
        drawRect(ClocheColors.Newsprint, Offset(inset + band, inset + band), Size(block.width - band * 2, block.height - band * 2))
    }
    val line = Dimens.dashWidth.toPx()
    drawRect(
        ClocheColors.PressBlack,
        Offset(line / 2, line / 2),
        Size(size.width - line, size.height - line),
        style = Stroke(line, pathEffect = PathEffect.dashPathEffect(floatArrayOf(Dimens.dash.toPx(), Dimens.dashGap.toPx()))),
    )
}

/** Les ciseaux posés sur le trait de coupe, en haut du coupon (un fond papier coupe les pointillés). */
@Composable
private fun Scissors(modifier: Modifier = Modifier) {
    Canvas(
        modifier
            .offset(x = Spacing.l, y = -Dimens.scissors / 2)
            .size(Dimens.scissors)
            .clearAndSetSemantics {},
    ) {
        val s = size.minDimension
        val w = s * BLADE_WIDTH
        drawRect(ClocheColors.Newsprint, Offset(0f, s * GAP_TOP), Size(s, s * GAP_HEIGHT))
        val ring = s * RING
        val left = Offset(s * RING_X, s * RING_Y)
        val right = Offset(s * RING_X, s - s * RING_Y)
        drawCircle(ClocheColors.PressBlack, ring, left, style = Stroke(w))
        drawCircle(ClocheColors.PressBlack, ring, right, style = Stroke(w))
        val tip = s * TIP
        drawLine(ClocheColors.PressBlack, Offset(left.x + ring, left.y + ring * HALF), Offset(tip, s * LOWER), w, StrokeCap.Round)
        drawLine(ClocheColors.PressBlack, Offset(right.x + ring, right.y - ring * HALF), Offset(tip, s * UPPER), w, StrokeCap.Round)
    }
}

private const val PRESSED_SCALE = 0.96f
private const val DISABLED_ALPHA = 0.45f
private const val SMALL_SIZE = 18
private const val BLADE_WIDTH = 0.1f
private const val GAP_TOP = 0.3f
private const val GAP_HEIGHT = 0.4f
private const val RING = 0.15f
private const val RING_X = 0.2f
private const val RING_Y = 0.24f
private const val TIP = 0.98f
private const val LOWER = 0.62f
private const val UPPER = 0.38f
private const val HALF = 0.5f

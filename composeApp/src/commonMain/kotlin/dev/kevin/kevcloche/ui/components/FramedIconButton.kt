package dev.kevin.kevcloche.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import dev.kevin.kevcloche.ui.theme.ClocheColors
import dev.kevin.kevcloche.ui.theme.Dimens

/**
 * Bouton à icône en encadré de journal (pause, réglages, carnet, outils) : un carré de papier cerclé
 * d'un filet noir, sa plaque bleue décalée dessous. Sous le doigt, le carré glisse sur sa plaque.
 * [highlighted] l'imprime en aplat rouge, icône réservée en blanc papier (ce qu'il faut toucher maintenant).
 * Cible de 48 dp au moins.
 */
@Composable
fun FramedIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = Dimens.iconButton,
    highlighted: Boolean = false,
) {
    val feedback = LocalUiFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 1f else 0f)
    Box(
        modifier =
            modifier
                .size(size)
                .alpha(if (enabled) 1f else DISABLED_ALPHA)
                .clickable(interactionSource = interaction, indication = null, enabled = enabled, role = Role.Button) {
                    feedback()
                    onClick()
                }.drawBehind {
                    val shift = Dimens.plateRest.toPx() * 2
                    val face = Size(this.size.width - shift, this.size.height - shift)
                    drawRect(ClocheColors.PressBlue, Offset(shift, shift), face)
                    val at = Offset(shift * press, shift * press)
                    drawRect(if (highlighted) ClocheColors.PressRed else ClocheColors.Newsprint, at, face)
                    val line = Dimens.frame.toPx()
                    drawRect(
                        ClocheColors.PressBlack,
                        Offset(at.x + line / 2, at.y + line / 2),
                        Size(face.width - line, face.height - line),
                        style = Stroke(line),
                    )
                },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = if (highlighted) ClocheColors.Newsprint else ClocheColors.PressBlack,
            modifier =
                Modifier.size(Dimens.icon).graphicsLayer {
                    val shift = Dimens.plateRest.toPx() * 2
                    translationX = shift * (press - HALF)
                    translationY = shift * (press - HALF)
                },
        )
    }
}

private const val DISABLED_ALPHA = 0.4f
private const val HALF = 0.5f

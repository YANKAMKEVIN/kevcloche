package dev.kevin.kevcloche.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import dev.kevin.kevcloche.ui.theme.ClocheColors
import dev.kevin.kevcloche.ui.theme.Dimens

/**
 * Une icône imprimée en deux passages : la plaque bleue d'abord, décalée de [shift] comme une bichromie
 * mal repérée, puis l'encre par-dessus, à sa place. Le décalage est décoratif : l'encre seule porte le sens.
 */
@Composable
fun PrintedIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = Dimens.icon,
    ink: Color = ClocheColors.PressBlack,
    plate: Color = ClocheColors.PressBlue,
    shift: Dp = Dimens.plateRest,
) {
    Box(modifier.size(size + shift).clearAndSetSemantics {}) {
        Icon(icon, contentDescription = null, tint = plate, modifier = Modifier.offset(shift, shift).size(size))
        Icon(icon, contentDescription = null, tint = ink, modifier = Modifier.size(size))
    }
}

/** Le double filet d'un journal : un trait gras au-dessus d'un trait fin. */
@Composable
fun DoubleRule(
    modifier: Modifier = Modifier,
    color: Color = ClocheColors.PressBlack,
) {
    Column(modifier.fillMaxWidth().clearAndSetSemantics {}, verticalArrangement = Arrangement.spacedBy(Dimens.rule * 2)) {
        Box(Modifier.fillMaxWidth().height(Dimens.ruleThick).background(color))
        Box(Modifier.fillMaxWidth().height(Dimens.rule).background(color))
    }
}

/** Un filet fin, qui sépare deux colonnes ou deux brèves. */
@Composable
fun Rule(
    modifier: Modifier = Modifier,
    color: Color = ClocheColors.PressBlack,
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(Dimens.rule)
            .background(color)
            .clearAndSetSemantics {},
    )
}

package dev.kevin.kevcloche.ui.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import dev.kevin.kevcloche.game.GameUiState
import dev.kevin.kevcloche.resources.Res
import dev.kevin.kevcloche.resources.counter_alerts
import dev.kevin.kevcloche.resources.counter_bells
import dev.kevin.kevcloche.scene.VillageScene
import dev.kevin.kevcloche.ui.components.ClocheIcons
import dev.kevin.kevcloche.ui.theme.ClocheColors
import dev.kevin.kevcloche.ui.theme.Dimens
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Le compteur, juste sous la scène : une cloche par anomalie, qui s'allume (pleine, dorée) quand la
 * cloche volante s'y pose, et les fausses alertes permises à droite : un rond vide tant qu'elle
 * reste, un rond barré rouge une fois grillée (la forme le dit, pas seulement la couleur). Les cases
 * des cloches suivent l'espacement que vise [SceneView].
 */
@Composable
fun BellPanel(
    state: GameUiState,
    scene: VillageScene,
    frame: Long,
    modifier: Modifier = Modifier,
) {
    val total = state.game.total
    val lit = state.game.found.size
    val allowed = state.game.village.alerts
    val left = (allowed - state.game.alarms).coerceAtLeast(0)
    val bells = stringResource(Res.string.counter_bells, lit, total)
    val alerts = if (allowed > 0) pluralStringResource(Res.plurals.counter_alerts, left, left) else ""
    Box(
        modifier
            .fillMaxWidth()
            .height(Dimens.bell + Dimens.bellGap)
            .testTag("compteur")
            .clearAndSetSemantics { contentDescription = listOf(bells, alerts).filter { it.isNotEmpty() }.joinToString(". ") },
    ) {
        Row(
            Modifier.align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(Dimens.bellGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(total) { slot ->
                val pose = scene.bellPose(slot, frame)
                Icon(
                    if (pose.lit) ClocheIcons.BellFull else ClocheIcons.Bell,
                    contentDescription = null,
                    tint = if (pose.lit) ClocheColors.GoldDeep else ClocheColors.PressFaint,
                    modifier =
                        Modifier.size(Dimens.bell).graphicsLayer {
                            transformOrigin = TransformOrigin(0.5f, 0f)
                            rotationZ = pose.swing * SWING_DEG
                        },
                )
            }
        }
        if (allowed > 0) {
            Row(
                Modifier.align(Alignment.CenterEnd),
                horizontalArrangement = Arrangement.spacedBy(Dimens.alertGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(allowed) { k ->
                    val spent = k >= left
                    Icon(
                        if (spent) ClocheIcons.Alert else ClocheIcons.Slot,
                        contentDescription = null,
                        tint = if (spent) ClocheColors.Danger else ClocheColors.PressFaint,
                        modifier = Modifier.size(Dimens.alert),
                    )
                }
            }
        }
    }
}

private const val SWING_DEG = 22f

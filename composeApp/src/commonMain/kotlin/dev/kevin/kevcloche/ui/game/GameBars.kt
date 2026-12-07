package dev.kevin.kevcloche.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.domain.campaign.Lesson
import dev.kevin.kevcloche.domain.model.Status
import dev.kevin.kevcloche.game.GameEvent
import dev.kevin.kevcloche.game.GameMode
import dev.kevin.kevcloche.game.GameUiState
import dev.kevin.kevcloche.game.Overlay
import dev.kevin.kevcloche.resources.Res
import dev.kevin.kevcloche.resources.game_beyond
import dev.kevin.kevcloche.resources.game_daily
import dev.kevin.kevcloche.resources.game_hard
import dev.kevin.kevcloche.resources.game_level
import dev.kevin.kevcloche.resources.game_pause
import dev.kevin.kevcloche.resources.game_stars_left
import dev.kevin.kevcloche.resources.tool_hint
import dev.kevin.kevcloche.resources.tool_restart
import dev.kevin.kevcloche.ui.components.ClocheIcons
import dev.kevin.kevcloche.ui.components.DoubleRule
import dev.kevin.kevcloche.ui.components.FramedIconButton
import dev.kevin.kevcloche.ui.components.StarRow
import dev.kevin.kevcloche.ui.components.pulse
import dev.kevin.kevcloche.ui.text.stageName
import dev.kevin.kevcloche.ui.theme.ClocheColors
import dev.kevin.kevcloche.ui.theme.ClocheTheme
import dev.kevin.kevcloche.ui.theme.Dimens
import dev.kevin.kevcloche.ui.theme.Spacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * L'en-tête de la page de jeu : pause en encadré à gauche, la scène et son coin du village au centre
 * (titre en Abril Fatface), les étoiles encore possibles dans un encadré à droite, puis le double filet.
 */
@Composable
fun GameTopBar(
    state: GameUiState,
    onEvent: (GameEvent) -> Unit,
) {
    val starsLabel = pluralStringResource(Res.plurals.game_stars_left, state.stars, state.stars)
    Column(Modifier.fillMaxWidth().padding(horizontal = Spacing.m)) {
        GameHeader(state, onEvent, starsLabel)
        DoubleRule()
    }
}

@Composable
private fun GameHeader(
    state: GameUiState,
    onEvent: (GameEvent) -> Unit,
    starsLabel: String,
) {
    Box(Modifier.fillMaxWidth().height(Dimens.topBar)) {
        FramedIconButton(
            ClocheIcons.Pause,
            stringResource(Res.string.game_pause),
            { onEvent(GameEvent.PauseClicked) },
            Modifier.align(Alignment.CenterStart).testTag("pause"),
        )
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            when (val mode = state.mode) {
                is GameMode.Route -> {
                    Text(
                        stringResource(Res.string.game_level, mode.number),
                        style = ClocheTheme.type.heading,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        when {
                            Campaign.isHard(mode.number) -> stringResource(Res.string.game_hard)
                            mode.number > Campaign.LEVELS -> stringResource(Res.string.game_beyond)
                            else -> stringResource(stageName(Campaign.stage(mode.number)))
                        },
                        style = ClocheTheme.type.label,
                    )
                }
                is GameMode.Daily ->
                    Text(
                        stringResource(Res.string.game_daily),
                        style = ClocheTheme.type.heading,
                        modifier = Modifier.semantics { heading() },
                    )
            }
        }
        StarRow(
            state.stars,
            Modifier
                .align(Alignment.CenterEnd)
                .background(ClocheColors.Newsprint)
                .border(Dimens.frame, ClocheColors.PressBlack)
                .padding(horizontal = Spacing.s, vertical = Spacing.xs)
                .semantics { contentDescription = starsLabel }
                .testTag("etoiles"),
            size = Dimens.starSmall,
        )
    }
}

/**
 * Les objets de la rubrique jeux, gratuits et sans limite : la loupe (l'indice) et la gomme (rejouer la
 * scène depuis le début), chacun dans son encadré, le nom imprimé dessous.
 */
@Composable
fun GameToolBar(
    state: GameUiState,
    onEvent: (GameEvent) -> Unit,
) {
    val playing = state.game.status == Status.PLAYING && state.overlay == Overlay.None
    Row(
        Modifier.fillMaxWidth().height(Dimens.toolBar).padding(horizontal = Spacing.l),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Tool(
            ClocheIcons.Hint,
            stringResource(Res.string.tool_hint),
            "indice",
            enabled = playing,
            urgent = playing && state.lesson == Lesson.HINT && state.hint == null,
        ) { onEvent(GameEvent.HintClicked) }
        Tool(ClocheIcons.Restart, stringResource(Res.string.tool_restart), "recommencer", enabled = state.canRestart) {
            onEvent(GameEvent.RestartClicked)
        }
    }
}

/** Un outil : un encadré et son nom dessous. [urgent] l'imprime en rouge et le fait battre (la leçon de la loupe). */
@Composable
private fun Tool(
    icon: ImageVector,
    label: String,
    tag: String,
    enabled: Boolean,
    urgent: Boolean = false,
    onClick: () -> Unit,
) {
    val beat by pulse(urgent)
    Column(
        Modifier.widthIn(min = Dimens.toolWidth),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
    ) {
        FramedIconButton(
            icon = icon,
            contentDescription = label,
            onClick = onClick,
            enabled = enabled,
            size = Dimens.toolButton,
            highlighted = urgent,
            modifier =
                Modifier.testTag(tag).graphicsLayer {
                    scaleX = 1f + beat * URGENT_GROW
                    scaleY = 1f + beat * URGENT_GROW
                },
        )
        Text(
            label,
            style = ClocheTheme.type.label.copy(color = if (enabled) ClocheColors.PressBlack else ClocheColors.PressGrey),
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
}

private const val URGENT_GROW = 0.12f

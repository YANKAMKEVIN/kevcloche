package dev.kevin.kevcloche.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.presentation.home.HomeEvent
import dev.kevin.kevcloche.presentation.home.HomeUiState
import dev.kevin.kevcloche.presentation.home.HomeViewModel
import dev.kevin.kevcloche.resources.Res
import dev.kevin.kevcloche.resources.album_title
import dev.kevin.kevcloche.resources.app_title
import dev.kevin.kevcloche.resources.chest_in
import dev.kevin.kevcloche.resources.game_beyond
import dev.kevin.kevcloche.resources.game_daily
import dev.kevin.kevcloche.resources.game_level
import dev.kevin.kevcloche.resources.home_daily_done
import dev.kevin.kevcloche.resources.home_daily_locked
import dev.kevin.kevcloche.resources.home_daily_pitch
import dev.kevin.kevcloche.resources.home_resume
import dev.kevin.kevcloche.resources.settings_title
import dev.kevin.kevcloche.resources.stars
import dev.kevin.kevcloche.resources.streak
import dev.kevin.kevcloche.ui.components.AppButton
import dev.kevin.kevcloche.ui.components.ButtonStyle
import dev.kevin.kevcloche.ui.components.ClocheIcons
import dev.kevin.kevcloche.ui.components.Mascot
import dev.kevin.kevcloche.ui.components.Mood
import dev.kevin.kevcloche.ui.components.OutlinedText
import dev.kevin.kevcloche.ui.components.ProgressPill
import dev.kevin.kevcloche.ui.components.RoundIconButton
import dev.kevin.kevcloche.ui.components.ScreenBackground
import dev.kevin.kevcloche.ui.components.pulse
import dev.kevin.kevcloche.ui.text.stageName
import dev.kevin.kevcloche.ui.theme.ClocheColors
import dev.kevin.kevcloche.ui.theme.ClocheTheme
import dev.kevin.kevcloche.ui.theme.Dimens
import dev.kevin.kevcloche.ui.theme.Spacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(viewModel: HomeViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreenContent(state, viewModel::onEvent)
}

/**
 * L'accueil : un seul gros bouton, sous le pouce, qui lance la prochaine scène. Autour : le titre,
 * Jaco, le coin du village en cours et le prochain coffre ; la scène du jour vient en second.
 */
@Composable
fun HomeScreenContent(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
) {
    ScreenBackground(Modifier.testTag("ecran-accueil")) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val screen = maxHeight
            val buttonTop = screen * BUTTON_AT
            Column(Modifier.fillMaxWidth().height(buttonTop), horizontalAlignment = Alignment.CenterHorizontally) {
                TopRow(state, onEvent)
                Column(
                    Modifier.weight(1f).fillMaxWidth().padding(horizontal = Spacing.l),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.m, Alignment.CenterVertically),
                ) {
                    OutlinedText(
                        stringResource(Res.string.app_title),
                        ClocheTheme.type.display,
                        ClocheColors.Ink,
                        Modifier.semantics { heading() },
                        fill = Brush.verticalGradient(listOf(ClocheColors.White, ClocheColors.Gold)),
                        outlineWidth = Dimens.logoOutline,
                    )
                    Mascot(Mood.HAPPY, Modifier.size(min(Dimens.mascotBig, screen * MASCOT_SHARE)))
                    Journey(state)
                }
            }
            Column(
                Modifier.align(Alignment.TopCenter).offset(y = buttonTop).padding(horizontal = Spacing.l),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.m),
            ) {
                val beat by pulse(active = state.level == 1 && !state.inProgress)
                AppButton(
                    stringResource(if (state.inProgress) Res.string.home_resume else Res.string.game_level, state.level),
                    { onEvent(HomeEvent.PlayClicked) },
                    Modifier
                        .widthIn(min = Dimens.buttonMinWidth)
                        .testTag("jouer")
                        .graphicsLayer {
                            scaleX = 1f + beat * PLAY_GROW
                            scaleY = 1f + beat * PLAY_GROW
                        },
                    ButtonStyle.PRIMARY,
                )
                Daily(state, onEvent)
            }
        }
    }
}

/** Étoiles à gauche ; carnet de tournée et réglages à droite. */
@Composable
private fun TopRow(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
) {
    val starsLabel = pluralStringResource(Res.plurals.stars, state.stars, state.stars)
    Row(
        Modifier.fillMaxWidth().height(Dimens.topBar).padding(horizontal = Spacing.m),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        Row(
            Modifier
                .clip(CircleShape)
                .background(ClocheColors.Paper)
                .padding(horizontal = Spacing.m, vertical = Spacing.xs)
                .clearAndSetSemantics { contentDescription = starsLabel },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Icon(ClocheIcons.Star, contentDescription = null, tint = ClocheColors.GoldDeep, modifier = Modifier.size(Dimens.star))
            Text("${state.stars}", style = ClocheTheme.type.number)
        }
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(Spacing.s, Alignment.End)) {
            RoundIconButton(
                ClocheIcons.Album,
                stringResource(Res.string.album_title),
                { onEvent(HomeEvent.AlbumClicked) },
                Modifier.testTag("carnet"),
            )
            RoundIconButton(
                ClocheIcons.Settings,
                stringResource(Res.string.settings_title),
                { onEvent(HomeEvent.SettingsClicked) },
                Modifier.testTag("reglages"),
            )
        }
    }
}

/** Où en est la campagne : le coin du village en cours et le chemin jusqu’au prochain coffre. */
@Composable
private fun Journey(state: HomeUiState) {
    Column(
        Modifier.widthIn(max = Dimens.menuMaxWidth).fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        val beyond = state.level > Campaign.LEVELS
        Text(
            stringResource(if (beyond) Res.string.game_beyond else stageName(state.stage)),
            style = ClocheTheme.type.heading,
            textAlign = TextAlign.Center,
        )
        if (!beyond) {
            ProgressPill((Campaign.STAGE - state.toChest) / Campaign.STAGE.toFloat(), Modifier.fillMaxWidth(PILL_WIDTH))
            Text(pluralStringResource(Res.plurals.chest_in, state.toChest, state.toChest), style = ClocheTheme.type.label)
        }
    }
}

/** La scène du jour : un village par jour, qui fait grandir une série. Fermée tant que les règles s’apprennent. */
@Composable
private fun Daily(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
) {
    if (!state.dailyOpen) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Icon(ClocheIcons.Lock, contentDescription = null, tint = ClocheColors.InkSoft, modifier = Modifier.size(Dimens.star))
            Text(stringResource(Res.string.home_daily_locked, HomeViewModel.DAILY_FROM + 1), style = ClocheTheme.type.label)
        }
        return
    }
    AppButton(
        stringResource(if (state.dailyDone) Res.string.home_daily_done else Res.string.game_daily),
        { onEvent(HomeEvent.DailyClicked) },
        Modifier.widthIn(min = Dimens.buttonMinWidth).testTag("jour"),
        enabled = !state.dailyDone,
        small = true,
    )
    if (state.streak > 0) {
        Text(pluralStringResource(Res.plurals.streak, state.streak, state.streak), style = ClocheTheme.type.label)
    } else {
        Text(stringResource(Res.string.home_daily_pitch), style = ClocheTheme.type.label)
    }
}

private const val BUTTON_AT = 0.73f
private const val MASCOT_SHARE = 0.24f
private const val PILL_WIDTH = 0.7f
private const val PLAY_GROW = 0.05f

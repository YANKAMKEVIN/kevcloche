package dev.kevin.kevcloche.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.presentation.home.HomeEvent
import dev.kevin.kevcloche.presentation.home.HomeUiState
import dev.kevin.kevcloche.presentation.home.HomeViewModel
import dev.kevin.kevcloche.resources.Res
import dev.kevin.kevcloche.resources.game_beyond
import dev.kevin.kevcloche.resources.game_level
import dev.kevin.kevcloche.resources.home_issue
import dev.kevin.kevcloche.resources.home_play
import dev.kevin.kevcloche.resources.home_resume
import dev.kevin.kevcloche.ui.components.AppButton
import dev.kevin.kevcloche.ui.components.ButtonStyle
import dev.kevin.kevcloche.ui.components.LocalAnimated
import dev.kevin.kevcloche.ui.components.Mascot
import dev.kevin.kevcloche.ui.components.Mood
import dev.kevin.kevcloche.ui.components.Press
import dev.kevin.kevcloche.ui.components.ScreenBackground
import dev.kevin.kevcloche.ui.components.pressClock
import dev.kevin.kevcloche.ui.components.pulse
import dev.kevin.kevcloche.ui.text.stageName
import dev.kevin.kevcloche.ui.theme.ClocheTheme
import dev.kevin.kevcloche.ui.theme.Dimens
import dev.kevin.kevcloche.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(viewModel: HomeViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreenContent(state, viewModel::onEvent)
}

/**
 * L'accueil est la une du journal du village : le bandeau « Ça cloche » et son numéro (la prochaine
 * scène), la rubrique jeux avec son jeu des erreurs et Jaco, le compte des pages jusqu'au prochain
 * numéro, puis un seul coupon d'action sous le pouce, « Chercher l'erreur ». La scène du jour vient en
 * second. À l'ouverture, les plaques rouge et bleue se recalent et la cloche tinte une fois ([Press]).
 */
@Composable
fun HomeScreenContent(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
) {
    val clock = pressClock(LocalAnimated.current)
    val elapsed = { clock.value }
    val shift = { Press.plateShift(clock.value) }
    val beyond = state.level > Campaign.LEVELS
    val dateline =
        stringResource(Res.string.home_issue, state.level, stringResource(if (beyond) Res.string.game_beyond else stageName(state.stage)))
    ScreenBackground(Modifier.testTag("ecran-accueil")) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            if (maxWidth > maxHeight) {
                Landscape(state, onEvent, dateline, elapsed, shift)
            } else {
                Portrait(state, onEvent, dateline, elapsed, shift, maxWidth, maxHeight)
            }
        }
    }
}

/** En portrait : la une de haut en bas, le coupon d'action à hauteur fixe sous le pouce. */
@Composable
private fun Portrait(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
    dateline: String,
    elapsed: () -> Float,
    shift: () -> Dp,
    width: Dp,
    height: Dp,
) {
    val buttonTop = height * BUTTON_AT
    val vignette = min(Dimens.puzzle, (width - Spacing.l * 2 - Spacing.s * 3 - Dimens.frame * 2) / 2)
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().height(buttonTop), horizontalAlignment = Alignment.CenterHorizontally) {
            HomeTopRow(state, onEvent)
            Column(
                Modifier.weight(1f).fillMaxWidth().padding(horizontal = Spacing.l),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.m, Alignment.CenterVertically),
            ) {
                Masthead(dateline, shift)
                Box(Modifier.padding(top = Dimens.mascotHome * MASCOT_PERCH)) {
                    SpotTheDifference(elapsed, vignette)
                    Mascot(
                        Mood.HAPPY,
                        Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = Spacing.s, y = -Dimens.mascotHome * MASCOT_PERCH)
                            .size(Dimens.mascotHome),
                    )
                }
                if (state.level <= Campaign.LEVELS) NextIssue(state.toChest)
            }
        }
        Column(
            Modifier.align(Alignment.TopCenter).offset(y = buttonTop).padding(horizontal = Spacing.l),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.m),
        ) {
            Actions(state, onEvent)
        }
    }
}

/** En paysage, la une se lit en deux colonnes : le bandeau et la rubrique à gauche, les commandes à droite. */
@Composable
private fun Landscape(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
    dateline: String,
    elapsed: () -> Float,
    shift: () -> Dp,
) {
    Row(Modifier.fillMaxSize().padding(horizontal = Spacing.l), horizontalArrangement = Arrangement.spacedBy(Spacing.xl)) {
        Column(
            Modifier.weight(1f).fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.m, Alignment.CenterVertically),
        ) {
            Masthead(
                dateline,
                shift,
                style =
                    ClocheTheme.type.masthead.copy(
                        fontSize = ClocheTheme.type.display.fontSize,
                        lineHeight = ClocheTheme.type.display.lineHeight,
                    ),
            )
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                SpotTheDifference(elapsed, Dimens.puzzleLandscape)
                Mascot(Mood.HAPPY, Modifier.size(Dimens.mascotHome))
            }
        }
        Column(
            Modifier.weight(1f).fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.s),
        ) {
            HomeTopRow(state, onEvent)
            Column(
                Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.s, Alignment.CenterVertically),
            ) {
                if (state.level <= Campaign.LEVELS) NextIssue(state.toChest)
                Actions(state, onEvent)
            }
        }
    }
}

/** Le coupon d'action, puis la scène du jour. */
@Composable
private fun Actions(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
) {
    val beat by pulse(active = state.level == 1 && !state.inProgress)
    AppButton(
        stringResource(Res.string.home_play),
        { onEvent(HomeEvent.PlayClicked) },
        Modifier
            .widthIn(min = Dimens.buttonMinWidth)
            .testTag("jouer")
            .graphicsLayer {
                scaleX = 1f + beat * PLAY_GROW
                scaleY = 1f + beat * PLAY_GROW
            },
        ButtonStyle.PRIMARY,
        mention = stringResource(if (state.inProgress) Res.string.home_resume else Res.string.game_level, state.level),
    )
    DailyCoupon(state, onEvent)
}

private const val BUTTON_AT = 0.71f
private const val MASCOT_PERCH = 0.78f
private const val PLAY_GROW = 0.05f

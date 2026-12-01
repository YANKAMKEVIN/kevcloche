package dev.kevin.kevcloche.ui.game

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.kevin.kevcloche.game.GameEvent
import dev.kevin.kevcloche.game.GameMode
import dev.kevin.kevcloche.game.GameUiState
import dev.kevin.kevcloche.game.Overlay
import dev.kevin.kevcloche.presentation.game.GameViewModel
import dev.kevin.kevcloche.scene.CaseScene
import dev.kevin.kevcloche.ui.components.LocalAnimated
import dev.kevin.kevcloche.ui.components.ScreenBackground
import dev.kevin.kevcloche.ui.theme.Dimens
import dev.kevin.kevcloche.ui.theme.Spacing
import dev.kevin.kit.ui.KeepScreenOn
import dev.kevin.kit.ui.PlatformBackHandler
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun GameScreen(
    mode: GameMode,
    viewModel: GameViewModel = koinViewModel { parametersOf(mode) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    KeepScreenOn()
    PlatformBackHandler(enabled = true) { viewModel.onBack() }
    GameScreenContent(state, viewModel.scene, viewModel::now, viewModel::onEvent, viewModel::starShown, viewModel::chestShown)
}

/**
 * L'écran d'enquête. De haut en bas, toujours au même endroit : la barre de l'affaire, le carnet de
 * l'inspectrice (hauteur fixe : la photo ne bouge jamais), la photo, les témoins, puis les outils
 * sous le pouce. L'horloge des images ne tourne que pendant une animation.
 */
@Composable
fun GameScreenContent(
    state: GameUiState,
    scene: CaseScene,
    now: () -> Long,
    onEvent: (GameEvent) -> Unit,
    onStar: (Int) -> Unit = {},
    onChest: () -> Unit = {},
) {
    val animated = LocalAnimated.current
    var frame by remember { mutableLongStateOf(now()) }
    val pointing = animated && state.pointAt != null
    LaunchedEffect(state.game, state.liar, pointing) {
        do {
            withFrameNanos { }
            val t = now()
            frame = t
        } while (scene.animating(t) || pointing)
    }
    ScreenBackground(Modifier.testTag("ecran-partie")) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            GameTopBar(state, onEvent)
            MessageStrip(state, onEvent, Modifier.widthIn(max = Dimens.contentMaxWidth))
            SceneView(
                state = state,
                scene = scene,
                frame = frame,
                onTap = { onEvent(GameEvent.ItemTapped(it)) },
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = Spacing.m),
            )
            WitnessPanel(
                state = state,
                scene = scene,
                frame = frame,
                onAccuse = { onEvent(GameEvent.WitnessTapped(it)) },
                modifier = Modifier.widthIn(max = Dimens.contentMaxWidth).padding(horizontal = Spacing.m, vertical = Spacing.xs),
            )
            GameToolBar(state, onEvent)
        }
        when (val overlay = state.overlay) {
            Overlay.None -> Unit
            Overlay.Pause -> PauseSheet(onEvent)
            is Overlay.Won -> WinOverlay(overlay, state.mode, onEvent, onStar, onChest)
            is Overlay.Lost -> LostOverlay(overlay, state.canRetry, onEvent)
        }
    }
}

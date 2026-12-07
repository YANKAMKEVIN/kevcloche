package dev.kevin.kevcloche.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import dev.kevin.kevcloche.game.GameEvent
import dev.kevin.kevcloche.game.Overlay
import dev.kevin.kevcloche.resources.Res
import dev.kevin.kevcloche.resources.lost_restart
import dev.kevin.kevcloche.resources.lost_retry
import dev.kevin.kevcloche.resources.lost_title
import dev.kevin.kevcloche.resources.pause_home
import dev.kevin.kevcloche.resources.pause_restart
import dev.kevin.kevcloche.resources.pause_resume
import dev.kevin.kevcloche.resources.pause_saved
import dev.kevin.kevcloche.resources.pause_title
import dev.kevin.kevcloche.ui.components.AppButton
import dev.kevin.kevcloche.ui.components.ButtonStyle
import dev.kevin.kevcloche.ui.components.Mascot
import dev.kevin.kevcloche.ui.components.Mood
import dev.kevin.kevcloche.ui.components.Panel
import dev.kevin.kevcloche.ui.text.keepPunctuation
import dev.kevin.kevcloche.ui.text.spoken
import dev.kevin.kevcloche.ui.theme.ClocheColors
import dev.kevin.kevcloche.ui.theme.ClocheTheme
import dev.kevin.kevcloche.ui.theme.Dimens
import dev.kevin.kevcloche.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource

/** Voile d'encre qui arrête les touchers : la scène reste visible dessous, à sa place. */
@Composable
fun Scrim(
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier
            .fillMaxSize()
            .background(ClocheColors.PressScrim)
            .pointerInput(onDismiss) { detectTapGestures { onDismiss?.invoke() } },
        content = content,
    )
}

/** Pause : reprendre est le geste évident ; toucher à côté reprend aussi. */
@Composable
fun PauseSheet(onEvent: (GameEvent) -> Unit) {
    Scrim(Modifier.testTag("pause-fenetre"), onDismiss = { onEvent(GameEvent.ResumeClicked) }) {
        Panel(
            Modifier
                .align(Alignment.Center)
                .padding(Spacing.xl)
                .widthIn(max = Dimens.menuMaxWidth)
                .fillMaxWidth(),
        ) {
            Text(
                stringResource(Res.string.pause_title),
                style = ClocheTheme.type.title,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().semantics { heading() },
            )
            Text(
                stringResource(Res.string.pause_saved),
                style = ClocheTheme.type.body,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = Spacing.s),
            )
            AppButton(
                stringResource(Res.string.pause_resume),
                { onEvent(GameEvent.ResumeClicked) },
                Modifier.fillMaxWidth().testTag("reprendre"),
                ButtonStyle.PRIMARY,
            )
            AppButton(
                stringResource(Res.string.pause_restart),
                { onEvent(GameEvent.RestartClicked) },
                Modifier.fillMaxWidth(),
                small = true,
            )
            AppButton(
                stringResource(Res.string.pause_home),
                { onEvent(GameEvent.HomeClicked) },
                Modifier.fillMaxWidth().testTag("accueil"),
                small = true,
            )
        }
    }
}

/**
 * Trop de fausses alertes : court, expliqué, sans punition. Jaco rappelle la règle (ce qui est
 * bizarre n'est pas forcément impossible) ; « reprendre » garde les cloches déjà trouvées et remet
 * les alertes à zéro, « recommencer » repart de la scène vierge.
 */
@Composable
fun LostOverlay(
    overlay: Overlay.Lost,
    onEvent: (GameEvent) -> Unit,
) {
    Scrim(Modifier.testTag("echec")) {
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(Spacing.l)
                .padding(bottom = Spacing.xxl)
                .widthIn(max = Dimens.contentMaxWidth),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Mascot(Mood.MOCK, Modifier.size(Dimens.mascotSmall))
            Panel(Modifier.fillMaxWidth()) {
                Text(
                    stringResource(Res.string.lost_title).keepPunctuation(),
                    style = ClocheTheme.type.title,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().semantics { heading() },
                )
                Text(
                    overlay.reason.spoken(),
                    style = ClocheTheme.type.body,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = Spacing.s).testTag("echec-raison"),
                )
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
                    AppButton(
                        stringResource(Res.string.lost_retry),
                        { onEvent(GameEvent.RetryClicked) },
                        Modifier.fillMaxWidth().testTag("reprendre-partie"),
                        ButtonStyle.PRIMARY,
                    )
                    AppButton(
                        stringResource(Res.string.lost_restart),
                        { onEvent(GameEvent.RestartClicked) },
                        Modifier.fillMaxWidth().testTag("rejouer"),
                        ButtonStyle.SECONDARY,
                        small = true,
                    )
                }
            }
        }
    }
}

package dev.kevin.kevcloche.ui.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.min
import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.game.GameEvent
import dev.kevin.kevcloche.game.GameMode
import dev.kevin.kevcloche.game.Overlay
import dev.kevin.kevcloche.resources.Res
import dev.kevin.kevcloche.resources.chest_in
import dev.kevin.kevcloche.resources.game_level
import dev.kevin.kevcloche.resources.pause_home
import dev.kevin.kevcloche.resources.stars
import dev.kevin.kevcloche.resources.streak
import dev.kevin.kevcloche.resources.win_chest_open
import dev.kevin.kevcloche.resources.win_continue
import dev.kevin.kevcloche.resources.win_kicker
import dev.kevin.kevcloche.resources.win_praise_1
import dev.kevin.kevcloche.resources.win_praise_2
import dev.kevin.kevcloche.resources.win_praise_3
import dev.kevin.kevcloche.resources.win_seed
import dev.kevin.kevcloche.resources.win_unlock
import dev.kevin.kevcloche.ui.components.AppButton
import dev.kevin.kevcloche.ui.components.ButtonStyle
import dev.kevin.kevcloche.ui.components.ClocheIcons
import dev.kevin.kevcloche.ui.components.LocalAnimated
import dev.kevin.kevcloche.ui.components.MAX_STARS
import dev.kevin.kevcloche.ui.components.Mascot
import dev.kevin.kevcloche.ui.components.Mood
import dev.kevin.kevcloche.ui.components.PageTally
import dev.kevin.kevcloche.ui.components.Panel
import dev.kevin.kevcloche.ui.components.Rule
import dev.kevin.kevcloche.ui.text.keepPunctuation
import dev.kevin.kevcloche.ui.text.label
import dev.kevin.kevcloche.ui.text.spoken
import dev.kevin.kevcloche.ui.text.stageName
import dev.kevin.kevcloche.ui.text.victoryTitle
import dev.kevin.kevcloche.ui.theme.ClocheColors
import dev.kevin.kevcloche.ui.theme.ClocheTheme
import dev.kevin.kevcloche.ui.theme.Dimens
import dev.kevin.kevcloche.ui.theme.Spacing
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Victoire. Le bouton « scène suivante » est là tout de suite, sous le pouce : la fête (titre, Jaco,
 * étoiles qui tombent une à une, confettis) se joue autour sans jamais faire attendre. Le verdict
 * nomme la performance ; la scène du jour affiche sa graine, pour la rejouer à l'identique.
 */
@Composable
fun WinOverlay(
    overlay: Overlay.Won,
    mode: GameMode,
    onEvent: (GameEvent) -> Unit,
    onStar: (Int) -> Unit,
    onChest: () -> Unit,
) {
    val animated = LocalAnimated.current
    var shown by remember { mutableIntStateOf(if (animated) 0 else overlay.stars) }
    LaunchedEffect(Unit) {
        if (animated) {
            repeat(overlay.stars) { i ->
                delay(STAGGER_MS)
                shown = i + 1
                onStar(i)
            }
            delay(STAGGER_MS)
        }
        if (overlay.chest >= 0) onChest()
    }
    Scrim(Modifier.testTag("victoire")) {
        if (animated) Confetti(Modifier.fillMaxSize())
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val screen = maxHeight
            val buttonTop = screen * BUTTON_AT
            Column(
                Modifier
                    .fillMaxWidth()
                    .height(buttonTop)
                    .padding(horizontal = Spacing.l)
                    .padding(top = Spacing.l),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.m, Alignment.CenterVertically),
            ) {
                FrontPage(overlay, shown, min(Dimens.mascotSmall, screen * MASCOT_SHARE))
            }
            Column(
                Modifier.align(Alignment.TopCenter).offset(y = buttonTop),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.s),
            ) {
                AppButton(
                    when (mode) {
                        is GameMode.Route -> stringResource(Res.string.game_level, mode.number + 1)
                        is GameMode.Daily -> stringResource(Res.string.win_continue)
                    },
                    { onEvent(GameEvent.NextClicked) },
                    Modifier.widthIn(min = Dimens.buttonMinWidth).testTag("suivant"),
                    ButtonStyle.PRIMARY,
                )
                if (mode is GameMode.Route) {
                    AppButton(
                        stringResource(Res.string.pause_home),
                        { onEvent(GameEvent.HomeClicked) },
                        Modifier.testTag("victoire-accueil"),
                        ButtonStyle.GHOST,
                        small = true,
                    )
                }
            }
        }
    }
}

/** La une de la victoire : le gros titre, Jaco et les étoiles, puis les récompenses, sur une coupure de presse. */
@Composable
private fun FrontPage(
    overlay: Overlay.Won,
    shown: Int,
    mascot: Dp,
) {
    Panel(Modifier.widthIn(max = Dimens.menuMaxWidth).fillMaxWidth().testTag("une")) {
        Headline(overlay)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.m, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val mood = if (overlay.stars == MAX_STARS) Mood.PROUD else Mood.CHEER
            Mascot(mood, Modifier.size(mascot))
            Stars(overlay.stars, shown)
        }
        Rule()
        Rewards(overlay)
    }
}

/** Le gros titre de la victoire : surtitre « Édition spéciale » en bleu, titre en Abril Fatface. */
@Composable
private fun Headline(overlay: Overlay.Won) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            stringResource(Res.string.win_kicker).uppercase(),
            style = ClocheTheme.type.kicker.copy(color = ClocheColors.PressBlue),
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(victoryTitle(overlay.title)).keepPunctuation(),
            style = ClocheTheme.type.display,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().semantics { heading() },
        )
    }
}

/** Les étoiles gagnées tombent une à une, avec un rebond ; les autres restent creuses. */
@Composable
private fun Stars(
    earned: Int,
    shown: Int,
) {
    val label = pluralStringResource(Res.plurals.stars, earned, earned)
    Row(Modifier.semantics { contentDescription = label }, horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
        repeat(MAX_STARS) { i ->
            val lit = i < shown
            val scale = remember { Animatable(1f) }
            LaunchedEffect(lit) {
                if (lit) {
                    scale.snapTo(POP_FROM)
                    scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
                }
            }
            Icon(
                ClocheIcons.Star,
                contentDescription = null,
                tint = if (lit) ClocheColors.PressRed else ClocheColors.PressFaint,
                modifier =
                    Modifier.size(starSize(i)).graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                    },
            )
        }
    }
}

private fun starSize(index: Int): Dp = if (index == 1) Dimens.starBig else Dimens.starBig * SIDE_STAR

/** Le verdict, la phrase sur la performance, puis la prochaine récompense, toujours visible. */
@Composable
private fun Rewards(overlay: Overlay.Won) {
    Text(
        overlay.verdict.spoken(),
        style = ClocheTheme.type.body,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().testTag("verdict"),
    )
    Text(
        stringResource(
            when (overlay.stars) {
                MAX_STARS -> Res.string.win_praise_3
                2 -> Res.string.win_praise_2
                else -> Res.string.win_praise_1
            },
        ),
        style = ClocheTheme.type.bodyStrong,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
    when {
        overlay.chest >= 0 ->
            Text(
                stringResource(Res.string.win_chest_open, stringResource(stageName(overlay.chest))),
                style = ClocheTheme.type.body,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().testTag("coffre"),
            )
        overlay.toChest > 0 -> {
            PageTally(Campaign.STAGE - overlay.toChest, Campaign.STAGE, Modifier.fillMaxWidth().wrapContentWidth())
            Text(
                pluralStringResource(Res.plurals.chest_in, overlay.toChest, overlay.toChest),
                style = ClocheTheme.type.label,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    overlay.unlocks?.let {
        Text(
            stringResource(Res.string.win_unlock, stringResource(it.label)),
            style = ClocheTheme.type.body,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
    if (overlay.seed >= 0) {
        Text(
            stringResource(Res.string.win_seed, overlay.seed),
            style = ClocheTheme.type.label,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().testTag("graine"),
        )
    }
    if (overlay.streak > 0) {
        Text(
            pluralStringResource(Res.plurals.streak, overlay.streak, overlay.streak),
            style = ClocheTheme.type.body,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private const val STAGGER_MS = 300L
private const val BUTTON_AT = 0.72f
private const val MASCOT_SHARE = 0.2f
private const val POP_FROM = 0.2f
private const val SIDE_STAR = 0.8f

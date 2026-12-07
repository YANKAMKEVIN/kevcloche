package dev.kevin.kevcloche.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.presentation.home.HomeEvent
import dev.kevin.kevcloche.presentation.home.HomeUiState
import dev.kevin.kevcloche.presentation.home.HomeViewModel
import dev.kevin.kevcloche.resources.Res
import dev.kevin.kevcloche.resources.album_title
import dev.kevin.kevcloche.resources.chest_in
import dev.kevin.kevcloche.resources.game_daily
import dev.kevin.kevcloche.resources.home_daily_done
import dev.kevin.kevcloche.resources.home_daily_locked
import dev.kevin.kevcloche.resources.home_daily_pitch
import dev.kevin.kevcloche.resources.settings_title
import dev.kevin.kevcloche.resources.stars
import dev.kevin.kevcloche.resources.streak
import dev.kevin.kevcloche.ui.components.AppButton
import dev.kevin.kevcloche.ui.components.ClocheIcons
import dev.kevin.kevcloche.ui.components.FramedIconButton
import dev.kevin.kevcloche.ui.components.PageTally
import dev.kevin.kevcloche.ui.theme.ClocheColors
import dev.kevin.kevcloche.ui.theme.ClocheTheme
import dev.kevin.kevcloche.ui.theme.Dimens
import dev.kevin.kevcloche.ui.theme.Spacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Le haut de la une : les étoiles dans un encadré à gauche ; carnet de tournée et réglages à droite. */
@Composable
fun HomeTopRow(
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
                .background(ClocheColors.Newsprint)
                .border(Dimens.frame, ClocheColors.PressBlack)
                .padding(horizontal = Spacing.s, vertical = Spacing.xxs)
                .clearAndSetSemantics { contentDescription = starsLabel }
                .testTag("etoiles-accueil"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Icon(ClocheIcons.Star, contentDescription = null, tint = ClocheColors.PressRed, modifier = Modifier.size(Dimens.star))
            Text("${state.stars}", style = ClocheTheme.type.number)
        }
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(Spacing.m, Alignment.End)) {
            FramedIconButton(
                ClocheIcons.Album,
                stringResource(Res.string.album_title),
                { onEvent(HomeEvent.AlbumClicked) },
                Modifier.testTag("carnet"),
            )
            FramedIconButton(
                ClocheIcons.Settings,
                stringResource(Res.string.settings_title),
                { onEvent(HomeEvent.SettingsClicked) },
                Modifier.testTag("reglages"),
            )
        }
    }
}

/** Le chemin jusqu'au prochain numéro (le coffre) : une page par scène, et le compte en toutes lettres. */
@Composable
fun NextIssue(toChest: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        PageTally(Campaign.STAGE - toChest, Campaign.STAGE)
        Text(
            pluralStringResource(Res.plurals.chest_in, toChest, toChest),
            style = ClocheTheme.type.label,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("prochain-numero"),
        )
    }
}

/** La scène du jour : un village par jour, qui fait grandir une série. Fermée tant que les règles s'apprennent. */
@Composable
fun DailyCoupon(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
) {
    if (!state.dailyOpen) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Icon(ClocheIcons.Lock, contentDescription = null, tint = ClocheColors.PressGrey, modifier = Modifier.size(Dimens.star))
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
        Text(stringResource(Res.string.home_daily_pitch), style = ClocheTheme.type.label, textAlign = TextAlign.Center)
    }
}

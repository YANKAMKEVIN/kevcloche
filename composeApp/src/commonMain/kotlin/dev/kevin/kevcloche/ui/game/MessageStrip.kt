package dev.kevin.kevcloche.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import dev.kevin.kevcloche.game.GameEvent
import dev.kevin.kevcloche.game.GameUiState
import dev.kevin.kevcloche.game.Tone
import dev.kevin.kevcloche.resources.Res
import dev.kevin.kevcloche.resources.upcoming
import dev.kevin.kevcloche.ui.components.ClocheIcons
import dev.kevin.kevcloche.ui.components.Mascot
import dev.kevin.kevcloche.ui.components.Mood
import dev.kevin.kevcloche.ui.components.PrintedIcon
import dev.kevin.kevcloche.ui.text.label
import dev.kevin.kevcloche.ui.text.spoken
import dev.kevin.kevcloche.ui.text.text
import dev.kevin.kevcloche.ui.theme.ClocheColors
import dev.kevin.kevcloche.ui.theme.ClocheTheme
import dev.kevin.kevcloche.ui.theme.Dimens
import dev.kevin.kevcloche.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource

private class Message(
    val text: String,
    val border: Color,
    val icon: ImageVector?,
    val mood: Mood,
    /** Toucher le bandeau d'un indice le referme. */
    val dismiss: Boolean = false,
)

/**
 * Le bandeau de Jaco, de hauteur fixe pour que la scène ne bouge jamais : une brève du journal, une
 * seule phrase à la fois, la plus utile sur le moment (l'indice demandé, l'explication de ce qu'on vient
 * de toucher, la leçon de la scène, la nouveauté qui approche). Encadré de papier à angles vifs, filet de
 * couleur à gauche (bleu pour la loupe, rouge pour une fausse alerte, noir sinon) ; Jaco change de tête
 * selon le ton, et l'icône le dit aussi : jamais la couleur seule.
 */
@Composable
fun MessageStrip(
    state: GameUiState,
    onEvent: (GameEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val message = messageFor(state)
    Box(
        modifier.fillMaxWidth().height(Dimens.messageStrip).padding(horizontal = Spacing.m, vertical = Spacing.xs),
        contentAlignment = Alignment.Center,
    ) {
        if (message != null) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .background(ClocheColors.Newsprint)
                    .border(Dimens.rule, ClocheColors.PressBlack)
                    .then(if (message.dismiss) Modifier.clickable { onEvent(GameEvent.HintDismissed) } else Modifier)
                    .testTag("conseil")
                    .semantics { liveRegion = LiveRegionMode.Polite },
                horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.fillMaxHeight().width(Dimens.briefBar).background(message.border))
                Mascot(message.mood, Modifier.size(Dimens.avatarSmall))
                if (message.icon != null) {
                    PrintedIcon(message.icon, size = Dimens.star, plate = message.border)
                }
                Text(
                    message.text,
                    style = ClocheTheme.type.bodyStrong.copy(fontSize = NOTE_SIZE.sp, lineHeight = NOTE_LINE.sp),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = Spacing.s, top = Spacing.xxs, bottom = Spacing.xxs),
                )
            }
        }
    }
}

@Composable
private fun messageFor(state: GameUiState): Message? {
    val hint = state.hint
    val note = state.note
    val lesson = state.lesson
    val upcoming = state.upcoming
    return when {
        hint != null -> Message(hint.line.spoken(), ClocheColors.PressBlue, ClocheIcons.Hint, Mood.THINK, dismiss = true)
        note != null ->
            when (note.tone) {
                Tone.GOOD -> Message(note.line.spoken(), ClocheColors.GoldDeep, ClocheIcons.BellFull, Mood.CHEER)
                Tone.WARN -> Message(note.line.spoken(), ClocheColors.PressRed, ClocheIcons.Alert, Mood.MOCK)
                Tone.INFO -> Message(note.line.spoken(), ClocheColors.PressBlack, null, Mood.HAPPY)
            }
        lesson != null -> Message(stringResource(lesson.text), ClocheColors.PressRed, null, Mood.HAPPY)
        upcoming != null ->
            Message(
                stringResource(Res.string.upcoming, upcoming.level, stringResource(upcoming.label)),
                ClocheColors.PressBlack,
                ClocheIcons.Lock,
                Mood.THINK,
            )
        else -> null
    }
}

private const val NOTE_SIZE = 15
private const val NOTE_LINE = 19

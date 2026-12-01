package dev.kevin.kevcloche.ui.album

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.presentation.album.AlbumUiState
import dev.kevin.kevcloche.presentation.album.AlbumViewModel
import dev.kevin.kevcloche.presentation.album.StageCard
import dev.kevin.kevcloche.resources.Res
import dev.kevin.kevcloche.resources.album_best_streak
import dev.kevin.kevcloche.resources.album_beyond
import dev.kevin.kevcloche.resources.album_locked
import dev.kevin.kevcloche.resources.album_progress
import dev.kevin.kevcloche.resources.album_stamp_done
import dev.kevin.kevcloche.resources.album_stamp_todo
import dev.kevin.kevcloche.resources.album_title
import dev.kevin.kevcloche.resources.back
import dev.kevin.kevcloche.resources.stars
import dev.kevin.kevcloche.ui.components.ClocheIcons
import dev.kevin.kevcloche.ui.components.MenuScaffold
import dev.kevin.kevcloche.ui.components.ProgressPill
import dev.kevin.kevcloche.ui.text.stageName
import dev.kevin.kevcloche.ui.theme.ClocheColors
import dev.kevin.kevcloche.ui.theme.ClocheTheme
import dev.kevin.kevcloche.ui.theme.Dimens
import dev.kevin.kevcloche.ui.theme.Spacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AlbumScreen(viewModel: AlbumViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AlbumScreenContent(state, viewModel::onBack)
}

/**
 * Le carnet de tournée : une page par coin du village, tamponnée quand ses dix scènes sont gagnées,
 * puis le cabinet des bizarreries, où chaque anomalie déjà trouvée garde son étiquette.
 */
@Composable
fun AlbumScreenContent(
    state: AlbumUiState,
    onBack: () -> Unit,
) {
    MenuScaffold(stringResource(Res.string.album_title), stringResource(Res.string.back), onBack, "ecran-carnet") {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.m),
        ) {
            Text(
                pluralStringResource(Res.plurals.stars, state.stars, state.stars) + " · " +
                    pluralStringResource(Res.plurals.album_best_streak, state.bestStreak, state.bestStreak),
                style = ClocheTheme.type.bodyStrong,
            )
            state.stages.forEach { Stage(it) }
            if (state.beyond > 0) {
                Text(pluralStringResource(Res.plurals.album_beyond, state.beyond, state.beyond), style = ClocheTheme.type.body)
            }
            CabinetSection(state.cabinet)
        }
    }
}

@Composable
private fun Stage(card: StageCard) {
    val reached = card.won > 0 || card.current
    val shape = RoundedCornerShape(Dimens.cardRadius)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (reached) ClocheColors.Paper else ClocheColors.CreamDeep)
            .border(Dimens.border, if (card.current) ClocheColors.Action else ClocheColors.Line, shape)
            .padding(Spacing.m)
            .testTag("coin-${card.index}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.m),
    ) {
        Stamp(card)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(stringResource(stageName(card.index)), style = ClocheTheme.type.heading)
            if (reached) {
                ProgressPill(card.won / Campaign.STAGE.toFloat(), Modifier.fillMaxWidth())
                Text(
                    stringResource(Res.string.album_progress, card.won, Campaign.STAGE) + " · " +
                        pluralStringResource(Res.plurals.stars, card.stars, card.stars),
                    style = ClocheTheme.type.label,
                )
            } else {
                Text(stringResource(Res.string.album_locked, card.index * Campaign.STAGE + 1), style = ClocheTheme.type.label)
            }
        }
    }
}

/** Le tampon du coin du village : une cloche à l'encre de sa couleur une fois gagné, un cadenas sinon. */
@Composable
private fun Stamp(card: StageCard) {
    val ink = Color(STAMP_INKS[card.index % STAMP_INKS.size])
    val label = stringResource(if (card.stamped) Res.string.album_stamp_done else Res.string.album_stamp_todo)
    Box(Modifier.size(Dimens.stamp).semantics { contentDescription = label }, contentAlignment = Alignment.Center) {
        if (card.stamped) {
            Canvas(Modifier.size(Dimens.stamp).rotate(STAMP_TILT).clearAndSetSemantics {}) {
                val r = size.minDimension / 2
                val c = Offset(size.width / 2, size.height / 2)
                drawCircle(ink, r * OUTER, c, style = Stroke(r * RING))
                drawCircle(ink, r * INNER, c, style = Stroke(r * THIN))
                // La cloche du village, au milieu du tampon.
                val bell = Path()
                bell.moveTo(c.x - r * BELL_W, c.y + r * BELL_FOOT)
                bell.quadraticTo(c.x - r * BELL_W, c.y - r * BELL_TOP, c.x, c.y - r * BELL_TOP)
                bell.quadraticTo(c.x + r * BELL_W, c.y - r * BELL_TOP, c.x + r * BELL_W, c.y + r * BELL_FOOT)
                bell.close()
                drawPath(bell, ink, style = Stroke(r * RING))
                drawCircle(ink, r * CLAPPER, Offset(c.x, c.y + r * BELL_FOOT + r * CLAPPER))
            }
        } else {
            Icon(ClocheIcons.Lock, contentDescription = null, tint = ClocheColors.InkFaint, modifier = Modifier.size(Dimens.icon))
        }
    }
}

private val STAMP_INKS = listOf(0xFFB5602F, 0xFF4F6B70, 0xFFC0587A, 0xFF3D7A3A, 0xFF2F6FA8, 0xFF5A3D8C)
private const val STAMP_TILT = -12f
private const val BELL_W = 0.34f
private const val BELL_TOP = 0.42f
private const val BELL_FOOT = 0.22f
private const val CLAPPER = 0.09f
private const val OUTER = 0.9f
private const val INNER = 0.72f
private const val RING = 0.1f
private const val THIN = 0.04f

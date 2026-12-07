package dev.kevin.kevcloche.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import dev.kevin.kevcloche.ui.theme.ClocheColors
import dev.kevin.kevcloche.ui.theme.ClocheTheme
import dev.kevin.kevcloche.ui.theme.Dimens
import dev.kevin.kevcloche.ui.theme.Spacing

/** Fond de tous les écrans : le papier journal, contenu dans la zone sûre. */
@Composable
fun ScreenBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier
            .fillMaxSize()
            .background(ClocheColors.Newsprint)
            .safeDrawingPadding(),
        content = content,
    )
}

/**
 * Une coupure de presse : le support des textes hors de la scène. Papier journal à angles vifs, cerclé
 * d'un filet noir, avec le trait gras du haut d'un article.
 */
@Composable
fun Panel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .background(ClocheColors.Newsprint)
            .drawBehind { clipping() }
            .padding(start = Spacing.l, end = Spacing.l, bottom = Spacing.l, top = Spacing.l + Dimens.ruleThick),
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
        content = content,
    )
}

/** Le filet du cadre et le trait gras du haut d'une coupure. */
private fun DrawScope.clipping() {
    val line = Dimens.rule.toPx()
    drawRect(ClocheColors.PressBlack, Offset(line / 2, line / 2), Size(size.width - line, size.height - line), style = Stroke(line))
    drawRect(ClocheColors.PressBlack, Offset.Zero, Size(size.width, Dimens.ruleThick.toPx()))
}

/**
 * Écran secondaire (réglages, carnet) : une page intérieure du journal. Encadré de retour, titre de
 * rubrique en Abril Fatface, double filet, puis le contenu centré de largeur bornée.
 */
@Composable
fun MenuScaffold(
    title: String,
    backLabel: String,
    onBack: () -> Unit,
    tag: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    ScreenBackground(Modifier.testTag(tag)) {
        Column(Modifier.fillMaxSize().padding(horizontal = Spacing.l)) {
            Row(
                Modifier.fillMaxWidth().height(Dimens.topBar),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.m),
            ) {
                FramedIconButton(ClocheIcons.Back, backLabel, onBack, Modifier.testTag("retour"))
                Text(
                    title,
                    style = ClocheTheme.type.title.copy(fontSize = MENU_TITLE.sp, lineHeight = MENU_TITLE_LINE.sp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
            }
            DoubleRule(Modifier.padding(bottom = Spacing.m))
            Column(
                Modifier.widthIn(max = Dimens.contentMaxWidth).fillMaxWidth().align(Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(Spacing.m),
                content = content,
            )
        }
    }
}

/**
 * Rangée d'étoiles : [count] imprimées en rouge sur [of]. La couleur n'est pas seule à parler : les
 * étoiles à gagner ne sont qu'une trame claire.
 */
@Composable
fun StarRow(
    count: Int,
    modifier: Modifier = Modifier,
    of: Int = MAX_STARS,
    size: Dp = Dimens.star,
) {
    Row(modifier.clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
        repeat(of) { i ->
            Icon(
                ClocheIcons.Star,
                contentDescription = null,
                tint = if (i < count) ClocheColors.PressRed else ClocheColors.PressFaint,
                modifier = Modifier.size(size),
            )
        }
    }
}

/**
 * Le compte vers le prochain numéro (le coffre) : une page par scène, noircie d'encre une fois gagnée,
 * à peine tramée tant qu'elle reste à faire. Le texte qui l'accompagne porte le sens.
 */
@Composable
fun PageTally(
    done: Int,
    of: Int,
    modifier: Modifier = Modifier,
) {
    Row(modifier.clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(Dimens.pageGap)) {
        repeat(of) { i ->
            val printed = i < done
            Box(
                Modifier.size(Dimens.pageWidth, Dimens.pageHeight).drawBehind {
                    val fold = size.width * FOLD
                    val line = Dimens.rule.toPx()
                    if (printed) {
                        drawRect(ClocheColors.PressBlack)
                        // Le coin corné, réservé en papier.
                        drawRect(ClocheColors.Newsprint, Offset(size.width - fold, 0f), Size(fold, fold))
                        drawRect(ClocheColors.PressRed, Offset(line * 2, size.height * LINE_AT), Size(size.width - line * 4, line * 2))
                    } else {
                        drawRect(ClocheColors.PressFaint, style = Stroke(line * 2))
                    }
                },
            )
        }
    }
}

const val MAX_STARS = 3
private const val FOLD = 0.35f
private const val MENU_TITLE = 24
private const val MENU_TITLE_LINE = 26
private const val LINE_AT = 0.55f

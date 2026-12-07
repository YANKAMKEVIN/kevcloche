package dev.kevin.kevcloche.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import dev.kevin.kevcloche.resources.Res
import dev.kevin.kevcloche.resources.app_title
import dev.kevin.kevcloche.ui.components.DoubleRule
import dev.kevin.kevcloche.ui.components.Rule
import dev.kevin.kevcloche.ui.theme.ClocheColors
import dev.kevin.kevcloche.ui.theme.ClocheTheme
import dev.kevin.kevcloche.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource

/**
 * Le bandeau du journal : le nom « Ça cloche » en Abril Fatface, imprimé en noir sur sa plaque rouge
 * décalée de [shift] (qui se recale à l'ouverture), entre ses filets, avec la ligne du numéro dessous
 * (« N° 12 · Le Marché »). Le nom est le titre de l'écran, lu d'un seul tenant.
 */
@Composable
fun Masthead(
    dateline: String,
    shift: () -> Dp,
    modifier: Modifier = Modifier,
    style: TextStyle = ClocheTheme.type.masthead,
) {
    val title = stringResource(Res.string.app_title).replace('\n', ' ')
    Column(
        modifier.fillMaxWidth().testTag("bandeau"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Rule()
        Box(contentAlignment = Alignment.Center) {
            Text(
                title,
                style = style.copy(color = ClocheColors.PressRed),
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier =
                    Modifier
                        .offset {
                            val px = shift().roundToPx()
                            IntOffset(px, px)
                        }.clearAndSetSemantics {},
            )
            Text(title, style = style, textAlign = TextAlign.Center, maxLines = 1, modifier = Modifier.semantics { heading() })
        }
        Rule()
        Text(dateline, style = ClocheTheme.type.kicker, textAlign = TextAlign.Center, maxLines = 1)
        DoubleRule()
    }
}

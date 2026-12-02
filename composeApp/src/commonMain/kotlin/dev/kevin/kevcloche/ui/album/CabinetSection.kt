package dev.kevin.kevcloche.ui.album

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.kevin.kevcloche.domain.text.Cabinet
import dev.kevin.kevcloche.resources.Res
import dev.kevin.kevcloche.resources.cabinet_empty
import dev.kevin.kevcloche.resources.cabinet_pitch
import dev.kevin.kevcloche.resources.cabinet_shelf
import dev.kevin.kevcloche.resources.cabinet_title
import dev.kevin.kevcloche.ui.text.label
import dev.kevin.kevcloche.ui.theme.ClocheColors
import dev.kevin.kevcloche.ui.theme.ClocheTheme
import dev.kevin.kevcloche.ui.theme.Dimens
import dev.kevin.kevcloche.ui.theme.Spacing
import dev.kevin.kit.ui.i18n.LocalAppLanguage
import org.jetbrains.compose.resources.stringResource

/**
 * Le cabinet des bizarreries : une étagère par famille d'anomalies, avec le compte (vues / total) et
 * l'étiquette de chacune déjà trouvée. Celles qui restent ne sont pas nommées : à toi de les débusquer.
 */
@Composable
fun CabinetSection(shelves: List<Cabinet.Shelf>) {
    Column(Modifier.fillMaxWidth().testTag("cabinet"), verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        Text(
            stringResource(Res.string.cabinet_title),
            style = ClocheTheme.type.heading,
            modifier = Modifier.padding(top = Spacing.s).semantics { heading() },
        )
        Text(stringResource(Res.string.cabinet_pitch), style = ClocheTheme.type.body)
        shelves.forEach { Shelf(it) }
    }
}

@Composable
private fun Shelf(shelf: Cabinet.Shelf) {
    val shape = RoundedCornerShape(Dimens.cardRadius)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(ClocheColors.Paper)
            .border(Dimens.border, if (shelf.seen.size == shelf.total) ClocheColors.Gold else ClocheColors.Line, shape)
            .padding(Spacing.m)
            .testTag("etagere-${shelf.family.name.lowercase()}"),
        verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
    ) {
        Text(
            stringResource(Res.string.cabinet_shelf, stringResource(shelf.family.label), shelf.seen.size, shelf.total),
            style = ClocheTheme.type.bodyStrong,
        )
        if (shelf.seen.isEmpty()) {
            Text(stringResource(Res.string.cabinet_empty), style = ClocheTheme.type.label)
        } else {
            val language = LocalAppLanguage.current
            Text(shelf.seen.joinToString(" · ") { Cabinet.title(it, language) }, style = ClocheTheme.type.body)
        }
    }
}

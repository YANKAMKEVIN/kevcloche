package dev.kevin.kevcloche.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.kevin.kevcloche.resources.Res
import dev.kevin.kevcloche.resources.abril_fatface
import dev.kevin.kevcloche.resources.nunito_bold
import dev.kevin.kevcloche.resources.nunito_extrabold
import dev.kevin.kevcloche.resources.nunito_regular
import dev.kevin.kit.ui.i18n.LocalAppLanguage
import dev.kevin.kit.ui.i18n.scriptAware
import org.jetbrains.compose.resources.Font

/**
 * Typographie de la page de journal : Abril Fatface, le didone à fort contraste des gros titres,
 * pour le bandeau du journal, les titres, les coupons et les chiffres ; Nunito pour le texte courant.
 * Hors écriture latine, la police du système prend le relais (en gras pour garder la hiérarchie).
 */
@Immutable
data class ClocheTypography(
    /** Le nom du journal, dans son bandeau : toujours en Abril Fatface (le nom reste en français). */
    val masthead: TextStyle,
    /** Gros titre d'une page (victoire). */
    val display: TextStyle,
    val title: TextStyle,
    val heading: TextStyle,
    val button: TextStyle,
    val number: TextStyle,
    /** Surtitre de rubrique, en petites capitales espacées. */
    val kicker: TextStyle,
    val body: TextStyle,
    val bodyStrong: TextStyle,
    val label: TextStyle,
    val caption: TextStyle,
)

@Composable
fun clocheTypography(): ClocheTypography {
    val abril = FontFamily(Font(Res.font.abril_fatface, FontWeight.Normal))
    val sansLatin =
        FontFamily(
            Font(Res.font.nunito_regular, FontWeight.Normal),
            Font(Res.font.nunito_bold, FontWeight.Bold),
            Font(Res.font.nunito_extrabold, FontWeight.ExtraBold),
        )
    val headlineFamily = scriptAware(abril)
    // Abril Fatface n'a qu'une graisse, déjà noire ; la police du système, elle, doit passer en gras.
    val headlineWeight = if (LocalAppLanguage.current.usesLatinScript) FontWeight.Normal else FontWeight.Bold
    val sans = scriptAware(sansLatin)

    fun headline(
        size: Int,
        line: Int,
    ) = TextStyle(
        fontFamily = headlineFamily,
        fontWeight = headlineWeight,
        fontSize = size.sp,
        lineHeight = line.sp,
        color = ClocheColors.PressBlack,
    )
    return ClocheTypography(
        masthead = TextStyle(fontFamily = abril, fontSize = 50.sp, lineHeight = 56.sp, color = ClocheColors.PressBlack),
        display = headline(DISPLAY, DISPLAY_LINE),
        title = headline(TITLE, TITLE_LINE),
        heading = headline(HEADING, HEADING_LINE),
        button = headline(BUTTON, BUTTON_LINE),
        number = headline(NUMBER, NUMBER_LINE),
        kicker =
            TextStyle(
                fontFamily = sans,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                letterSpacing = 1.4.sp,
                color = ClocheColors.PressBlack,
            ),
        body =
            TextStyle(
                fontFamily = sans,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                color = ClocheColors.PressBlack,
            ),
        bodyStrong =
            TextStyle(
                fontFamily = sans,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                color = ClocheColors.PressBlack,
            ),
        label =
            TextStyle(
                fontFamily = sans,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                color = ClocheColors.PressGrey,
            ),
        caption =
            TextStyle(
                fontFamily = sans,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                color = ClocheColors.PressGrey,
            ),
    )
}

private const val DISPLAY = 38
private const val DISPLAY_LINE = 42
private const val TITLE = 28
private const val TITLE_LINE = 32
private const val HEADING = 20
private const val HEADING_LINE = 24
private const val BUTTON = 22
private const val BUTTON_LINE = 26
private const val NUMBER = 20
private const val NUMBER_LINE = 24

val LocalClocheTypography = staticCompositionLocalOf<ClocheTypography> { error("ClocheTheme absent") }

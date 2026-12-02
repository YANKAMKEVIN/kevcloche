package dev.kevin.kevcloche.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.kevin.kevcloche.resources.Res
import dev.kevin.kevcloche.resources.fredoka_bold
import dev.kevin.kevcloche.resources.fredoka_semibold
import dev.kevin.kevcloche.resources.nunito_bold
import dev.kevin.kevcloche.resources.nunito_extrabold
import dev.kevin.kevcloche.resources.nunito_regular
import dev.kevin.kit.ui.i18n.scriptAware
import org.jetbrains.compose.resources.Font

/**
 * Typographie : Fredoka, ronde et grasse, pour les titres, les boutons et les chiffres ;
 * Nunito pour le texte. Échelle courte : six tailles.
 */
@Immutable
data class ClocheTypography(
    /** Titres d'émotion (victoire, échec, logo) : dessinés avec contour et relief. */
    val display: TextStyle,
    val title: TextStyle,
    val heading: TextStyle,
    val button: TextStyle,
    val number: TextStyle,
    val body: TextStyle,
    val bodyStrong: TextStyle,
    val label: TextStyle,
    val caption: TextStyle,
)

@Composable
fun clocheTypography(): ClocheTypography {
    val roundLatin =
        FontFamily(
            Font(Res.font.fredoka_semibold, FontWeight.SemiBold),
            Font(Res.font.fredoka_bold, FontWeight.Bold),
        )
    val sansLatin =
        FontFamily(
            Font(Res.font.nunito_regular, FontWeight.Normal),
            Font(Res.font.nunito_bold, FontWeight.Bold),
            Font(Res.font.nunito_extrabold, FontWeight.ExtraBold),
        )
    val round = scriptAware(roundLatin)
    val sans = scriptAware(sansLatin)
    return ClocheTypography(
        display =
            TextStyle(
                fontFamily = round,
                fontWeight = FontWeight.Bold,
                fontSize = 40.sp,
                lineHeight = 44.sp,
                color = ClocheColors.Gold,
            ),
        title = TextStyle(fontFamily = round, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 32.sp, color = ClocheColors.Ink),
        heading =
            TextStyle(
                fontFamily = round,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                lineHeight = 24.sp,
                color = ClocheColors.Ink,
            ),
        button = TextStyle(fontFamily = round, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = ClocheColors.White),
        number = TextStyle(fontFamily = round, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = ClocheColors.Ink),
        body = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 22.sp, color = ClocheColors.Ink),
        bodyStrong =
            TextStyle(
                fontFamily = sans,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                color = ClocheColors.Ink,
            ),
        label =
            TextStyle(
                fontFamily = sans,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                color = ClocheColors.InkSoft,
            ),
        caption =
            TextStyle(
                fontFamily = sans,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                color = ClocheColors.InkSoft,
            ),
    )
}

val LocalClocheTypography = staticCompositionLocalOf<ClocheTypography> { error("ClocheTheme absent") }

package dev.kevin.kevcloche.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/** Thème du jeu : papier journal, encre noire, rouge et bleu d'imprimerie ; Material 3 pour les composants système. */
@Composable
fun ClocheTheme(content: @Composable () -> Unit) {
    val scheme =
        lightColorScheme(
            primary = ClocheColors.PressBlue,
            onPrimary = ClocheColors.Newsprint,
            secondary = ClocheColors.PressRed,
            onSecondary = ClocheColors.Newsprint,
            background = ClocheColors.Newsprint,
            onBackground = ClocheColors.PressBlack,
            surface = ClocheColors.Newsprint,
            onSurface = ClocheColors.PressBlack,
            surfaceVariant = ClocheColors.NewsprintDeep,
            onSurfaceVariant = ClocheColors.PressGrey,
            outline = ClocheColors.PressBlack,
            error = ClocheColors.PressRed,
        )
    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(LocalClocheTypography provides clocheTypography(), content = content)
    }
}

/** Accès court aux styles du jeu : `ClocheTheme.type.title`. */
object ClocheTheme {
    val type: ClocheTypography
        @Composable @ReadOnlyComposable
        get() = LocalClocheTypography.current
}

package dev.kevin.kevcloche.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/** Thème du jeu : crème, encre brune, indigo pour agir ; Material 3 pour les composants système. */
@Composable
fun ClocheTheme(content: @Composable () -> Unit) {
    val scheme =
        lightColorScheme(
            primary = ClocheColors.Action,
            onPrimary = ClocheColors.White,
            secondary = ClocheColors.Gold,
            onSecondary = ClocheColors.Ink,
            background = ClocheColors.Cream,
            onBackground = ClocheColors.Ink,
            surface = ClocheColors.Paper,
            onSurface = ClocheColors.Ink,
            surfaceVariant = ClocheColors.CreamDeep,
            onSurfaceVariant = ClocheColors.InkSoft,
            outline = ClocheColors.Line,
            error = ClocheColors.Danger,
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

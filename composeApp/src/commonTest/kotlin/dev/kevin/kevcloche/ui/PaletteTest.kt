package dev.kevin.kevcloche.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import dev.kevin.kevcloche.scene.ColorMath
import dev.kevin.kevcloche.scene.Palette
import dev.kevin.kevcloche.ui.theme.ClocheColors
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * L'interface peint avec la palette vérifiée par les tests du moteur (contraste WCAG, daltonismes) :
 * on contrôle ici qu'elle n'en a pas dévié, et les contrastes propres à l'écran.
 */
class PaletteTest {
    private fun argb(c: Color): Long = c.toArgb().toLong() and 0xFFFFFFFFL

    @Test
    fun `les couleurs de l'interface sont celles de la palette verifiee`() {
        assertEquals(Palette.CREAM, argb(ClocheColors.Cream))
        assertEquals(Palette.INK, argb(ClocheColors.Ink))
        assertEquals(Palette.ACTION, argb(ClocheColors.Action))
        assertEquals(Palette.GOLD, argb(ClocheColors.Gold))
        assertEquals(Palette.DANGER, argb(ClocheColors.Danger))
        assertEquals(Palette.GOLD_DEEP, argb(ClocheColors.GoldDeep))
    }

    @Test
    fun `textes de l'ecran - encre sur papier - blanc sur l'action - rouge des fausses alertes sur papier`() {
        val pairs =
            listOf(
                "encre sur jaune" to (ClocheColors.Ink to ClocheColors.Gold),
                "blanc sur le contour du bouton" to (ClocheColors.White to ClocheColors.ActionDeep),
                "fausse alerte sur papier" to (ClocheColors.Danger to ClocheColors.Paper),
                "encre sur crème foncée" to (ClocheColors.Ink to ClocheColors.CreamDeep),
            )
        pairs.forEach { (name, colors) ->
            val ratio = ColorMath.contrast(argb(colors.first), argb(colors.second))
            assertTrue(ratio >= TEXT_CONTRAST, "$name : $ratio")
        }
    }

    private companion object {
        const val TEXT_CONTRAST = 4.5
    }
}

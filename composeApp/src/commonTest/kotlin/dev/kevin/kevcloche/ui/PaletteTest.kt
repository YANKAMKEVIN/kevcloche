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

    @Test
    fun `la page de journal - textes en noir gris ou bleu sur papier journal - papier reserve dans le noir`() {
        val pairs =
            listOf(
                "encre noire sur papier journal" to (ClocheColors.PressBlack to ClocheColors.Newsprint),
                "légende grise sur papier journal" to (ClocheColors.PressGrey to ClocheColors.Newsprint),
                "bleu d'imprimerie sur papier journal" to (ClocheColors.PressBlue to ClocheColors.Newsprint),
                "papier réservé dans le bandeau noir de la rubrique" to (ClocheColors.Newsprint to ClocheColors.PressBlack),
                "renvoi en papier sur le voile d'encre" to (ClocheColors.Newsprint to ClocheColors.PressScrimSolid),
                "encre noire sur page à l'ombre" to (ClocheColors.PressBlack to ClocheColors.NewsprintDeep),
                "légende grise sur page à l'ombre" to (ClocheColors.PressGrey to ClocheColors.NewsprintDeep),
            )
        pairs.forEach { (name, colors) ->
            val ratio = ColorMath.contrast(argb(colors.first), argb(colors.second))
            assertTrue(ratio >= TEXT_CONTRAST, "$name : $ratio")
        }
    }

    @Test
    fun `les signes imprimes se detachent du papier - le rouge ne sert qu'aux signes`() {
        val pairs =
            listOf(
                "étoile rouge et cadre rouge du coupon" to ClocheColors.PressRed,
                "filet noir" to ClocheColors.PressBlack,
                "plaque bleue" to ClocheColors.PressBlue,
                "cloche trouvée" to ClocheColors.GoldDeep,
            )
        pairs.forEach { (name, color) ->
            val ratio = ColorMath.contrast(argb(color), argb(ClocheColors.Newsprint))
            assertTrue(ratio >= SIGN_CONTRAST, "$name : $ratio")
        }
    }

    private companion object {
        const val TEXT_CONTRAST = 4.5
        const val SIGN_CONTRAST = 3.0
    }
}

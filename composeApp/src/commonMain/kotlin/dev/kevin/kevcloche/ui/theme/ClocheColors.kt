package dev.kevin.kevcloche.ui.theme

import androidx.compose.ui.graphics.Color
import dev.kevin.kevcloche.scene.Palette

/**
 * Palette de l'interface. Le village, Jaco et les signes des règles gardent la palette du moteur
 * ([Palette], vérifiée par ses tests : or pour ce qui est trouvé, rouge brique pour les fausses alertes,
 * la forme doublant toujours la couleur). Tout l'habillage, lui, est imprimé comme une page de journal
 * en deux couleurs : papier journal, encre noire, un rouge et un bleu d'imprimerie.
 */
object ClocheColors {
    val Cream = Color(Palette.CREAM)
    val CreamDeep = Color(Palette.CREAM_DEEP)
    val Line = Color(Palette.LINE)
    val Paper = Color(Palette.PAPER)
    val Ink = Color(Palette.INK)
    val InkSoft = Color(Palette.INK_SOFT)
    val InkFaint = Color(Palette.INK_FAINT)
    val Action = Color(Palette.ACTION)
    val ActionLight = Color(Palette.ACTION_LIGHT)
    val ActionDeep = Color(Palette.ACTION_DEEP)
    val Gold = Color(Palette.GOLD)
    val GoldDeep = Color(Palette.GOLD_DEEP)
    val Danger = Color(Palette.DANGER)
    val White = Color(Palette.WHITE)
    val Shadow = Color(Palette.SHADOW)
    val Scrim = Color(Palette.SCRIM)

    /** Le papier journal : fond de toutes les pages et des coupures. */
    val Newsprint = Color(0xFFF3EEE2)

    /** Papier journal resté à l'ombre (pages encore fermées du carnet). */
    val NewsprintDeep = Color(0xFFE4DCCB)

    /** L'encre noire du texte et des filets. */
    val PressBlack = Color(0xFF1A1A1A)

    /** Encre grise des légendes (noir tramé). */
    val PressGrey = Color(0xFF4F4A42)

    /** Encre tramée claire : cases vides, étoiles à gagner (jamais pour un texte). */
    val PressFaint = Color(0x521A1A1A)

    /** Première couleur d'imprimerie : l'action, l'alerte, le titre d'une rubrique. */
    val PressRed = Color(0xFFD23B2E)

    /** Deuxième couleur d'imprimerie : la loupe, les indices, ce qu'on règle. */
    val PressBlue = Color(0xFF1F4E8C)

    /** Voile d'encre posé sur la page sous une fenêtre. */
    val PressScrim = Color(0xC71A1A1A)

    /** Le voile au plus clair (sur un ciel blanc) : sert à mesurer le contraste du texte posé dessus. */
    val PressScrimSolid = Color(0xFF4C4B48)
}

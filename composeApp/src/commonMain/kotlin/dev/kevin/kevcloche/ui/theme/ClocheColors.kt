package dev.kevin.kevcloche.ui.theme

import androidx.compose.ui.graphics.Color
import dev.kevin.kevcloche.scene.Palette

/**
 * Palette de l'interface, tirée de [Palette] (vérifiée par les tests du moteur) : fond crème, encre
 * brune, une seule couleur d'action (le vert perroquet), l'or pour ce qui est trouvé (cercle, cloche), le
 * rouge pour les fausses alertes (croix) : la forme double toujours la couleur.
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

}

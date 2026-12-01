package dev.kevin.kevcloche.ui.theme

import androidx.compose.ui.graphics.Color
import dev.kevin.kevcloche.scene.Palette

/**
 * Palette de l'interface, tirée de [Palette] (vérifiée par les tests du moteur) : fond crème, encre
 * brune, une seule couleur d'action (l'indigo), l'or pour ce qui est trouvé, le rouge pour ce qui
 * tombe à côté. Chaque témoin a sa couleur, mais aussi sa forme et son initiale.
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

    /** Badge du témoin [w] et couleur de son initiale. */
    fun badge(w: Int): Color = Color(Palette.BADGES[w.mod(Palette.BADGES.size)])

    fun badgeGlyph(w: Int): Color = Color(Palette.BADGE_GLYPHS[w.mod(Palette.BADGE_GLYPHS.size)])
}

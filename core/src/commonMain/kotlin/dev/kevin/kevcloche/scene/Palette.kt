package dev.kevin.kevcloche.scene

/**
 * Palette du jeu (ARGB), partagée par l'interface et vérifiée par les tests du moteur : fond crème,
 * encre brune, une seule couleur d'action (le vert du perroquet), l'or des cloches pour ce qui est
 * trouvé, le rouge brique pour les fausses alertes. Trouvé et raté ont aussi leur forme : un cercle
 * et une cloche pleine d'un côté, une croix et une plume barrée de l'autre.
 */
object Palette {
    const val CREAM = 0xFFFCF3DF
    const val CREAM_DEEP = 0xFFF3E2C0
    const val LINE = 0xFFDDC79F
    const val PAPER = 0xFFFFFDF6
    const val INK = 0xFF3A2414
    const val INK_SOFT = 0xFF6A4A33
    const val INK_FAINT = 0x666A4A33
    const val ACTION = 0xFF19692F
    const val ACTION_LIGHT = 0xFF3FA35E
    const val ACTION_DEEP = 0xFF145229
    const val GOLD = 0xFFF2B33D
    const val GOLD_DEEP = 0xFFB97A0E
    const val DANGER = 0xFFC23B2A
    const val WHITE = 0xFFFFFFFF
    const val SHADOW = 0x33301808
    const val SCRIM = 0xB8241406

    /** Opaque équivalent du voile, pour mesurer le contraste du texte posé dessus. */
    const val SCRIM_SOLID = 0xFF241406

    /** Les couleurs qui portent une règle à l'écran : trouvé (or) et fausse alerte (rouge). */
    val RULE_COLORS: List<Long> = listOf(GOLD, DANGER)
}

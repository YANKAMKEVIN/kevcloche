package dev.kevin.kevcloche.scene

/**
 * Palette du jeu (ARGB), partagée par l'interface et vérifiée par les tests du moteur : fond crème,
 * encre brune, une seule couleur d'action (l'indigo des teinturières), l'or pour ce qui est trouvé,
 * le rouge pour ce qui tombe à côté. Les trois témoins ont chacun leur couleur, leur forme et leur initiale.
 */
object Palette {
    const val CREAM = 0xFFFBF1DE
    const val CREAM_DEEP = 0xFFF1E0BF
    const val LINE = 0xFFDCC49A
    const val PAPER = 0xFFFFFCF5
    const val INK = 0xFF3B2414
    const val INK_SOFT = 0xFF684832
    const val INK_FAINT = 0x66684832
    const val ACTION = 0xFF2D4FA3
    const val ACTION_LIGHT = 0xFF5C7FD6
    const val ACTION_DEEP = 0xFF1D3577
    const val GOLD = 0xFFF2B33D
    const val GOLD_DEEP = 0xFFC98712
    const val DANGER = 0xFFC8432C
    const val WHITE = 0xFFFFFFFF
    const val SHADOW = 0x33301808
    const val SCRIM = 0xB8241406

    /** Opaque équivalent du voile, pour mesurer le contraste du texte posé dessus. */
    const val SCRIM_SOLID = 0xFF241406

    /** Couleur du badge de chaque témoin (orange, sarcelle, bordeaux). */
    val BADGES: List<Long> = listOf(0xFFE0822E, 0xFF2A9D8F, 0xFF8F2D56)

    /** Couleur de l'initiale sur chaque badge. */
    val BADGE_GLYPHS: List<Long> = listOf(INK, INK, WHITE)
}

/** Forme du badge de chaque témoin : la couleur n'est jamais seule à le désigner. */
enum class BadgeShape { CIRCLE, SQUARE, DIAMOND }

fun badgeShape(witness: Int): BadgeShape = BadgeShape.entries[witness.mod(BadgeShape.entries.size)]

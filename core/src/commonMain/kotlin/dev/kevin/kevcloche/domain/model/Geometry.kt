package dev.kevin.kevcloche.domain.model

/**
 * Rectangle dans le repère de la scène ([Scene.WIDTH] x [Scene.HEIGHT], y vers le bas), donné par son
 * centre. C'est à la fois la place du dessin et la cible tactile.
 */
data class Box(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
) {
    val left: Float get() = x - w / 2
    val right: Float get() = x + w / 2
    val top: Float get() = y - h / 2
    val bottom: Float get() = y + h / 2

    fun contains(
        px: Float,
        py: Float,
    ): Boolean = px >= left && px <= right && py >= top && py <= bottom

    /** Les deux rectangles se touchent, ou s'approchent à moins de [margin]. */
    fun overlaps(
        o: Box,
        margin: Float = 0f,
    ): Boolean = left < o.right + margin && o.left < right + margin && top < o.bottom + margin && o.top < bottom + margin

    /** Entièrement dans la scène. */
    val inside: Boolean get() = left >= 0f && top >= 0f && right <= Scene.WIDTH && bottom <= Scene.HEIGHT

    companion object {
        /** Rectangle posé au sol : centré en [x], le bas à [bottom]. */
        fun standing(
            x: Float,
            bottom: Float,
            w: Float,
            h: Float,
        ): Box = Box(x, bottom - h / 2, w, h)
    }
}

/** Un cercle dans le repère de la scène (la loupe de l'indice). */
data class Circle(
    val x: Float,
    val y: Float,
    val r: Float,
) {
    fun contains(
        px: Float,
        py: Float,
    ): Boolean = (px - x) * (px - x) + (py - y) * (py - y) <= r * r

    /** Les quatre coins de [box] sont dans le cercle. */
    fun covers(box: Box): Boolean =
        contains(box.left, box.top) && contains(box.right, box.top) && contains(box.left, box.bottom) && contains(box.right, box.bottom)
}

/** Le repère de la scène : un tableau en portrait, un peu plus haut que large. */
object Scene {
    const val WIDTH = 100f
    const val HEIGHT = 125f

    /** Ligne d'horizon : le bas des maisons et des arbres du fond. */
    const val HORIZON = 62f

    /** Bas de la bande du ciel : rien de ce qui vole ne descend plus bas. */
    const val SKY_BOTTOM = 30f

    /** Le sol commence juste sous l'horizon. */
    const val GROUND_TOP = 64f

    /**
     * Côté minimal d'une cible tactile, en unités. La scène fait au moins [MIN_WIDTH_DP] de large sur le
     * plus petit téléphone visé : 14 unités y valent 44,8 dp, au-dessus des 44 dp exigés.
     */
    const val MIN_TARGET = 14f

    /** Largeur minimale de la scène à l'écran, en dp. */
    const val MIN_WIDTH_DP = 320f

    /** Cible tactile minimale exigée, en dp. */
    const val TOUCH_DP = 44f

    /** Écart minimal entre deux éléments : jamais deux cibles collées. */
    const val GAP = 1.5f
}

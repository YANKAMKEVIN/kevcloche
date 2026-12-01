package dev.kevin.kevcloche.scene

import dev.kevin.kevcloche.domain.model.Box
import dev.kevin.kevcloche.domain.model.Circle
import dev.kevin.kevcloche.domain.model.Scene
import dev.kevin.kevcloche.domain.model.Village
import kotlin.math.min

/** Un rectangle en pixels. */
data class PxRect(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
) {
    val centerX: Float get() = left + width / 2
    val centerY: Float get() = top + height / 2
}

/** Un cercle en pixels (la loupe de l'indice). */
data class PxCircle(
    val x: Float,
    val y: Float,
    val radius: Float,
)

/**
 * Géométrie de la scène pour une surface de [width] x [height] pixels : le tableau
 * ([Scene.WIDTH] x [Scene.HEIGHT]) est centré et le plus grand possible. Toujours au même endroit,
 * quel que soit l'état de la partie.
 */
class SceneGeometry(
    val width: Float,
    val height: Float,
) {
    /** Pixels par unité de scène. */
    val unit: Float = min(width / Scene.WIDTH, height / Scene.HEIGHT)
    val left: Float = (width - unit * Scene.WIDTH) / 2
    val top: Float = (height - unit * Scene.HEIGHT) / 2
    val sceneWidth: Float = unit * Scene.WIDTH
    val sceneHeight: Float = unit * Scene.HEIGHT

    fun x(u: Float): Float = left + u * unit

    fun y(u: Float): Float = top + u * unit

    fun rect(box: Box): PxRect = PxRect(x(box.left), y(box.top), box.w * unit, box.h * unit)

    fun circle(c: Circle): PxCircle = PxCircle(x(c.x), y(c.y), c.r * unit)

    /** L'élément sous le point (px, py), ou `null` (un toucher dans le vide ne compte pas). */
    fun hit(
        village: Village,
        px: Float,
        py: Float,
    ): Int? {
        val u = (px - left) / unit
        val v = (py - top) / unit
        return village.props.indices.lastOrNull { village.props[it].box.contains(u, v) }
    }

    companion object {
        /** Taille en dp de la plus petite cible, pour une scène large de [sceneWidthDp] dp. */
        fun minTargetDp(sceneWidthDp: Float): Float = Scene.MIN_TARGET * sceneWidthDp / Scene.WIDTH
    }
}

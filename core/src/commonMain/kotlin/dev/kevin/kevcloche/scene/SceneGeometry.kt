package dev.kevin.kevcloche.scene

import dev.kevin.kevcloche.domain.model.Box
import dev.kevin.kevcloche.domain.model.Case
import dev.kevin.kevcloche.domain.model.Scene
import kotlin.math.max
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
 * Géométrie de la photo pour une surface de [width] x [height] pixels : le carré de la scène est
 * centré et le plus grand possible. Toujours au même endroit, quel que soit l'état de l'enquête.
 */
class SceneGeometry(
    val width: Float,
    val height: Float,
) {
    /** Pixels par unité de scène. */
    val unit: Float = min(width, height) / Scene.SIZE
    val left: Float = (width - unit * Scene.SIZE) / 2
    val top: Float = (height - unit * Scene.SIZE) / 2
    val size: Float = unit * Scene.SIZE

    fun x(u: Float): Float = left + u * unit

    fun y(u: Float): Float = top + u * unit

    fun rect(box: Box): PxRect = PxRect(x(box.left), y(box.top), box.w * unit, box.h * unit)

    /** L'élément sous le point (px, py), ou `null`. */
    fun hit(
        case: Case,
        px: Float,
        py: Float,
    ): Int? {
        val u = (px - left) / unit
        val v = (py - top) / unit
        return case.items.indices.lastOrNull { case.items[it].box.contains(u, v) }
    }

    /**
     * La loupe de l'indice autour de [box] : un cercle qui le contient, décalé vers le centre de la
     * photo pour ne pas le désigner du doigt.
     */
    fun loupe(box: Box): PxCircle {
        val cx = box.x + (Scene.SIZE / 2 - box.x) * LOUPE_SHIFT
        val cy = box.y + (Scene.SIZE / 2 - box.y) * LOUPE_SHIFT
        val reach = max(box.w, box.h) / 2 + max(kotlin.math.abs(cx - box.x), kotlin.math.abs(cy - box.y))
        val radius = min(reach * LOUPE_GROW, Scene.SIZE / 2)
        return PxCircle(x(cx), y(cy), radius * unit)
    }

    private companion object {
        const val LOUPE_SHIFT = 0.18f
        const val LOUPE_GROW = 1.35f
    }
}

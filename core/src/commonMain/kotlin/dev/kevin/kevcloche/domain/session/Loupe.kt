package dev.kevin.kevcloche.domain.session

import dev.kevin.kevcloche.domain.model.Box
import dev.kevin.kevcloche.domain.model.Circle
import dev.kevin.kevcloche.domain.model.Scene
import kotlin.math.sqrt

/**
 * La loupe de l'indice. La grande loupe couvre toute l'anomalie mais la décale vers le centre de la
 * scène, pour montrer une zone sans désigner l'élément ; la petite se resserre autour de lui.
 */
object Loupe {
    fun wide(box: Box): Circle {
        val half = halfDiagonal(box)
        val r = maxOf(WIDE_MIN, half + WIDE_ROOM)
        return shifted(box, r, r - half - SAFETY)
    }

    fun tight(box: Box): Circle {
        val half = halfDiagonal(box)
        val r = half + TIGHT_ROOM
        return shifted(box, r, (r - half - SAFETY) * TIGHT_SHIFT)
    }

    private fun halfDiagonal(box: Box): Float = sqrt(box.w * box.w + box.h * box.h) / 2

    /** Cercle de rayon [r] autour de [box], décalé de [shift] vers le centre de la scène. */
    private fun shifted(
        box: Box,
        r: Float,
        shift: Float,
    ): Circle {
        val dx = Scene.WIDTH / 2 - box.x
        val dy = CENTER_Y - box.y
        val d = sqrt(dx * dx + dy * dy)
        return if (d < EPSILON) Circle(box.x + shift, box.y, r) else Circle(box.x + dx / d * shift, box.y + dy / d * shift, r)
    }

    private const val WIDE_MIN = 26f
    private const val WIDE_ROOM = 9f
    private const val TIGHT_ROOM = 2f
    private const val TIGHT_SHIFT = 0.5f
    private const val SAFETY = 0.5f
    private const val EPSILON = 0.001f
    private const val CENTER_Y = Scene.HEIGHT / 2
}

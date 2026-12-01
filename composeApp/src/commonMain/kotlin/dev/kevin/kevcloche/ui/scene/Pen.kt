package dev.kevin.kevcloche.ui.scene

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import dev.kevin.kevcloche.scene.SceneGeometry

/**
 * Crayon de la photo : dessine en unités de scène (0..100 sur chaque axe), converties en pixels par
 * [SceneGeometry]. [dim] assombrit les couleurs du décor la nuit (jamais celles des détails à lire).
 */
class Pen(
    val scope: DrawScope,
    val g: SceneGeometry,
    private val dim: Float = 0f,
) {
    val unit: Float get() = g.unit

    fun at(
        x: Float,
        y: Float,
    ) = Offset(g.x(x), g.y(y))

    private fun size(
        w: Float,
        h: Float,
    ) = Size(w * unit, h * unit)

    /** La couleur [c], assombrie pour la nuit si ce crayon est celui du décor. */
    fun tint(c: Color): Color = if (dim <= 0f) c else lerp(c, NIGHT, dim)

    fun rect(
        c: Color,
        left: Float,
        top: Float,
        w: Float,
        h: Float,
        r: Float = 0f,
    ) {
        if (r > 0f) {
            scope.drawRoundRect(tint(c), at(left, top), size(w, h), CornerRadius(r * unit))
        } else {
            scope.drawRect(tint(c), at(left, top), size(w, h))
        }
    }

    fun frame(
        c: Color,
        left: Float,
        top: Float,
        w: Float,
        h: Float,
        r: Float,
        width: Float,
    ) = scope.drawRoundRect(tint(c), at(left, top), size(w, h), CornerRadius(r * unit), style = Stroke(width * unit))

    fun oval(
        c: Color,
        cx: Float,
        cy: Float,
        w: Float,
        h: Float,
    ) = scope.drawOval(tint(c), at(cx - w / 2, cy - h / 2), size(w, h))

    fun circle(
        c: Color,
        cx: Float,
        cy: Float,
        r: Float,
    ) = scope.drawCircle(tint(c), r * unit, at(cx, cy))

    fun ring(
        c: Color,
        cx: Float,
        cy: Float,
        r: Float,
        width: Float,
    ) = scope.drawCircle(tint(c), r * unit, at(cx, cy), style = Stroke(width * unit))

    fun line(
        c: Color,
        x0: Float,
        y0: Float,
        x1: Float,
        y1: Float,
        width: Float,
    ) = scope.drawLine(tint(c), at(x0, y0), at(x1, y1), width * unit, StrokeCap.Round)

    /** Arc de cercle (angles en degrés, 0 à droite, sens horaire). */
    fun arc(
        c: Color,
        cx: Float,
        cy: Float,
        r: Float,
        start: Float,
        sweep: Float,
        width: Float,
    ) = scope.drawArc(
        tint(c),
        start,
        sweep,
        useCenter = false,
        topLeft = at(cx - r, cy - r),
        size = size(r * 2, r * 2),
        style = Stroke(width * unit, cap = StrokeCap.Round),
    )

    /** Polygone plein : [points] alterne x et y. */
    fun poly(
        c: Color,
        vararg points: Float,
    ) {
        val path = Path()
        for (i in points.indices step 2) {
            val p = at(points[i], points[i + 1])
            if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
        }
        path.close()
        scope.drawPath(path, tint(c))
    }

    /** Courbe ouverte (une goutte, un sourire) : de (x0, y0) à (x1, y1) en passant près de (cx, cy). */
    @Suppress("LongParameterList")
    fun curve(
        c: Color,
        x0: Float,
        y0: Float,
        cx: Float,
        cy: Float,
        x1: Float,
        y1: Float,
        width: Float,
    ) {
        val a = at(x0, y0)
        val m = at(cx, cy)
        val b = at(x1, y1)
        val path =
            Path().apply {
                moveTo(a.x, a.y)
                quadraticTo(m.x, m.y, b.x, b.y)
            }
        scope.drawPath(path, tint(c), style = Stroke(width * unit, cap = StrokeCap.Round))
    }

    private companion object {
        val NIGHT = Color(0xFF1A1830)
    }
}

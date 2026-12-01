package dev.kevin.kevcloche.ui.scene

import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.Prop
import dev.kevin.kevcloche.domain.model.Quirk

/** Une chèvre ; cinq pattes si elle cloche (son ombre se dessine à part). */
internal fun Pen.goat(p: Prop) {
    val b = p.box
    val f = p.facing
    val bodyY = b.bottom - 8f
    val legs = if (p.oddity == Oddity.CHEVRE_CINQ_PATTES) listOf(-5.4f, -3f, -0.6f, 2.6f, 5f) else listOf(-5f, -2.6f, 2.6f, 5f)
    for (dx in legs) {
        line(SceneColors.Outline, b.x + dx, bodyY + 2f, b.x + dx, b.bottom - 0.4f, 1.3f)
        line(SceneColors.GoatDark, b.x + dx, bodyY + 2f, b.x + dx, b.bottom - 0.6f, 0.7f)
    }
    oval(SceneColors.Outline, b.x, bodyY, 14.4f, 7f)
    oval(SceneColors.Goat, b.x, bodyY, 13.6f, 6.2f)
    oval(SceneColors.GoatDark, b.x - f * 2f, bodyY - 1f, 4f, 2.4f)
    line(SceneColors.Outline, b.x - f * 6.8f, bodyY - 1.5f, b.x - f * 8f, bodyY - 3.4f, 0.7f)
    // Tête, cornes, barbiche.
    val hx = b.x + f * 7.4f
    val hy = bodyY - 3.6f
    oval(SceneColors.Outline, hx, hy, 5f, 4.2f)
    oval(SceneColors.Goat, hx, hy, 4.3f, 3.5f)
    curve(SceneColors.Outline, hx - f * 0.6f, hy - 1.6f, hx - f * 1.8f, hy - 4.6f, hx - f * 3.4f, hy - 3.6f, 0.6f)
    line(SceneColors.Outline, hx + f * 1f, hy + 1.6f, hx + f * 0.8f, hy + 3.2f, 0.5f)
    circle(SceneColors.Outline, hx + f * 0.9f, hy - 0.4f, 0.45f)
}

/** Une poule ; quatre pattes, ou un œuf carré, si elle cloche. */
internal fun Pen.hen(p: Prop) {
    val b = p.box
    val f = p.facing
    val bodyY = b.bottom - 5.6f
    val legs = if (p.oddity == Oddity.POULE_QUATRE_PATTES) listOf(-2.4f, -0.8f, 0.8f, 2.4f) else listOf(-1f, 1f)
    for (dx in legs) line(SceneColors.Beak, b.x + dx, bodyY + 2.5f, b.x + dx, b.bottom - 0.5f, 0.6f)
    henBody(b.x - f * 0.5f, bodyY, f, 1f)
    // L'œuf, pondu à côté : rond, ou carré s'il cloche.
    val ex = b.x - f * 4.6f
    val ey = b.bottom - 1.8f
    when {
        p.oddity == Oddity.POULE_OEUF_CARRE -> {
            rect(SceneColors.Outline, ex - 1.6f, ey - 1.6f, 3.2f, 3.2f)
            rect(SceneColors.Paper, ex - 1.2f, ey - 1.2f, 2.4f, 2.4f)
        }
        p.look % 2 == 0 -> {
            oval(SceneColors.Outline, ex, ey, 2.8f, 3.4f)
            oval(SceneColors.Paper, ex, ey, 2.2f, 2.8f)
        }
    }
}

/** Le corps d'une poule (aussi perchée sur la jarre), à l'échelle [s]. */
private fun Pen.henBody(
    x: Float,
    y: Float,
    f: Int,
    s: Float,
) {
    oval(SceneColors.Outline, x, y, 8.6f * s, 6.4f * s)
    oval(SceneColors.Hen, x, y, 7.8f * s, 5.6f * s)
    poly(SceneColors.Feather, x - f * 3.6f * s, y - 1f * s, x - f * 5.6f * s, y - 3.4f * s, x - f * 4.6f * s, y + 0.6f * s)
    circle(SceneColors.Outline, x + f * 3.4f * s, y - 2.6f * s, 2.2f * s)
    circle(SceneColors.Hen, x + f * 3.4f * s, y - 2.6f * s, 1.7f * s)
    circle(SceneColors.Comb, x + f * 3.2f * s, y - 4.6f * s, 0.9f * s)
    poly(SceneColors.Beak, x + f * 5f * s, y - 3f * s, x + f * 6.6f * s, y - 2.4f * s, x + f * 5f * s, y - 1.9f * s)
    circle(SceneColors.Outline, x + f * 3.8f * s, y - 2.9f * s, 0.35f * s)
}

/** Un moto-taxi ; roues carrées s'il cloche, chargé jusqu'au ciel s'il est curieux. */
internal fun Pen.moto(p: Prop) {
    val b = p.box
    val f = p.facing
    val wy = b.bottom - 3.8f
    val back = b.x - f * 7f
    val front = b.x + f * 7f
    for (wx in listOf(back, front)) {
        if (p.oddity == Oddity.MOTO_ROUES_CARREES) {
            rect(SceneColors.Outline, wx - 3.6f, wy - 3.6f, 7.2f, 7.2f)
            rect(SceneColors.Metal, wx - 2.6f, wy - 2.6f, 5.2f, 5.2f)
            rect(SceneColors.Tin, wx - 1f, wy - 1f, 2f, 2f)
        } else {
            circle(SceneColors.Outline, wx, wy, 3.7f)
            circle(SceneColors.Metal, wx, wy, 2.8f)
            circle(SceneColors.Tin, wx, wy, 1.1f)
        }
    }
    // Cadre, réservoir, selle et guidon.
    line(SceneColors.Outline, back, wy, b.x, wy - 4f, 1.2f)
    line(SceneColors.Outline, b.x, wy - 4f, front, wy, 1.2f)
    oval(SceneColors.Outline, b.x + f * 1.5f, wy - 5.2f, 8.4f, 4f)
    oval(SceneColors.Red, b.x + f * 1.5f, wy - 5.2f, 7.6f, 3.2f)
    rect(SceneColors.Outline, b.x - f * 4.5f - 3f, wy - 7.4f, 6f, 2f, 0.8f)
    line(SceneColors.Outline, front - f * 1f, wy - 2f, front - f * 2.4f, wy - 9f, 0.9f)
    line(SceneColors.Outline, front - f * 3.6f, wy - 9.2f, front - f * 0.8f, wy - 9.6f, 0.9f)
    if (p.quirk == Quirk.MOTO_CHARGEMENT_GEANT) {
        for (k in 0 until CRATES) {
            val top = wy - 10f - k * 3.4f
            rect(SceneColors.Outline, b.x - f * 4.5f - 3.6f, top - 0.3f, 7.2f, 3.6f)
            rect(if (k % 2 == 0) SceneColors.Wood else SceneColors.Clay, b.x - f * 4.5f - 3.2f, top, 6.4f, 3f)
        }
    }
}

/** Une jarre en terre (un canari) et son jet d'eau ; l'eau monte si elle cloche. */
internal fun Pen.jar(p: Prop) {
    val b = p.box
    val f = p.facing
    val cy = b.bottom - 6f
    oval(SceneColors.Outline, b.x, cy, 10.4f, 11f)
    oval(SceneColors.Clay, b.x, cy, 9.6f, 10.2f)
    rect(SceneColors.Outline, b.x - 2.8f, cy - 6.6f, 5.6f, 1.8f, 0.4f)
    arc(SceneColors.ClayDark, b.x, cy, 3.5f, 200f, 140f, 0.5f)
    // Le robinet, et l'eau qui en sort.
    val sx = b.x + f * 4.8f
    val sy = cy + 1.5f
    line(SceneColors.Outline, b.x + f * 3.8f, sy, sx + f * 0.8f, sy, 1f)
    if (p.oddity == Oddity.JARRE_EAU_MONTANTE) {
        curve(SceneColors.Water, sx + f * 0.8f, sy, sx + f * 2.4f, sy - 5f, sx + f * 1.6f, b.top + 1.5f, 0.9f)
        circle(SceneColors.Water, sx + f * 1.4f, b.top + 0.8f, 0.6f)
        circle(SceneColors.Water, sx + f * 2.6f, b.top + 3f, 0.45f)
    } else {
        curve(SceneColors.Water, sx + f * 0.8f, sy, sx + f * 1.6f, sy + 1.5f, sx + f * 1.6f, b.bottom - 2.2f, 0.9f)
        rect(SceneColors.Outline, sx + f * 1.6f - 1.4f, b.bottom - 2.4f, 2.8f, 2.2f, 0.4f)
    }
    if (p.quirk == Quirk.POULE_SUR_LA_JARRE) henBody(b.x, cy - 8.5f, f, 0.6f)
}

/** Un étal de tomates en pyramides ; une pyramide sur la pointe, ou des tomates carrées, s'il cloche. */
internal fun Pen.stall(p: Prop) {
    val b = p.box
    val tableY = b.bottom - 7f
    rect(SceneColors.Outline, b.left + 1f, tableY - 0.5f, b.w - 2f, 2f)
    rect(SceneColors.Wood, b.left + 1.4f, tableY - 0.1f, b.w - 2.8f, 1.2f)
    for (lx in listOf(b.left + 3f, b.right - 3f)) line(SceneColors.WoodDark, lx, tableY + 1.4f, lx, b.bottom - 0.3f, 0.9f)
    val square = p.oddity == Oddity.ETAL_TOMATES_CARREES
    val piles = listOf(b.x - 6f, b.x + 6f)
    piles.forEachIndexed { i, px ->
        val flipped = p.oddity == Oddity.ETAL_PYRAMIDE_SUR_POINTE && i == (if (p.facing > 0) 1 else 0)
        // Une pyramide : 3, 2, 1 de bas en haut ; sur la pointe : 1, 2, 3.
        val rows = if (flipped) listOf(1, 2, 3) else listOf(3, 2, 1)
        rows.forEachIndexed { r, n ->
            val y = tableY - 1.6f - r * 2.9f
            for (k in 0 until n) tomato(px + (k - (n - 1) / 2f) * 3f, y, square)
        }
    }
}

private fun Pen.tomato(
    x: Float,
    y: Float,
    square: Boolean,
) {
    if (square) {
        rect(SceneColors.Outline, x - 1.6f, y - 1.6f, 3.2f, 3.2f)
        rect(SceneColors.Tomato, x - 1.2f, y - 1.2f, 2.4f, 2.4f)
    } else {
        circle(SceneColors.Outline, x, y, 1.6f)
        circle(SceneColors.Tomato, x, y, 1.2f)
    }
    line(SceneColors.Leaf, x - 0.5f, y - 1.3f, x + 0.5f, y - 1.3f, 0.4f)
}

/** Un ballon de foot ; carré s'il cloche. */
internal fun Pen.ball(p: Prop) {
    val b = p.box
    val y = b.bottom - 4f
    if (p.oddity == Oddity.BALLON_CARRE) {
        rect(SceneColors.Outline, b.x - 4f, y - 4f, 8f, 8f, 0.4f)
        rect(SceneColors.Paper, b.x - 3.4f, y - 3.4f, 6.8f, 6.8f, 0.3f)
        rect(SceneColors.Outline, b.x - 1.2f, y - 1.2f, 2.4f, 2.4f)
    } else {
        circle(SceneColors.Outline, b.x, y, 4f)
        circle(SceneColors.Paper, b.x, y, 3.4f)
        poly(SceneColors.Outline, b.x, y - 1.4f, b.x + 1.3f, y - 0.4f, b.x + 0.8f, y + 1.1f, b.x - 0.8f, y + 1.1f, b.x - 1.3f, y - 0.4f)
    }
}

private const val CRATES = 4

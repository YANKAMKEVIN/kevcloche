package dev.kevin.kevcloche.ui.scene

import androidx.compose.ui.graphics.Color
import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.Prop
import dev.kevin.kevcloche.domain.model.Quirk

/** Un habitant en pagne ; trois bras s'il cloche, une pile de bassines sur la tête s'il est curieux. */
internal fun Pen.villager(p: Prop) {
    val b = p.box
    val skin = SceneColors.Skins[p.look % SceneColors.Skins.size]
    val cloth = SceneColors.Pagnes[(p.look + 1) % SceneColors.Pagnes.size]
    val headY = b.top + 4.2f
    val shoulder = b.top + 9.5f
    val hip = b.bottom - 7f
    // Jambes.
    for (dx in listOf(-1.6f, 1.6f)) {
        line(SceneColors.Outline, b.x + dx, hip, b.x + dx, b.bottom - 0.5f, 1.6f)
        line(skin, b.x + dx, hip, b.x + dx, b.bottom - 0.7f, 1f)
    }
    // Le pagne, du cou aux genoux, avec son motif.
    poly(SceneColors.Outline, b.x - 3.6f, shoulder - 0.5f, b.x + 3.6f, shoulder - 0.5f, b.x + 5f, hip + 1.5f, b.x - 5f, hip + 1.5f)
    poly(cloth, b.x - 3f, shoulder, b.x + 3f, shoulder, b.x + 4.4f, hip + 1f, b.x - 4.4f, hip + 1f)
    for (k in 0..2) {
        val y = shoulder + 3f + k * 3.5f
        line(SceneColors.Paper.copy(alpha = 0.7f), b.x - 3.4f - k * 0.3f, y, b.x + 3.4f + k * 0.3f, y, 0.45f)
    }
    arm(b.x - 3.2f, shoulder + 0.5f, b.x - 5f, shoulder + 7f, skin)
    arm(b.x + 3.2f, shoulder + 0.5f, b.x + 5f, shoulder + 7f, skin)
    if (p.oddity == Oddity.VILLAGEOIS_TROIS_BRAS) {
        // Le troisième bras sort du ventre et salue.
        arm(b.x + p.facing * 1f, shoulder + 4f, b.x + p.facing * 6.4f, shoulder + 1f, skin)
    }
    circle(SceneColors.Outline, b.x, headY, 3.4f)
    circle(skin, b.x, headY, 2.8f)
    // Foulard noué ou cheveux courts.
    if (p.look % 2 == 0) {
        oval(cloth, b.x, headY - 2.2f, 6.4f, 2.8f)
        circle(cloth, b.x - p.facing * 3f, headY - 2f, 1f)
    } else {
        oval(SceneColors.Outline, b.x, headY - 2f, 5.6f, 2.2f)
    }
    circle(SceneColors.Outline, b.x + p.facing * 1.1f, headY - 0.2f, 0.4f)
    if (p.quirk == Quirk.VILLAGEOIS_PILE_SUR_LA_TETE) stack(b.x, headY - 3.4f)
}

private fun Pen.arm(
    x0: Float,
    y0: Float,
    x1: Float,
    y1: Float,
    skin: Color,
) {
    line(SceneColors.Outline, x0, y0, x1, y1, 1.5f)
    line(skin, x0, y0, x1, y1, 0.9f)
}

/** Une pile de bassines en équilibre, posée sur la tête. */
private fun Pen.stack(
    x: Float,
    top: Float,
) {
    for (k in 0 until STACK) {
        val y = top - k * 2.6f
        val w = 9f - k * 0.8f
        poly(
            SceneColors.Outline,
            x - w / 2 - 0.4f,
            y - 2.6f,
            x + w / 2 + 0.4f,
            y - 2.6f,
            x + w / 2 - 1.2f,
            y + 0.3f,
            x - w / 2 + 1.2f,
            y + 0.3f,
        )
        poly(
            SceneColors.Pagnes[k % SceneColors.Pagnes.size],
            x - w / 2,
            y - 2.2f,
            x + w / 2,
            y - 2.2f,
            x + w / 2 - 1.4f,
            y,
            x - w / 2 + 1.4f,
            y,
        )
    }
}

/** Un piroguier sur l'eau ; la pirogue vole, ou la pagaie est une fourchette, s'il cloche. */
internal fun Pen.canoe(p: Prop) {
    val b = p.box
    val water = b.bottom - 2.5f
    val lift = if (p.oddity == Oddity.PIROGUE_VOLANTE) 5f else 0f
    val hull = water - lift
    if (lift > 0f) oval(SceneColors.WaterDeep, b.x, water + 0.6f, b.w * 0.8f, 1.6f)
    poly(SceneColors.Outline, b.left, hull - 4.2f, b.right, hull - 4.2f, b.right - 4f, hull + 0.5f, b.left + 4f, hull + 0.5f)
    poly(SceneColors.Wood, b.left + 1f, hull - 3.6f, b.right - 1f, hull - 3.6f, b.right - 4.4f, hull, b.left + 4.4f, hull)
    line(SceneColors.WoodDark, b.left + 3f, hull - 2f, b.right - 3f, hull - 2f, 0.4f)
    // Le piroguier, assis, et sa pagaie plongée dans l'eau.
    val skin = SceneColors.Skins[p.look % SceneColors.Skins.size]
    val sx = b.x - p.facing * 3f
    rect(SceneColors.Pagnes[p.look % SceneColors.Pagnes.size], sx - 1.8f, hull - 8.5f, 3.6f, 5f, 0.8f)
    circle(SceneColors.Outline, sx, hull - 10f, 1.9f)
    circle(skin, sx, hull - 10f, 1.4f)
    val tipX = sx + p.facing * 7f
    val tipY = water + 1f
    line(SceneColors.Outline, sx + p.facing * 1f, hull - 9.5f, tipX, tipY, 0.8f)
    if (p.oddity == Oddity.PIROGUE_PAGAIE_FOURCHETTE) {
        for (k in -1..1) line(SceneColors.Metal, tipX + k * 1f, tipY - 1f, tipX + k * 1.2f, tipY + 2.2f, 0.45f)
        line(SceneColors.Metal, tipX - 1.2f, tipY - 1f, tipX + 1.2f, tipY - 1f, 0.6f)
    } else {
        oval(SceneColors.WoodDark, tipX, tipY + 0.6f, 1.8f, 3.6f)
    }
}

private const val STACK = 4

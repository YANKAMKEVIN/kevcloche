package dev.kevin.kevcloche.ui.scene

import dev.kevin.kevcloche.domain.model.Box
import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.Prop

/** Un nuage ; carré, ou qui pleut vers le haut, s'il cloche. */
internal fun Pen.cloud(p: Prop) {
    val b = p.box
    when (p.oddity) {
        Oddity.NUAGE_CARRE -> {
            val w = b.w * 0.62f
            val h = b.h * 0.72f
            rect(SceneColors.Outline, b.x - w / 2 - 0.5f, b.y - h / 2 - 0.5f, w + 1f, h + 1f)
            rect(SceneColors.Cloud, b.x - w / 2, b.y - h / 2, w, h)
            rect(SceneColors.CloudShade, b.x - w / 2, b.y + h / 4, w, h / 4)
        }
        Oddity.NUAGE_PLUIE_MONTANTE -> {
            puff(b.x, b.bottom - 4.5f, 0.85f)
            // Les gouttes partent du nuage et montent : leur pointe est en haut.
            for (i in -2..2) {
                val x = b.x + i * 3.2f
                line(SceneColors.Rain, x, b.bottom - 8f, x + 0.6f, b.top + 2.5f, 0.45f)
                poly(SceneColors.Rain, x - 0.7f, b.top + 2.8f, x + 1.3f, b.top + 2.8f, x + 0.6f, b.top + 0.6f)
            }
        }
        else -> puff(b.x, b.y + 1f, 1f)
    }
}

/** Un nuage tout rond, en trois bosses sur une base plate. */
private fun Pen.puff(
    x: Float,
    y: Float,
    s: Float,
) {
    for ((c, grow) in listOf(SceneColors.Outline to 0.5f, SceneColors.Cloud to 0f)) {
        oval(c, x, y + 1.5f * s, 19f * s + grow * 2, 6f * s + grow * 2)
        circle(c, x - 4.5f * s, y, 3.6f * s + grow)
        circle(c, x + 2.5f * s, y - 1.2f * s, 4.6f * s + grow)
    }
    oval(SceneColors.CloudShade, x, y + 3f * s, 16f * s, 2.2f * s)
}

/** Trois oiseaux en V ; des poissons à leur place, ou un oiseau à trois ailes, s'il cloche. */
internal fun Pen.birds(p: Prop) {
    val b = p.box
    val spots = listOf(b.x to b.y + 3.5f, b.x - 6f to b.y - 1.5f, b.x + 6f to b.y - 2.5f)
    spots.forEachIndexed { i, (x, y) ->
        when {
            p.oddity == Oddity.OISEAUX_POISSONS -> flyingFish(x, y, p.facing)
            p.oddity == Oddity.OISEAUX_TROIS_AILES && i == 0 -> bird(x, y, wings = 3)
            else -> bird(x, y, wings = 2)
        }
    }
}

private fun Pen.bird(
    x: Float,
    y: Float,
    wings: Int,
) {
    curve(SceneColors.Outline, x - 4f, y - 1.2f, x - 2f, y - 3f, x, y, 0.75f)
    curve(SceneColors.Outline, x, y, x + 2f, y - 3f, x + 4f, y - 1.2f, 0.75f)
    // La troisième aile pousse sous le corps, bien visible pour qui compte.
    if (wings > 2) curve(SceneColors.Outline, x, y, x + 0.6f, y + 2.8f, x + 3.2f, y + 3.4f, 0.75f)
    circle(SceneColors.Outline, x, y, 0.55f)
}

private fun Pen.flyingFish(
    x: Float,
    y: Float,
    facing: Int,
) {
    oval(SceneColors.Outline, x, y, 6.2f, 3.2f)
    oval(SceneColors.Fish, x, y, 5.4f, 2.4f)
    val tail = x - facing * 2.7f
    poly(SceneColors.FishDark, tail, y, tail - facing * 2f, y - 1.6f, tail - facing * 2f, y + 1.6f)
    circle(SceneColors.Outline, x + facing * 1.6f, y - 0.3f, 0.4f)
}

/** Largeur occupée au sol par un élément, pour son ombre. */
internal fun footprint(b: Box): Float = b.w * FOOT

private const val FOOT = 0.8f

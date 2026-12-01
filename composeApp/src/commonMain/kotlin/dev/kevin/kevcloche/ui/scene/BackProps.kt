package dev.kevin.kevcloche.ui.scene

import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.Prop
import dev.kevin.kevcloche.domain.model.Quirk
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Une maison en banco, toit de tôle ou de paille. */
internal fun Pen.house(p: Prop) {
    val b = p.box
    val wallTop = b.top + 12f
    val wall = SceneColors.Walls[p.look % SceneColors.Walls.size]
    rect(SceneColors.Outline, b.left + 1.5f, wallTop - 0.5f, b.w - 3f, b.bottom - wallTop + 0.5f)
    rect(wall, b.left + 2f, wallTop, b.w - 4f, b.bottom - wallTop)
    val roof = if (p.look % 2 == 0) SceneColors.Tin else SceneColors.Roof
    if (p.oddity == Oddity.MAISON_TOIT_RENVERSE) {
        // Le toit tient sur sa pointe, la base en l'air.
        poly(SceneColors.Outline, b.left - 0.5f, b.top + 1.5f, b.right + 0.5f, b.top + 1.5f, b.x, wallTop + 0.5f)
        poly(roof, b.left + 0.5f, b.top + 2.2f, b.right - 0.5f, b.top + 2.2f, b.x, wallTop - 0.6f)
    } else {
        poly(SceneColors.Outline, b.left - 0.5f, wallTop + 0.5f, b.right + 0.5f, wallTop + 0.5f, b.x, b.top + 2.5f)
        poly(roof, b.left + 0.5f, wallTop, b.right - 0.5f, wallTop, b.x, b.top + 3.4f)
    }
    // La fenêtre à volets, toujours à sa place.
    val wx = b.x - p.facing * 6f
    rect(SceneColors.Outline, wx - 2.6f, wallTop + 3.4f, 5.2f, 4.6f)
    rect(SceneColors.Wood, wx - 2.1f, wallTop + 3.9f, 4.2f, 3.6f)
    line(SceneColors.Outline, wx, wallTop + 3.9f, wx, wallTop + 7.5f, 0.35f)
    val dx = b.x + p.facing * 5f
    if (p.oddity == Oddity.MAISON_PORTE_AU_TOIT) {
        // La porte est perchée sur la pente du toit, le mur n'en a plus.
        door(b.x + p.facing * 3f, wallTop - 1.5f, 5f, 6.5f)
    } else {
        door(dx, b.bottom, 5.4f, 9f)
    }
    if (p.quirk == Quirk.MAISON_CHEVRE_SUR_LE_TOIT) littleGoat(b.x - p.facing * 2f, b.top + 4f, p.facing)
}

private fun Pen.door(
    x: Float,
    bottom: Float,
    w: Float,
    h: Float,
) {
    rect(SceneColors.Outline, x - w / 2 - 0.5f, bottom - h - 0.5f, w + 1f, h + 0.5f, 0.6f)
    rect(SceneColors.WoodDark, x - w / 2, bottom - h, w, h, 0.5f)
    circle(SceneColors.Beak, x + w / 4, bottom - h / 2, 0.45f)
}

/** Une petite chèvre perchée (la curiosité du toit). */
private fun Pen.littleGoat(
    x: Float,
    bottom: Float,
    facing: Int,
) {
    for (dx in listOf(-1.8f, -0.6f, 0.6f, 1.8f)) line(SceneColors.Outline, x + dx, bottom - 1.5f, x + dx, bottom, 0.4f)
    oval(SceneColors.Outline, x, bottom - 2.4f, 5.6f, 3f)
    oval(SceneColors.Goat, x, bottom - 2.4f, 4.8f, 2.3f)
    circle(SceneColors.Goat, x + facing * 3f, bottom - 3.8f, 1.2f)
    line(SceneColors.Outline, x + facing * 3f, bottom - 4.8f, x + facing * 2.2f, bottom - 6f, 0.35f)
}

/** Un manguier ; un poisson pendu, des mangues carrées, ou l'arbre la tête en bas, s'il cloche. */
internal fun Pen.mangoTree(p: Prop) {
    val b = p.box
    val upside = p.oddity == Oddity.ARBRE_RENVERSE
    // Le houppier en haut d'ordinaire, posé par terre quand l'arbre est renversé.
    val crownY = if (upside) b.bottom - 8f else b.top + 9f
    val trunkTop = if (upside) b.top + 3f else crownY
    val trunkBottom = if (upside) crownY else b.bottom
    rect(SceneColors.Outline, b.x - 2f, trunkTop, 4f, trunkBottom - trunkTop)
    rect(SceneColors.Wood, b.x - 1.4f, trunkTop, 2.8f, trunkBottom - trunkTop)
    // Les racines : au sol, ou en l'air.
    val rootY = if (upside) b.top + 3f else b.bottom
    val dir = if (upside) -1f else 1f
    for (dx in listOf(-3.5f, 0f, 3.5f)) line(SceneColors.WoodDark, b.x, rootY - dir * 1.5f, b.x + dx, rootY + dir * 0.4f, 0.7f)
    crown(b.x, crownY, b.w)
    val fruits = listOf(-5f to 2.5f, 4.5f to 3.5f, -1f to 5f, 6f to -1f)
    fruits.forEachIndexed { i, (dx, dy) ->
        val x = b.x + dx
        val y = crownY + dy * (if (upside) -1f else 1f)
        when {
            p.oddity == Oddity.ARBRE_POISSON && i == 2 -> hangingFish(x, y, p.facing)
            p.oddity == Oddity.ARBRE_MANGUES_CARREES -> {
                rect(SceneColors.Outline, x - 1.4f, y - 1.4f, 2.8f, 2.8f)
                rect(SceneColors.Mango, x - 1f, y - 1f, 2f, 2f)
            }
            else -> {
                oval(SceneColors.Outline, x, y, 2.6f, 3.4f)
                oval(SceneColors.Mango, x, y, 1.9f, 2.7f)
            }
        }
    }
}

private fun Pen.crown(
    x: Float,
    y: Float,
    w: Float,
) {
    for ((c, grow) in listOf(SceneColors.Outline to 0.5f, SceneColors.LeafDark to 0f)) {
        oval(c, x, y, w - 1f + grow * 2, 15f + grow * 2)
    }
    circle(SceneColors.Leaf, x - 4f, y - 2f, 5f)
    circle(SceneColors.Leaf, x + 3.5f, y - 3f, 4.5f)
    circle(SceneColors.Leaf, x + 1f, y + 2f, 4f)
}

private fun Pen.hangingFish(
    x: Float,
    y: Float,
    facing: Int,
) {
    line(SceneColors.Outline, x, y - 3f, x, y - 0.5f, 0.3f)
    oval(SceneColors.Outline, x, y + 1.8f, 8f, 4.2f)
    oval(SceneColors.Fish, x, y + 1.8f, 7.2f, 3.4f)
    val tail = x - facing * 3.6f
    poly(SceneColors.FishDark, tail, y + 1.8f, tail - facing * 2.4f, y, tail - facing * 2.4f, y + 3.6f)
    circle(SceneColors.Outline, x + facing * 2.2f, y + 1.3f, 0.5f)
}

/** Un palmier ; ses noix de coco sont carrées s'il cloche (son ombre se dessine à part). */
internal fun Pen.palm(p: Prop) {
    val b = p.box
    val topX = b.x + p.facing * 2.5f
    val topY = b.top + 9f
    curve(SceneColors.Outline, b.x - p.facing * 1f, b.bottom, b.x - p.facing * 1.5f, b.y, topX, topY, 3.2f)
    curve(SceneColors.Wood, b.x - p.facing * 1f, b.bottom, b.x - p.facing * 1.5f, b.y, topX, topY, 2.2f)
    for (k in 0 until FRONDS) {
        val a = PI.toFloat() * (1.05f + k * 0.9f / (FRONDS - 1))
        val ex = topX + 8f * cos(a) * (if (k % 2 == 0) 1f else 0.9f)
        val ey = topY + 6f * sin(a) + 4f
        curve(SceneColors.LeafDark, topX, topY, (topX + ex) / 2, topY - 3f, ex, ey, 1.6f)
    }
    val cocos = listOf(-1.6f to 1.6f, 1.4f to 1.8f, 0f to 3f)
    for ((dx, dy) in cocos) {
        if (p.oddity == Oddity.PALMIER_COCOS_CARRES) {
            rect(SceneColors.Outline, topX + dx - 1.4f, topY + dy - 1.4f, 2.8f, 2.8f)
            rect(SceneColors.Coco, topX + dx - 1f, topY + dy - 1f, 2f, 2f)
        } else {
            circle(SceneColors.Outline, topX + dx, topY + dy, 1.4f)
            circle(SceneColors.Coco, topX + dx, topY + dy, 1f)
        }
    }
}

/** L'horloge du carrefour sur son poteau ; treize traits, ou un cadran qui fond, s'il cloche. */
internal fun Pen.clock(p: Prop) {
    val b = p.box
    val cy = b.top + 7.5f
    rect(SceneColors.Outline, b.x - 1.2f, cy, 2.4f, b.bottom - cy)
    rect(SceneColors.Metal, b.x - 0.7f, cy, 1.4f, b.bottom - cy)
    val r = 6.4f
    if (p.oddity == Oddity.HORLOGE_MOLLE) {
        // Le cadran ramollit et coule par-dessus le poteau.
        oval(SceneColors.Outline, b.x, cy + 1f, r * 2 + 1f, r * 1.6f + 1f)
        oval(SceneColors.Paper, b.x, cy + 1f, r * 2, r * 1.6f)
        poly(SceneColors.Outline, b.x + 2f, cy + 4f, b.x + 6.5f, cy + 2f, b.x + 5.5f, cy + 11f)
        poly(SceneColors.Paper, b.x + 2.8f, cy + 4f, b.x + 6f, cy + 2.6f, b.x + 5.4f, cy + 9.6f)
        line(SceneColors.Outline, b.x, cy + 1f, b.x + 3f, cy + 2.5f, 0.6f)
        line(SceneColors.Outline, b.x, cy + 1f, b.x - 1f, cy - 3f, 0.6f)
        return
    }
    circle(SceneColors.Outline, b.x, cy, r + 0.6f)
    circle(SceneColors.Paper, b.x, cy, r)
    val ticks = if (p.oddity == Oddity.HORLOGE_TREIZE) 13 else 12
    for (i in 0 until ticks) {
        val a = i * 2 * PI.toFloat() / ticks - PI.toFloat() / 2
        val inner = if (i == 0) r - 2.2f else r - 1.5f
        line(SceneColors.Outline, b.x + inner * cos(a), cy + inner * sin(a), b.x + (r - 0.5f) * cos(a), cy + (r - 0.5f) * sin(a), 0.5f)
    }
    val hour = (p.look * 3 + 2) % 12
    val ha = hour * 2 * PI.toFloat() / 12 - PI.toFloat() / 2
    line(SceneColors.Outline, b.x, cy, b.x, cy - (r - 1.8f), 0.6f)
    line(SceneColors.Red, b.x, cy, b.x + r * 0.5f * cos(ha), cy + r * 0.5f * sin(ha), 1f)
    circle(SceneColors.Outline, b.x, cy, 0.6f)
}

/** Un lampadaire ; la lampe tout en bas s'il cloche (l'ombre se dessine à part). */
internal fun Pen.streetLamp(p: Prop) {
    val b = p.box
    val low = p.oddity == Oddity.LAMPADAIRE_AMPOULE_EN_BAS
    rect(SceneColors.Outline, b.x - 1.1f, b.top + 2f, 2.2f, b.h - 2f)
    rect(SceneColors.Metal, b.x - 0.6f, b.top + 2f, 1.2f, b.h - 2f)
    val armY = if (low) b.bottom - 5f else b.top + 2.5f
    val headX = b.x + p.facing * 4.5f
    line(SceneColors.Outline, b.x, armY, headX, armY, 1f)
    poly(SceneColors.Outline, headX - 2.6f, armY - 0.3f, headX + 2.6f, armY - 0.3f, headX + 1.8f, armY + 2.4f, headX - 1.8f, armY + 2.4f)
    oval(SceneColors.Lamp, headX, armY + 2.6f, 3.2f, 1.8f)
    rect(SceneColors.Outline, b.x - 2.2f, b.bottom - 1.2f, 4.4f, 1.2f)
}

/** Un drapeau sur son mât ; le mât flotte au-dessus du sol s'il cloche. */
internal fun Pen.flag(p: Prop) {
    val b = p.box
    val foot = if (p.oddity == Oddity.DRAPEAU_MAT_FLOTTANT) b.bottom - 6f else b.bottom
    rect(SceneColors.Outline, b.x - 0.9f, b.top + 1f, 1.8f, foot - b.top - 1f)
    rect(SceneColors.Paper, b.x - 0.45f, b.top + 1f, 0.9f, foot - b.top - 1f)
    circle(SceneColors.Beak, b.x, b.top + 1f, 0.9f)
    val c = SceneColors.Flags[p.look % SceneColors.Flags.size]
    val end = b.x + p.facing * 7f
    poly(SceneColors.Outline, b.x, b.top + 1.6f, end + p.facing * 0.5f, b.top + 3f, end + p.facing * 0.5f, b.top + 8.4f, b.x, b.top + 7.6f)
    poly(c, b.x + p.facing * 0.5f, b.top + 2.2f, end, b.top + 3.4f, end, b.top + 7.8f, b.x + p.facing * 0.5f, b.top + 7f)
    if (foot == b.bottom) rect(SceneColors.BancoDark, b.x - 2f, b.bottom - 1.2f, 4f, 1.2f)
}

private const val FRONDS = 6

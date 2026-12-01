package dev.kevin.kevcloche.ui.scene

import androidx.compose.ui.graphics.Color
import dev.kevin.kevcloche.domain.model.Balloons
import dev.kevin.kevcloche.domain.model.Box
import dev.kevin.kevcloche.domain.model.Cage
import dev.kevin.kevcloche.domain.model.Clock
import dev.kevin.kevcloche.domain.model.FishBasin
import dev.kevin.kevcloche.domain.model.Goat
import dev.kevin.kevcloche.domain.model.Item
import dev.kevin.kevcloche.domain.model.Lamp
import dev.kevin.kevcloche.domain.model.Moto
import dev.kevin.kevcloche.domain.model.Shop
import dev.kevin.kevcloche.domain.model.TeaTray
import dev.kevin.kevcloche.domain.model.Window
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Les objets de la photo, chacun dans sa place. Ce qui compte pour l'enquête se lit sans couleur :
 * aiguilles de l'horloge, rideau baissé, vitre trouée, halo de la lampe, objets à compter un par un.
 */
internal fun Pen.drawProp(item: Item) {
    val b = item.box
    when (item) {
        is Clock -> clock(b, item.hour)
        is Shop -> shop(b, item.closed)
        is Window -> window(b, item.broken)
        is Lamp -> lamp(b, item.lit)
        is Balloons -> balloons(b, item.count)
        is TeaTray -> tea(b, item.served)
        is Cage -> cage(b, item.count)
        is FishBasin -> fish(b, item.count)
        is Moto -> moto(b)
        is Goat -> goat(b)
        else -> Unit
    }
}

private fun Pen.clock(
    b: Box,
    hour: Int,
) {
    val r = minOf(b.w, b.h) / 2 - 0.6f
    circle(SceneColors.Outline, b.x, b.y, r)
    circle(SceneColors.Paper, b.x, b.y, r - 1f)
    for (i in 0 until HOURS) {
        val a = i * 2 * PI.toFloat() / HOURS - PI.toFloat() / 2
        val inner = if (i % 3 == 0) r - 2.6f else r - 1.9f
        line(SceneColors.Outline, b.x + inner * cos(a), b.y + inner * sin(a), b.x + (r - 1.3f) * cos(a), b.y + (r - 1.3f) * sin(a), 0.5f)
    }
    // L'heure pile : la grande aiguille sur midi, la petite sur l'heure.
    val a = (hour % HOURS) * 2 * PI.toFloat() / HOURS - PI.toFloat() / 2
    line(SceneColors.Outline, b.x, b.y, b.x, b.y - (r - 2.2f), 0.7f)
    line(SceneColors.Red, b.x, b.y, b.x + (r * 0.55f) * cos(a), b.y + (r * 0.55f) * sin(a), 1.3f)
    circle(SceneColors.Outline, b.x, b.y, 0.8f)
}

private fun Pen.shop(
    b: Box,
    closed: Boolean,
) {
    rect(SceneColors.WoodDark, b.left, b.top + 3f, b.w, b.h - 3f, 0.6f)
    val inL = b.left + 1.2f
    val inT = b.top + 4.2f
    val inW = b.w - 2.4f
    val inH = b.h - 5.2f
    if (closed) {
        rect(SceneColors.Metal, inL, inT, inW, inH)
        var y = inT + 1.2f
        while (y < inT + inH) {
            line(SceneColors.MetalDark, inL, y, inL + inW, y, 0.35f)
            y += 1.4f
        }
        rect(SceneColors.Outline, b.x - 1f, inT + inH - 2.6f, 2f, 1.8f, 0.3f)
        arc(SceneColors.Outline, b.x, inT + inH - 2.6f, 0.8f, 180f, 180f, 0.4f)
    } else {
        rect(SceneColors.GlassDark, inL, inT, inW, inH)
        line(SceneColors.Wood, inL, inT + inH / 2, inL + inW, inT + inH / 2, 0.6f)
        val goods = listOf(SceneColors.Red, SceneColors.Gold, SceneColors.Green, SceneColors.Paper)
        for (i in 0 until GOODS) {
            circle(goods[i % goods.size], inL + 1.6f + i * (inW - 3.2f) / (GOODS - 1), inT + inH / 2 - 1f, 0.9f)
            rect(goods[(i + 1) % goods.size], inL + 0.9f + i * (inW - 3.2f) / (GOODS - 1), inT + inH - 2.6f, 1.4f, 2.2f, 0.2f)
        }
    }
    // L'auvent rayé.
    for (i in 0 until STRIPES) {
        val w = b.w / STRIPES
        poly(
            if (i % 2 == 0) SceneColors.Red else SceneColors.Paper,
            b.left + i * w,
            b.top,
            b.left + (i + 1) * w,
            b.top,
            b.left + (i + 1) * w,
            b.top + 3.6f,
            b.left + i * w,
            b.top + 3.6f,
        )
    }
}

private fun Pen.window(
    b: Box,
    broken: Boolean,
) {
    rect(SceneColors.Wood, b.left + 1f, b.top, b.w - 2f, b.h, 0.6f)
    val l = b.left + 2.2f
    val t = b.top + 1.2f
    val w = b.w - 4.4f
    val h = b.h - 2.4f
    rect(SceneColors.Glass, l, t, w, h)
    if (broken) {
        // Un trou sombre aux bords en dents de scie, et les fêlures qui partent de lui.
        val cx = b.x + 1f
        val cy = b.y - 0.5f
        val hole = floatArrayOf(-2.6f, -1f, -0.8f, -2.8f, 0.6f, -1.4f, 2.6f, -2.2f, 1.8f, 0.4f, 2.8f, 2.4f, 0f, 1.6f, -2.2f, 2.6f)
        poly(SceneColors.GlassDark, *FloatArray(hole.size) { k -> hole[k] + if (k % 2 == 0) cx else cy })
        for (i in 0 until CRACKS) {
            val a = i * 2 * PI.toFloat() / CRACKS + 0.3f
            line(SceneColors.Outline, cx + 2.4f * cos(a), cy + 2.4f * sin(a), cx + 5.4f * cos(a), cy + 4.6f * sin(a), 0.35f)
        }
    } else {
        line(SceneColors.Paper.copy(alpha = 0.8f), l + 1f, t + h - 2f, l + w * 0.5f, t + 1.5f, 0.6f)
        line(SceneColors.Paper.copy(alpha = 0.6f), l + 2.6f, t + h - 1.4f, l + w * 0.6f, t + 4f, 0.4f)
    }
    line(SceneColors.Wood, b.x, t, b.x, t + h, 0.6f)
    line(SceneColors.Wood, l, b.y, l + w, b.y, 0.6f)
}

private fun Pen.lamp(
    b: Box,
    lit: Boolean,
) {
    if (lit) {
        circle(SceneColors.Gold.copy(alpha = 0.28f), b.x, b.y + 1f, 7.4f)
        circle(SceneColors.Gold.copy(alpha = 0.35f), b.x, b.y + 1f, 5.2f)
    }
    line(SceneColors.Outline, b.left + 1.5f, b.top + 2f, b.x, b.top + 2f, 0.7f)
    line(SceneColors.Outline, b.x, b.top + 2f, b.x, b.y - 3f, 0.5f)
    poly(SceneColors.Outline, b.x - 3.2f, b.y - 2.4f, b.x + 3.2f, b.y - 2.4f, b.x + 1.8f, b.y - 4f, b.x - 1.8f, b.y - 4f)
    rect(if (lit) SceneColors.Sun else SceneColors.Metal, b.x - 2.6f, b.y - 2.4f, 5.2f, 6.2f, 0.6f)
    if (!lit) line(SceneColors.MetalDark, b.x - 1.4f, b.y - 1.2f, b.x - 1.4f, b.y + 2.6f, 0.4f)
    rect(SceneColors.Outline, b.x - 3f, b.y + 3.6f, 6f, 1.2f, 0.4f)
}

private fun Pen.balloons(
    b: Box,
    count: Int,
) {
    val colors = listOf(SceneColors.Red, Color(0xFF2F6FA8), SceneColors.Gold, SceneColors.Green, Color(0xFF8F2D56))
    val knot = b.y + b.h / 2 - 1f
    val step = (b.w - 4f) / maxOf(count - 1, 1)
    for (i in 0 until count) {
        val x = if (count == 1) b.x else b.left + 2f + i * step
        val y = b.top + 3.6f + (i % 2) * 2.4f
        line(SceneColors.Outline, x, y + 2.6f, b.x, knot, 0.25f)
        oval(colors[i % colors.size], x, y, 3.4f, 4.4f)
        oval(SceneColors.Paper.copy(alpha = 0.6f), x - 0.6f, y - 0.9f, 0.8f, 1.2f)
    }
    circle(SceneColors.Outline, b.x, knot, 0.5f)
}

private fun Pen.tea(
    b: Box,
    served: Boolean,
) {
    // Petit tabouret, plateau rond, théière et trois verres.
    rect(SceneColors.WoodDark, b.x - 5f, b.y + 2f, 1.2f, 5f)
    rect(SceneColors.WoodDark, b.x + 3.8f, b.y + 2f, 1.2f, 5f)
    oval(SceneColors.MetalDark, b.x, b.y + 2f, b.w - 1f, 3.4f)
    oval(SceneColors.Metal, b.x, b.y + 1.5f, b.w - 2f, 2.6f)
    oval(SceneColors.Metal, b.x - 4.6f, b.y - 1.4f, 5f, 4.6f)
    line(SceneColors.MetalDark, b.x - 2.4f, b.y - 1.8f, b.x - 0.6f, b.y - 3.4f, 0.6f)
    circle(SceneColors.MetalDark, b.x - 4.6f, b.y - 3.8f, 0.7f)
    for (i in 0 until GLASSES) {
        val x = b.x + 0.8f + i * 2.6f
        poly(SceneColors.Glass, x - 1f, b.y - 2.6f, x + 1f, b.y - 2.6f, x + 0.8f, b.y + 1f, x - 0.8f, b.y + 1f)
        if (served) {
            poly(SceneColors.Tea, x - 0.92f, b.y - 1.6f, x + 0.92f, b.y - 1.6f, x + 0.8f, b.y + 1f, x - 0.8f, b.y + 1f)
            curve(SceneColors.MetalDark.copy(alpha = 0.7f), x, b.y - 3.2f, x + 0.9f, b.y - 4.4f, x, b.y - 5.8f, 0.3f)
        }
    }
}

private fun Pen.cage(
    b: Box,
    count: Int,
) {
    rect(SceneColors.Wood, b.left + 0.5f, b.bottom - 2f, b.w - 1f, 1.6f, 0.4f)
    val rows = if (count > 3) 2 else 1
    val perRow = (count + rows - 1) / rows
    for (i in 0 until count) {
        val row = i / perRow
        val col = i % perRow
        val inRow = if (row == rows - 1) count - row * perRow else perRow
        val step = (b.w - 5f) / maxOf(inRow, 1)
        val x = b.left + 2.5f + step * (col + 0.5f)
        val y = b.bottom - 4.4f - row * 4.4f
        hen(x, y)
    }
    // Les barreaux, devant les poules.
    frame(SceneColors.WoodDark, b.left + 0.5f, b.top + 1f, b.w - 1f, b.h - 2.6f, 1.2f, 0.5f)
    var x = b.left + 2.5f
    while (x < b.right - 1f) {
        line(SceneColors.WoodDark.copy(alpha = 0.7f), x, b.top + 1.4f, x, b.bottom - 2f, 0.25f)
        x += 2.2f
    }
}

private fun Pen.hen(
    x: Float,
    y: Float,
) {
    oval(SceneColors.Paper, x, y, 3.6f, 2.8f)
    circle(SceneColors.Paper, x + 1.4f, y - 1.4f, 1.1f)
    poly(SceneColors.Red, x + 1f, y - 2.6f, x + 1.6f, y - 3.2f, x + 2f, y - 2.4f)
    poly(SceneColors.Gold, x + 2.4f, y - 1.6f, x + 3.2f, y - 1.3f, x + 2.4f, y - 1f)
    circle(SceneColors.Outline, x + 1.7f, y - 1.6f, 0.25f)
    poly(SceneColors.Metal, x - 1.8f, y - 0.2f, x - 2.8f, y - 1.6f, x - 1.4f, y - 1.2f)
}

private fun Pen.fish(
    b: Box,
    count: Int,
) {
    oval(SceneColors.MetalDark, b.x, b.y + 2.6f, b.w - 0.6f, 6.6f)
    oval(Color(0xFF2F6FA8), b.x, b.y + 2.2f, b.w - 1.6f, 5.6f)
    oval(Color(0xFF7FB3D5), b.x, b.y + 1.6f, b.w - 3f, 3.6f)
    val step = (b.w - 5f) / maxOf(count - 1, 1)
    for (i in 0 until count) {
        val x = if (count == 1) b.x else b.left + 2.5f + i * step
        val y = b.y - 1.4f - (i % 2) * 1.8f
        oval(SceneColors.Metal, x, y, 2.2f, 4.4f)
        poly(SceneColors.MetalDark, x, y + 2f, x - 1f, y + 3.2f, x + 1f, y + 3.2f)
        circle(SceneColors.Outline, x, y - 1.3f, 0.3f)
    }
}

private fun Pen.moto(b: Box) {
    val wy = b.bottom - 3.6f
    for (x in listOf(b.left + 3.8f, b.right - 3.8f)) {
        circle(SceneColors.Outline, x, wy, 3f)
        circle(SceneColors.Metal, x, wy, 1.3f)
    }
    poly(SceneColors.Red, b.left + 4f, wy - 1.6f, b.x + 2.4f, wy - 1.6f, b.right - 4.6f, wy - 5.6f, b.x - 1.6f, wy - 5.2f)
    rect(SceneColors.Outline, b.left + 2.6f, wy - 6.2f, 6.6f, 1.6f, 0.8f)
    line(SceneColors.MetalDark, b.right - 4.6f, wy - 5.6f, b.right - 3.8f, wy, 0.7f)
    line(SceneColors.Outline, b.right - 5.6f, wy - 8f, b.right - 4.4f, wy - 5.4f, 0.6f)
    line(SceneColors.Outline, b.right - 6.6f, wy - 8f, b.right - 4.6f, wy - 8f, 0.6f)
    circle(SceneColors.Sun, b.right - 3.6f, wy - 6.2f, 0.8f)
}

private fun Pen.goat(b: Box) {
    val body = Color(0xFFEDE3D3)
    val patch = Color(0xFF8A5A3A)
    for (x in listOf(b.left + 4.6f, b.left + 7f, b.right - 7.4f, b.right - 5f)) {
        line(SceneColors.Outline, x, b.y + 1f, x, b.bottom - 1.2f, 0.7f)
    }
    oval(body, b.x - 0.6f, b.y, 11f, 5.6f)
    oval(patch, b.x - 2.6f, b.y - 0.6f, 3.6f, 2.6f)
    line(body, b.right - 5.4f, b.y - 1f, b.right - 3.4f, b.y - 3.6f, 2f)
    oval(body, b.right - 2.6f, b.y - 4f, 3.6f, 2.8f)
    curve(SceneColors.Outline, b.right - 3.2f, b.y - 5.2f, b.right - 4.4f, b.y - 7.4f, b.right - 5.8f, b.y - 6.6f, 0.5f)
    poly(SceneColors.Outline, b.right - 1.4f, b.y - 2.8f, b.right - 0.8f, b.y - 1.2f, b.right - 1.8f, b.y - 2.4f)
    circle(SceneColors.Outline, b.right - 2.2f, b.y - 4.4f, 0.35f)
    line(body, b.left + 1.6f, b.y - 1.6f, b.left + 0.6f, b.y - 3f, 0.8f)
}

private const val HOURS = 12
private const val GOODS = 4
private const val STRIPES = 5
private const val CRACKS = 5
private const val GLASSES = 3

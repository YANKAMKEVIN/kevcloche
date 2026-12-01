package dev.kevin.kevcloche.ui.scene

import androidx.compose.ui.graphics.Color
import dev.kevin.kevcloche.domain.generator.Layout
import dev.kevin.kevcloche.domain.model.Quarter
import dev.kevin.kevcloche.domain.model.Scene
import dev.kevin.kevcloche.domain.model.Village
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Couleurs du tableau : un village peint en aplats chauds, façon peinture de devanture. Le décor
 * reste doux ; les éléments à examiner ont un trait brun franc.
 */
internal object SceneColors {
    val Outline = Color(0xFF3A2414)
    val Sun = Color(0xFFFFC23A)
    val SunRay = Color(0xFFFFD976)
    val Cloud = Color(0xFFFFFDF6)
    val CloudShade = Color(0xFFDCE6EC)
    val Rain = Color(0xFF4F86C6)
    val Banco = Color(0xFFD9A066)
    val BancoDark = Color(0xFFB97A45)
    val Roof = Color(0xFF8C5A2B)
    val Tin = Color(0xFFB8BEC4)
    val TinDark = Color(0xFF7D858C)
    val Wood = Color(0xFF9A6236)
    val WoodDark = Color(0xFF6B3F1F)
    val Leaf = Color(0xFF3F8F46)
    val LeafDark = Color(0xFF2C6B34)
    val Mango = Color(0xFFF2A93B)
    val Coco = Color(0xFF8A5A2E)
    val Fish = Color(0xFF7FA7C9)
    val FishDark = Color(0xFF4E7697)
    val Paper = Color(0xFFFFFCF5)
    val Red = Color(0xFFC8432C)
    val Tomato = Color(0xFFD9452F)
    val Water = Color(0xFF5DA9D6)
    val WaterDeep = Color(0xFF3B83B5)
    val Metal = Color(0xFF5E6870)
    val Lamp = Color(0xFFFFE9A8)
    val Feather = Color(0xFF6E7B86)
    val Goat = Color(0xFFF1E6D2)
    val GoatDark = Color(0xFFB59C7A)
    val Hen = Color(0xFFF7F3EA)
    val Comb = Color(0xFFD23C2C)
    val Beak = Color(0xFFF2B33D)
    val Clay = Color(0xFFB8643A)
    val ClayDark = Color(0xFF8E4625)
    val Shadow = Color(0x4D2A1606)
    val Skins = listOf(Color(0xFF8D5524), Color(0xFF6B4226), Color(0xFFA86B3C), Color(0xFF4E2F1C))
    val Pagnes = listOf(Color(0xFF2F6FA8), Color(0xFFE0822E), Color(0xFF8F2D56), Color(0xFF2A9D8F))
    val Walls = listOf(Color(0xFFE9B97A), Color(0xFFF0D3A3), Color(0xFFD98F5B), Color(0xFFEBDDC4))
    val Flags = listOf(Color(0xFFE0822E), Color(0xFF2A9D8F), Color(0xFFF2B33D), Color(0xFF8F2D56))
}

/** Les couleurs de fond d'un coin du village. */
private class QuarterLook(
    val sky: Color,
    val skyLow: Color,
    val hills: Color,
    val ground: Color,
    val groundLow: Color,
)

private fun look(quarter: Quarter): QuarterLook =
    when (quarter) {
        Quarter.MARCHE -> QuarterLook(Color(0xFF8FD0EE), Color(0xFFD5EEF7), Color(0xFFB9C98A), Color(0xFFE2B27A), Color(0xFFD49A5E))
        Quarter.COUR -> QuarterLook(Color(0xFF9BD5F0), Color(0xFFDFF1F7), Color(0xFFA8C57E), Color(0xFFE8C18F), Color(0xFFD9A46B))
        Quarter.FLEUVE -> QuarterLook(Color(0xFF86CBEA), Color(0xFFD1ECF6), Color(0xFF8FBF7A), Color(0xFFEBD3A0), Color(0xFFDDBD84))
        Quarter.ECOLE -> QuarterLook(Color(0xFF94D2EF), Color(0xFFDAEFF7), Color(0xFFB3CB86), Color(0xFFEACB8C), Color(0xFFDDB26C))
        Quarter.FETE -> QuarterLook(Color(0xFF8ECDEB), Color(0xFFE3F2F8), Color(0xFFC2CF8E), Color(0xFFE6BB84), Color(0xFFD7A167))
        Quarter.SOIR -> QuarterLook(Color(0xFFF2A65A), Color(0xFFFBD9A8), Color(0xFFB7915E), Color(0xFFD99A62), Color(0xFFC07F4A))
    }

/** Le fond du tableau : ciel, soleil, collines, sol, et le détail propre à chaque coin. */
internal fun Pen.drawBackdrop(village: Village) {
    val q = look(village.quarter)
    rect(q.sky, 0f, 0f, Scene.WIDTH, SKY_SPLIT)
    rect(q.skyLow, 0f, SKY_SPLIT, Scene.WIDTH, Scene.HORIZON - SKY_SPLIT)
    sun(village)
    // Collines lointaines, deux bosses douces.
    oval(q.hills, 20f, Scene.HORIZON - 2f, 70f, 16f)
    oval(q.hills, 78f, Scene.HORIZON - 1f, 64f, 12f)
    rect(q.ground, 0f, Scene.HORIZON - 1f, Scene.WIDTH, Scene.HEIGHT - Scene.HORIZON + 1f)
    rect(q.groundLow, 0f, GROUND_LOW, Scene.WIDTH, Scene.HEIGHT - GROUND_LOW)
    when (village.quarter) {
        Quarter.FLEUVE -> river()
        Quarter.COUR -> {
            // Le mur de la concession, bas, derrière tout.
            rect(SceneColors.BancoDark, 0f, Scene.HORIZON - 7f, Scene.WIDTH, 6f)
            for (x in 0..100 step 10) line(SceneColors.Banco, x.toFloat(), Scene.HORIZON - 7f, x.toFloat(), Scene.HORIZON - 1f, 0.5f)
        }
        Quarter.ECOLE -> {
            // Les lignes peintes du terrain de la cour.
            line(SceneColors.Paper.copy(alpha = 0.7f), 4f, 96f, 96f, 96f, 0.6f)
            arc(SceneColors.Paper.copy(alpha = 0.7f), 50f, 96f, 10f, 0f, 180f, 0.6f)
        }
        Quarter.FETE -> garland()
        Quarter.MARCHE, Quarter.SOIR -> paths(q)
    }
}

private fun Pen.sun(village: Village) {
    val s = village.sun
    val r = s.w * SUN_SHARE
    for (i in 0 until RAYS) {
        val a = i * 2 * PI.toFloat() / RAYS
        line(SceneColors.SunRay, s.x + (r + 1.5f) * cos(a), s.y + (r + 1.5f) * sin(a), s.x + (r + 4f) * cos(a), s.y + (r + 4f) * sin(a), 1f)
    }
    circle(SceneColors.Sun, s.x, s.y, r)
    circle(SceneColors.SunRay, s.x - r / 3, s.y - r / 3, r / 3)
}

private fun Pen.river() {
    val top = Scene.HORIZON + 1f
    val bottom = Layout.RIVER_BANK - 1f
    rect(SceneColors.Water, 0f, top, Scene.WIDTH, bottom - top)
    rect(SceneColors.WaterDeep, 0f, top + (bottom - top) * 0.6f, Scene.WIDTH, (bottom - top) * 0.4f)
    for (x in 0..100 step 12) {
        curve(SceneColors.Paper.copy(alpha = 0.6f), x.toFloat(), top + 4f, x + 3f, top + 2.5f, x + 6f, top + 4f, 0.4f)
        curve(SceneColors.Paper.copy(alpha = 0.5f), x + 5f, top + 11f, x + 8f, top + 9.5f, x + 11f, top + 11f, 0.4f)
    }
}

private fun Pen.garland() {
    val y = Scene.SKY_BOTTOM + 1.5f
    line(SceneColors.Outline, 0f, y, Scene.WIDTH, y, 0.3f)
    for (i in 0 until PENNANTS) {
        val x = i * Scene.WIDTH / PENNANTS
        poly(SceneColors.Flags[i % SceneColors.Flags.size], x + 1f, y, x + 6f, y, x + 3.5f, y + 4f)
    }
}

private fun Pen.paths(q: QuarterLook) {
    for (x in 0..100 step 11) {
        val y = Scene.HORIZON + 8f + (x % 3) * 16f
        line(q.groundLow, x.toFloat(), y, x + 4f, y + 0.6f, 0.7f)
    }
}

/**
 * L'ombre posée au pied d'un élément, du côté [side] (-1 à gauche, 1 à droite) ; le soir, les ombres
 * s'allongent. Une anomalie d'ombre la retourne vers le soleil.
 */
internal fun Pen.drawShadow(
    x: Float,
    bottom: Float,
    width: Float,
    side: Int,
    long: Boolean,
) {
    val reach = width * if (long) LONG_SHADOW else SHADOW
    poly(
        SceneColors.Shadow,
        x - width * 0.35f,
        bottom,
        x + width * 0.35f,
        bottom,
        x + width * 0.3f + side * reach,
        bottom + 2.2f,
        x - width * 0.3f + side * reach,
        bottom + 2.2f,
    )
}

private const val SKY_SPLIT = 24f
private const val GROUND_LOW = 100f
private const val SUN_SHARE = 0.3f
private const val RAYS = 10
private const val PENNANTS = 12
private const val SHADOW = 0.55f
private const val LONG_SHADOW = 1.1f

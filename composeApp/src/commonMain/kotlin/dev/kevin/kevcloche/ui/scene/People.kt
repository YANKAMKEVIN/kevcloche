package dev.kevin.kevcloche.ui.scene

import androidx.compose.ui.graphics.Color
import dev.kevin.kevcloche.domain.model.Held
import dev.kevin.kevcloche.domain.model.Person
import dev.kevin.kevcloche.scene.BadgeShape
import dev.kevin.kevcloche.scene.badgeShape
import dev.kevin.kevcloche.ui.theme.ClocheColors

private val SKINS = listOf(Color(0xFF8D5524), Color(0xFF6B3E1E), Color(0xFFA8693A), Color(0xFF4E2C17))
private val OUTFITS =
    listOf(Color(0xFFD9542B), Color(0xFF3D7A3A), Color(0xFFE0A526), Color(0xFF7B3F8C), Color(0xFF2F6FA8), Color(0xFFC2185B))
private val HATS = listOf(Color(0xFFE8C77E), Color(0xFFF7F3EA), Color(0xFF3B2A4A))
private val HAIR = Color(0xFF1E1410)
private val WATER = Color(0xFF3F86D1)

/**
 * Une personne en pagne, de face. Ce que disent les phrases se voit franchement : chapeau, lunettes,
 * ce qu'elle tient à la main droite, pansement à la main gauche, gouttes et flaque si elle est trempée.
 */
internal fun Pen.drawPerson(p: Person) {
    val b = p.box
    val cx = b.x
    val t = b.top
    val skin = SKINS[p.look.skin.mod(SKINS.size)]
    val cloth = OUTFITS[p.look.outfit.mod(OUTFITS.size)]
    oval(SceneColors.Outline.copy(alpha = 0.18f), cx, b.bottom - 1f, 11f, 2.2f)
    if (p.wet) oval(WATER.copy(alpha = 0.45f), cx, b.bottom - 1f, 14f, 2.6f)
    // Pieds, pagne et bras.
    oval(HAIR, cx - 2f, b.bottom - 1.6f, 2.8f, 1.4f)
    oval(HAIR, cx + 2f, b.bottom - 1.6f, 2.8f, 1.4f)
    poly(cloth, cx - 4.2f, t + 10f, cx + 4.2f, t + 10f, cx + 5.6f, b.bottom - 2f, cx - 5.6f, b.bottom - 2f)
    pattern(p.look.pattern, cx, t + 10f, b.bottom - 2f)
    line(cloth, cx - 4.4f, t + 10.8f, cx - 5.6f, t + 17.6f, 2f)
    line(cloth, cx + 4.4f, t + 10.8f, cx + 5.6f, t + 17.6f, 2f)
    circle(skin, cx - 5.8f, t + 18.8f, 1.3f)
    circle(skin, cx + 5.8f, t + 18.8f, 1.3f)
    if (p.bandage) {
        rect(SceneColors.Paper, cx - 7.6f, t + 17.4f, 3.6f, 2.8f, 0.6f)
        line(SceneColors.Red, cx - 6.4f, t + 18.8f, cx - 5.2f, t + 18.8f, 0.35f)
        line(SceneColors.Red, cx - 5.8f, t + 18.2f, cx - 5.8f, t + 19.4f, 0.35f)
    }
    held(p.held, cx + 5.8f, t + 18.8f)
    // Cou et tête.
    rect(skin, cx - 1f, t + 8.6f, 2f, 2f)
    circle(skin, cx, t + 6.2f, 4.2f)
    circle(HAIR, cx - 1.5f, t + 6.2f, 0.45f)
    circle(HAIR, cx + 1.5f, t + 6.2f, 0.45f)
    curve(HAIR, cx - 1.2f, t + 8f, cx, t + 8.8f, cx + 1.2f, t + 8f, 0.35f)
    if (p.hat) hat(p.look.style, cx, t + 6.2f) else hair(p.look.style, cx, t + 6.2f)
    if (p.glasses) {
        ring(SceneColors.Outline, cx - 1.6f, t + 6.2f, 1.3f, 0.45f)
        ring(SceneColors.Outline, cx + 1.6f, t + 6.2f, 1.3f, 0.45f)
        line(SceneColors.Outline, cx - 0.3f, t + 6.1f, cx + 0.3f, t + 6.1f, 0.4f)
    }
    if (p.wet) {
        for ((dx, dy) in listOf(-6.4f to 3f, 6.6f to 5f, -7f to 11f)) drop(cx + dx, t + dy)
    }
}

private fun Pen.pattern(
    kind: Int,
    cx: Float,
    top: Float,
    bottom: Float,
) {
    val light = SceneColors.Paper.copy(alpha = 0.7f)
    var y = top + 2f
    while (y < bottom - 1f) {
        when (kind.mod(PATTERNS)) {
            0 -> line(light, cx - 3.6f, y, cx + 3.6f, y, 0.4f)
            1 -> for (dx in listOf(-2.4f, 0f, 2.4f)) circle(light, cx + dx, y, 0.45f)
            2 -> {
                line(light, cx - 3.6f, y, cx - 1.2f, y - 1f, 0.35f)
                line(light, cx - 1.2f, y - 1f, cx + 1.2f, y, 0.35f)
                line(light, cx + 1.2f, y, cx + 3.6f, y - 1f, 0.35f)
            }
            else -> poly(light, cx, y - 1f, cx + 1f, y, cx, y + 1f, cx - 1f, y)
        }
        y += 2.8f
    }
}

private fun Pen.held(
    held: Held,
    x: Float,
    y: Float,
) {
    when (held) {
        Held.RIEN -> Unit
        Held.PANIER -> {
            arc(SceneColors.WoodDark, x + 0.4f, y + 1.6f, 2.2f, 180f, 180f, 0.45f)
            poly(SceneColors.Wood, x - 2.4f, y + 1.4f, x + 3.2f, y + 1.4f, x + 2.4f, y + 4.6f, x - 1.6f, y + 4.6f)
            line(SceneColors.WoodDark, x - 1.8f, y + 2.8f, x + 2.8f, y + 2.8f, 0.3f)
        }
        Held.SAC -> {
            line(SceneColors.Outline, x, y, x, y + 1.6f, 0.4f)
            rect(Color(0xFF7B3F8C), x - 1.8f, y + 1.4f, 3.8f, 3.6f, 0.6f)
            rect(SceneColors.Gold, x - 0.4f, y + 2.2f, 1f, 0.8f)
        }
        Held.TELEPHONE -> {
            rect(SceneColors.Outline, x - 0.9f, y - 3.6f, 2f, 3.6f, 0.4f)
            rect(SceneColors.Glass, x - 0.6f, y - 3.2f, 1.4f, 2.6f, 0.2f)
        }
    }
}

private fun Pen.hat(
    style: Int,
    cx: Float,
    cy: Float,
) {
    val c = HATS[style.mod(HATS.size)]
    when (style.mod(HATS.size)) {
        // Grand chapeau de paille.
        0 -> {
            oval(c, cx, cy - 3.2f, 12.4f, 2.6f)
            rect(c, cx - 3.2f, cy - 6.6f, 6.4f, 3.8f, 1.6f)
            rect(SceneColors.Red, cx - 3.2f, cy - 4.4f, 6.4f, 0.9f)
        }
        // Calotte brodée.
        1 -> {
            rect(c, cx - 4f, cy - 6.8f, 8f, 4.2f, 2f)
            for (dx in listOf(-2.4f, 0f, 2.4f)) circle(SceneColors.Gold, cx + dx, cy - 4.8f, 0.5f)
            line(SceneColors.Gold, cx - 3.8f, cy - 3f, cx + 3.8f, cy - 3f, 0.4f)
        }
        // Chapeau à bord, sombre.
        else -> {
            oval(c, cx, cy - 3.4f, 10.4f, 2f)
            rect(c, cx - 3f, cy - 7.6f, 6f, 4.6f, 1f)
            rect(SceneColors.Gold, cx - 3f, cy - 4.6f, 6f, 0.8f)
        }
    }
}

private fun Pen.hair(
    style: Int,
    cx: Float,
    cy: Float,
) {
    when (style.mod(STYLES)) {
        0 -> arc(HAIR, cx, cy, 3.9f, 190f, 160f, 1.4f)
        1 -> {
            arc(HAIR, cx, cy, 3.9f, 200f, 140f, 1f)
            circle(HAIR, cx - 3.2f, cy - 3.6f, 1.6f)
            circle(HAIR, cx + 3.2f, cy - 3.6f, 1.6f)
        }
        else -> {
            arc(HAIR, cx, cy, 3.9f, 190f, 160f, 1.2f)
            circle(HAIR, cx, cy - 5f, 1.8f)
        }
    }
}

private fun Pen.drop(
    x: Float,
    y: Float,
) {
    poly(WATER, x, y - 1.6f, x + 0.8f, y, x - 0.8f, y)
    circle(WATER, x, y, 0.8f)
}

/** Badge du témoin [w] (forme et couleur ; l'initiale est posée par-dessus). */
internal fun Pen.drawBadge(
    w: Int,
    cx: Float,
    cy: Float,
    r: Float,
) {
    val c = ClocheColors.badge(w)
    val edge = ClocheColors.Ink
    when (badgeShape(w)) {
        BadgeShape.CIRCLE -> {
            circle(edge, cx, cy, r + 0.5f)
            circle(c, cx, cy, r)
        }
        BadgeShape.SQUARE -> {
            rect(edge, cx - r - 0.5f, cy - r - 0.5f, 2 * r + 1f, 2 * r + 1f, 1f)
            rect(c, cx - r, cy - r, 2 * r, 2 * r, 0.8f)
        }
        BadgeShape.DIAMOND -> {
            val d = r * DIAMOND
            poly(edge, cx, cy - d - 0.7f, cx + d + 0.7f, cy, cx, cy + d + 0.7f, cx - d - 0.7f, cy)
            poly(c, cx, cy - d, cx + d, cy, cx, cy + d, cx - d, cy)
        }
    }
}

private const val PATTERNS = 4
private const val STYLES = 3
private const val DIAMOND = 1.3f

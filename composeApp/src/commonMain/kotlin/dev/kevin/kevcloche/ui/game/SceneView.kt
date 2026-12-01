package dev.kevin.kevcloche.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import dev.kevin.kevcloche.domain.model.Case
import dev.kevin.kevcloche.domain.model.Item
import dev.kevin.kevcloche.domain.model.Person
import dev.kevin.kevcloche.domain.model.Sky
import dev.kevin.kevcloche.game.GameUiState
import dev.kevin.kevcloche.resources.Res
import dev.kevin.kevcloche.resources.game_photo
import dev.kevin.kevcloche.resources.item_found
import dev.kevin.kevcloche.resources.item_hinted
import dev.kevin.kevcloche.scene.CaseScene
import dev.kevin.kevcloche.scene.SceneGeometry
import dev.kevin.kevcloche.ui.components.LocalAnimated
import dev.kevin.kevcloche.ui.components.ClocheIcons
import dev.kevin.kevcloche.ui.scene.Pen
import dev.kevin.kevcloche.ui.scene.drawBackdrop
import dev.kevin.kevcloche.ui.scene.drawBadge
import dev.kevin.kevcloche.ui.scene.drawPerson
import dev.kevin.kevcloche.ui.scene.drawProp
import dev.kevin.kevcloche.ui.scene.drawSky
import dev.kevin.kevcloche.ui.text.label
import dev.kevin.kevcloche.ui.theme.Dimens
import dev.kevin.kevcloche.ui.theme.ClocheColors
import dev.kevin.kevcloche.ui.theme.ClocheTheme
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * La photo de la scène, dessinée d'après l'état et la scène animée à l'instant [frame]. Elle ne se
 * redessine que quand [frame] change, c'est-à-dire pendant une animation. Chaque élément est aussi
 * une cible tactile, nommée pour les lecteurs d'écran.
 */
@Composable
fun SceneView(
    state: GameUiState,
    scene: CaseScene,
    frame: Long,
    onTap: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val case = state.game.case
    val animated = LocalAnimated.current
    val measurer = rememberTextMeasurer()
    val initialStyle = ClocheTheme.type.label.copy(fontWeight = FontWeight.ExtraBold)
    val photo = stringResource(Res.string.game_photo)
    val focus = state.hint?.focus
    BoxWithConstraints(modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val g = remember(width, height) { SceneGeometry(width, height) }
        Canvas(Modifier.fillMaxSize().testTag("photo").semantics { contentDescription = photo }) {
            drawCase(g, case, scene, frame, Marks(focus, measurer, initialStyle))
        }
        case.items.forEachIndexed { i, item ->
            DetailTarget(i, item, case, g, found = state.game.found == i, hinted = focus == i, onTap = onTap)
        }
        val pointed = state.pointAt
        if (pointed != null) {
            val box = case.items[pointed].box
            val bob = if (animated) sin(frame % BOB_MS / BOB_MS.toFloat() * 2 * PI.toFloat()) else 0f
            val hand = with(density) { Dimens.hand.toPx() }
            Icon(
                ClocheIcons.Hand,
                contentDescription = null,
                tint = ClocheColors.Ink,
                modifier =
                    Modifier
                        .offset {
                            IntOffset((g.x(box.x) - hand * HAND_TIP_X).roundToInt(), (g.y(box.y) - hand * HAND_TIP_Y).roundToInt())
                        }.size(Dimens.hand)
                        .graphicsLayer { translationY = bob * hand * BOB_AMOUNT },
            )
        }
    }
}

/** Ce que le dessin doit savoir en plus de la scène : la loupe de l'indice et de quoi écrire les initiales. */
private class Marks(
    val focus: Int?,
    val measurer: TextMeasurer,
    val initialStyle: TextStyle,
)

/** Cible tactile d'un élément : toute sa place sur la photo. */
@Composable
private fun DetailTarget(
    index: Int,
    item: Item,
    case: Case,
    g: SceneGeometry,
    found: Boolean,
    hinted: Boolean,
    onTap: (Int) -> Unit,
) {
    val density = LocalDensity.current
    val r = g.rect(item.box)
    val name = item.label?.let { stringResource(it) } ?: case.witnesses[(item as Person).witness].name
    val status =
        when {
            found -> stringResource(Res.string.item_found)
            hinted -> stringResource(Res.string.item_hinted)
            else -> ""
        }
    Box(
        Modifier
            .offset { IntOffset(r.left.roundToInt(), r.top.roundToInt()) }
            .size(with(density) { r.width.toDp() }, with(density) { r.height.toDp() })
            .testTag("detail-$index")
            .semantics {
                contentDescription = name
                if (status.isNotEmpty()) stateDescription = status
            }.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
            ) { onTap(index) },
    )
}

@Suppress("LongParameterList")
private fun DrawScope.drawCase(
    g: SceneGeometry,
    case: Case,
    scene: CaseScene,
    t: Long,
    marks: Marks,
) {
    val sky = case.items.filterIsInstance<Sky>().firstOrNull()
    clipRect(g.left, g.top, g.left + g.size, g.top + g.size) {
        Pen(this, g, if (sky?.night == true) NIGHT_DIM else 0f).drawBackdrop(case.quarter)
        val pen = Pen(this, g)
        case.items.forEachIndexed { i, item ->
            val pose = scene.itemPose(i, t)
            if (item is Sky) {
                pen.drawSky(item)
            } else if (pose.scale > 0f) {
                val pivot = pen.at(item.box.x, item.box.bottom)
                withTransform({
                    scale(pose.scale, pose.scale, pivot)
                    rotate(pose.wobble * WOBBLE_DEG, pivot)
                }) {
                    val p = Pen(this, g)
                    if (item is Person) p.drawPerson(item) else p.drawProp(item)
                    if (item is Person && item.witness >= 0) badge(p, case, item, marks)
                }
            }
        }
        if (sky?.rain == true) {
            for (k in 0 until RAIN_STREAKS) {
                val x = (k * RAIN_SPREAD) % 100f
                val y = 20f + (k * RAIN_STEP) % 78f
                pen.line(ClocheColors.White.copy(alpha = RAIN_ALPHA), x, y, x - 1.2f, y + 4f, 0.35f)
            }
        }
        case.items.indices.forEach { i ->
            val pose = scene.itemPose(i, t)
            if (pose.ring >= 0f) ring(g, case.items[i], pose.ring)
            if (pose.miss >= 0f) cross(pen, case.items[i], pose.miss)
        }
        marks.focus?.let { loupe(g, case.items[it]) }
    }
    val r = CornerRadius(PHOTO_RADIUS * g.unit)
    drawRoundRect(ClocheColors.Paper, Offset(g.left, g.top), Size(g.size, g.size), r, style = Stroke(PHOTO_BORDER * g.unit))
    drawRoundRect(ClocheColors.Line, Offset(g.left, g.top), Size(g.size, g.size), r, style = Stroke(PHOTO_LINE * g.unit))
}

/** Le badge du témoin au-dessus de son épaule : forme, couleur et initiale, comme sur sa carte. */
private fun DrawScope.badge(
    pen: Pen,
    case: Case,
    p: Person,
    marks: Marks,
) {
    val cx = p.box.x + BADGE_DX
    val cy = p.box.top + BADGE_DY
    pen.drawBadge(p.witness, cx, cy, BADGE_R)
    val style = marks.initialStyle.copy(color = ClocheColors.badgeGlyph(p.witness), fontSize = (BADGE_R * 1.5f * pen.unit).toSp())
    val text = marks.measurer.measure(case.witnesses[p.witness].initial.toString(), style)
    val c = pen.at(cx, cy)
    drawText(text, topLeft = Offset(c.x - text.size.width / 2f, c.y - text.size.height / 2f))
}

/** Le cercle d'or autour du détail trouvé ; il se trace en [progress] (0..1). */
private fun DrawScope.ring(
    g: SceneGeometry,
    item: Item,
    progress: Float,
) {
    val b = item.box
    val w = minOf(b.w + RING_PAD, RING_MAX) * g.unit
    val h = (b.h + RING_PAD) * g.unit
    val topLeft = Offset(g.x(b.x) - w / 2, g.y(b.y) - h / 2)
    val sweep = 360f * progress.coerceIn(0f, 1f)
    drawArc(ClocheColors.Ink, -90f, sweep, false, topLeft, Size(w, h), style = Stroke(RING_EDGE * g.unit, cap = StrokeCap.Round))
    drawArc(ClocheColors.Gold, -90f, sweep, false, topLeft, Size(w, h), style = Stroke(RING_WIDTH * g.unit, cap = StrokeCap.Round))
}

/** La croix rouge d'un toucher à côté, qui s'efface ([alpha] de 1 à 0). */
private fun cross(
    pen: Pen,
    item: Item,
    alpha: Float,
) {
    val b = item.box
    val s = CROSS_SIZE
    listOf(ClocheColors.White to CROSS_EDGE, ClocheColors.Danger to CROSS_WIDTH).forEach { (c, width) ->
        pen.line(c.copy(alpha = alpha), b.x - s, b.y - s, b.x + s, b.y + s, width)
        pen.line(c.copy(alpha = alpha), b.x + s, b.y - s, b.x - s, b.y + s, width)
    }
}

/** La loupe de l'indice : elle entoure la zone sans viser le détail en son centre. */
private fun DrawScope.loupe(
    g: SceneGeometry,
    item: Item,
) {
    val c = g.loupe(item.box)
    val center = Offset(c.x, c.y)
    drawCircle(ClocheColors.White.copy(alpha = LOUPE_FILL), c.radius, center)
    drawCircle(ClocheColors.Ink, c.radius, center, style = Stroke(LOUPE_EDGE * g.unit))
    val d = c.radius * LOUPE_DIAG
    val end = Offset(c.x + d * LOUPE_HANDLE, c.y + d * LOUPE_HANDLE)
    drawLine(ClocheColors.Ink, Offset(c.x + d, c.y + d), end, LOUPE_EDGE * 2 * g.unit, StrokeCap.Round)
}

private const val NIGHT_DIM = 0.45f
private const val WOBBLE_DEG = 8f
private const val RAIN_STREAKS = 36
private const val RAIN_SPREAD = 37f
private const val RAIN_STEP = 23f
private const val RAIN_ALPHA = 0.5f
private const val BADGE_DX = 5.2f
private const val BADGE_DY = 3.4f
private const val BADGE_R = 2.8f
private const val RING_PAD = 4f
private const val RING_WIDTH = 1.1f
private const val RING_EDGE = 1.8f
private const val RING_MAX = 98f
private const val CROSS_SIZE = 3f
private const val CROSS_WIDTH = 1.1f
private const val CROSS_EDGE = 1.9f
private const val LOUPE_FILL = 0.14f
private const val LOUPE_EDGE = 0.8f
private const val LOUPE_DIAG = 0.7071f
private const val LOUPE_HANDLE = 1.45f
private const val PHOTO_RADIUS = 2f
private const val PHOTO_BORDER = 1.6f
private const val PHOTO_LINE = 0.4f
private const val BOB_MS = 900L
private const val BOB_AMOUNT = 0.14f
private const val HAND_TIP_X = 0.38f
private const val HAND_TIP_Y = 0.12f

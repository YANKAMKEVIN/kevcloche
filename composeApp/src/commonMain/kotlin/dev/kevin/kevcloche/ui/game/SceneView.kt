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
import androidx.compose.ui.unit.IntOffset
import dev.kevin.kevcloche.domain.model.Prop
import dev.kevin.kevcloche.domain.model.Village
import dev.kevin.kevcloche.game.GameUiState
import dev.kevin.kevcloche.resources.Res
import dev.kevin.kevcloche.resources.game_scene
import dev.kevin.kevcloche.resources.prop_cleared
import dev.kevin.kevcloche.resources.prop_found
import dev.kevin.kevcloche.resources.prop_hinted
import dev.kevin.kevcloche.scene.SceneGeometry
import dev.kevin.kevcloche.scene.VillageScene
import dev.kevin.kevcloche.ui.components.ClocheIcons
import dev.kevin.kevcloche.ui.components.LocalAnimated
import dev.kevin.kevcloche.ui.scene.Pen
import dev.kevin.kevcloche.ui.scene.drawBackdrop
import dev.kevin.kevcloche.ui.scene.drawProp
import dev.kevin.kevcloche.ui.scene.drawPropShadow
import dev.kevin.kevcloche.ui.text.label
import dev.kevin.kevcloche.ui.theme.ClocheColors
import dev.kevin.kevcloche.ui.theme.Dimens
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * La scène du village, dessinée d'après l'état et la scène animée à l'instant [frame]. Elle ne se
 * redessine que quand [frame] change, c'est-à-dire pendant une animation. Chaque élément est aussi
 * une cible tactile (au moins 44 dp), nommée pour les lecteurs d'écran.
 */
@Composable
fun SceneView(
    state: GameUiState,
    scene: VillageScene,
    frame: Long,
    onTap: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val village = state.game.village
    val animated = LocalAnimated.current
    val title = stringResource(Res.string.game_scene)
    val hint = state.hint
    BoxWithConstraints(modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val g = remember(width, height) { SceneGeometry(width, height) }
        val bellStep = with(density) { (Dimens.bell + Dimens.bellGap).toPx() }
        Canvas(Modifier.fillMaxSize().testTag("scene").semantics { contentDescription = title }) {
            drawVillage(g, village, scene, frame)
            hint?.let { loupe(g, it.loupe) }
            flights(g, village, scene, frame, bellStep)
        }
        village.props.forEachIndexed { i, prop ->
            val status =
                when {
                    i in state.game.found -> stringResource(Res.string.prop_found)
                    i in state.game.cleared -> stringResource(Res.string.prop_cleared)
                    hint?.target == i -> stringResource(Res.string.prop_hinted)
                    else -> ""
                }
            PropTarget(i, prop, g, status, onTap)
        }
        val pointed = state.pointAt
        if (pointed != null) {
            val box = village.props[pointed].box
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

/** Cible tactile d'un élément : toute sa place dans la scène. */
@Composable
private fun PropTarget(
    index: Int,
    prop: Prop,
    g: SceneGeometry,
    status: String,
    onTap: (Int) -> Unit,
) {
    val density = LocalDensity.current
    val r = g.rect(prop.box)
    val name = stringResource(prop.kind.label)
    Box(
        Modifier
            .offset { IntOffset(r.left.roundToInt(), r.top.roundToInt()) }
            .size(with(density) { r.width.toDp() }, with(density) { r.height.toDp() })
            .testTag("element-$index")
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

private fun DrawScope.drawVillage(
    g: SceneGeometry,
    village: Village,
    scene: VillageScene,
    t: Long,
) {
    clipRect(g.left, g.top, g.left + g.sceneWidth, g.top + g.sceneHeight) {
        val pen = Pen(this, g)
        pen.drawBackdrop(village)
        village.props.indices.forEach { i ->
            val pose = scene.propPose(i, t)
            if (pose.scale <= 0f) return@forEach
            val box = village.props[i].box
            val pivot = pen.at(box.x, box.bottom)
            withTransform({
                scale(pose.scale, pose.scale, pivot)
                rotate(pose.wobble * WOBBLE_DEG, pivot)
            }) {
                val p = Pen(this, g)
                p.drawPropShadow(village, i)
                p.drawProp(village, i)
            }
        }
        village.props.indices.forEach { i ->
            val pose = scene.propPose(i, t)
            if (pose.ring >= 0f) ring(g, village.props[i], pose.ring)
            if (pose.miss >= 0f) cross(pen, village.props[i], pose.miss)
        }
    }
    val r = CornerRadius(FRAME_RADIUS * g.unit)
    val size = Size(g.sceneWidth, g.sceneHeight)
    drawRoundRect(ClocheColors.Paper, Offset(g.left, g.top), size, r, style = Stroke(FRAME_BORDER * g.unit))
    drawRoundRect(ClocheColors.Line, Offset(g.left, g.top), size, r, style = Stroke(FRAME_LINE * g.unit))
}

/** Le cercle d'or autour de l'anomalie trouvée ; il se trace en [progress] (0..1). */
private fun DrawScope.ring(
    g: SceneGeometry,
    prop: Prop,
    progress: Float,
) {
    val b = prop.box
    val w = (b.w + RING_PAD) * g.unit
    val h = (b.h + RING_PAD) * g.unit
    val topLeft = Offset(g.x(b.x) - w / 2, g.y(b.y) - h / 2)
    val sweep = 360f * progress.coerceIn(0f, 1f)
    drawArc(ClocheColors.Ink, -90f, sweep, false, topLeft, Size(w, h), style = Stroke(RING_EDGE * g.unit, cap = StrokeCap.Round))
    drawArc(ClocheColors.Gold, -90f, sweep, false, topLeft, Size(w, h), style = Stroke(RING_WIDTH * g.unit, cap = StrokeCap.Round))
}

/** La croix d'une fausse alerte, qui s'efface ([alpha] de 1 à 0). */
private fun cross(
    pen: Pen,
    prop: Prop,
    alpha: Float,
) {
    val b = prop.box
    val s = CROSS_SIZE
    listOf(ClocheColors.White to CROSS_EDGE, ClocheColors.Danger to CROSS_WIDTH).forEach { (c, width) ->
        pen.line(c.copy(alpha = alpha), b.x - s, b.y - s, b.x + s, b.y + s, width)
        pen.line(c.copy(alpha = alpha), b.x + s, b.y - s, b.x - s, b.y + s, width)
    }
}

/** La loupe de l'indice : un cercle clair cerclé d'encre, avec son manche. */
private fun DrawScope.loupe(
    g: SceneGeometry,
    circle: dev.kevin.kevcloche.domain.model.Circle,
) {
    val c = g.circle(circle)
    val center = Offset(c.x, c.y)
    drawCircle(ClocheColors.White.copy(alpha = LOUPE_FILL), c.radius, center)
    drawCircle(ClocheColors.Ink, c.radius, center, style = Stroke(LOUPE_EDGE * g.unit))
    drawCircle(ClocheColors.Gold, c.radius, center, style = Stroke(LOUPE_EDGE * g.unit / 2))
    val d = c.radius * LOUPE_DIAG
    val end = Offset(c.x + d * LOUPE_HANDLE, c.y + d * LOUPE_HANDLE)
    drawLine(ClocheColors.Ink, Offset(c.x + d, c.y + d), end, LOUPE_EDGE * 2 * g.unit, StrokeCap.Round)
}

/**
 * Les cloches qui volent de l'anomalie trouvée jusqu'à leur case du compteur, juste sous la scène
 * (cases espacées de [step] pixels, centrées). Elles rétrécissent en arrivant.
 */
private fun DrawScope.flights(
    g: SceneGeometry,
    village: Village,
    scene: VillageScene,
    t: Long,
    step: Float,
) {
    val total = village.anomalies.size
    village.props.indices.forEach { i ->
        val f = scene.propPose(i, t).flight
        if (f < 0f) return@forEach
        val b = village.props[i].box
        val from = Offset(g.x(b.x), g.y(b.y))
        val to = Offset(size.width / 2 + (scene.slot(i) - (total - 1) / 2f) * step, size.height + step / 2)
        val ease = 1f - (1f - f) * (1f - f)
        val x = from.x + (to.x - from.x) * ease
        val y = from.y + (to.y - from.y) * ease - sin(f * PI.toFloat()) * step
        val r = step * (BELL_FROM + (BELL_TO - BELL_FROM) * f)
        drawCircle(ClocheColors.Ink, r * 1.12f, Offset(x, y))
        drawCircle(ClocheColors.Gold, r, Offset(x, y))
        drawCircle(ClocheColors.GoldDeep, r * 0.3f, Offset(x, y + r * 0.45f))
    }
}

private const val WOBBLE_DEG = 8f
private const val RING_PAD = 4f
private const val RING_WIDTH = 1.1f
private const val RING_EDGE = 1.8f
private const val CROSS_SIZE = 3.4f
private const val CROSS_WIDTH = 1.1f
private const val CROSS_EDGE = 1.9f
private const val LOUPE_FILL = 0.16f
private const val LOUPE_EDGE = 0.9f
private const val LOUPE_DIAG = 0.7071f
private const val LOUPE_HANDLE = 1.4f
private const val FRAME_RADIUS = 2f
private const val FRAME_BORDER = 1.6f
private const val FRAME_LINE = 0.4f
private const val BOB_MS = 900L
private const val BOB_AMOUNT = 0.14f
private const val HAND_TIP_X = 0.38f
private const val HAND_TIP_Y = 0.12f
private const val BELL_FROM = 0.5f
private const val BELL_TO = 0.3f

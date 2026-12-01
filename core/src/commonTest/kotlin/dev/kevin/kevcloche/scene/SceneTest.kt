package dev.kevin.kevcloche.scene

import dev.kevin.kevcloche.HEN
import dev.kevin.kevcloche.HOUSE
import dev.kevin.kevcloche.SAMPLE
import dev.kevin.kevcloche.TREE
import dev.kevin.kevcloche.VILLAGER
import dev.kevin.kevcloche.domain.model.Circle
import dev.kevin.kevcloche.domain.model.MoveResult
import dev.kevin.kevcloche.domain.model.Scene
import dev.kevin.kevcloche.domain.rules.Rules
import dev.kevin.kevcloche.scene.ColorMath.Vision
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SceneTest {
    private val timing = Timing()
    private val start = Rules.initial(SAMPLE)

    @Test
    fun `les elements apparaissent en file - avec un rebond`() {
        val scene = VillageScene(SAMPLE, timing)
        scene.reset(start, appearFrom = 1000)
        assertEquals(0f, scene.propPose(0, 999).scale)
        assertEquals(1f, scene.propPose(0, 1000 + timing.appearMs).scale, 0.001f)
        assertEquals(0f, scene.propPose(3, 1000 + 2 * timing.staggerMs).scale)
        assertTrue(scene.propPose(0, 1000 + timing.appearMs * 2 / 3).scale > 1f)
        assertTrue(scene.animating(1000))
        assertFalse(scene.animating(scene.settleAt))
        scene.reset(start)
        assertEquals(1f, scene.propPose(0, 0).scale)
        assertFalse(scene.animating(0))
    }

    @Test
    fun `trouver trace le cercle - puis la cloche vole et sonne au compteur`() {
        val scene = VillageScene(SAMPLE, timing)
        scene.reset(start)
        val found = Rules.inspect(start, TREE)
        val land = 100 + timing.ringMs + timing.flyMs
        assertEquals(listOf(Cue(100, CueKind.FOUND), Cue(land, CueKind.BELL)), scene.apply(found, 100))
        assertEquals(0f, scene.propPose(TREE, 100).ring)
        assertEquals(1f, scene.propPose(TREE, 100 + timing.ringMs).ring)
        assertEquals(-1f, scene.propPose(TREE, 100).flight)
        assertEquals(0f, scene.propPose(TREE, 100 + timing.ringMs).flight)
        assertEquals(-1f, scene.propPose(TREE, land).flight)
        assertEquals(0, scene.bellsLit(land - 1))
        assertEquals(1, scene.bellsLit(land))
        assertFalse(scene.bellPose(0, land - 1).lit)
        assertTrue(scene.bellPose(0, land).lit)
        assertTrue(abs(scene.bellPose(0, land + timing.swingMs / 6).swing) > 0.1f)
        assertEquals(0f, scene.bellPose(0, land + timing.swingMs).swing)
        assertEquals(0, scene.slot(TREE))
        assertEquals(-1, scene.slot(HEN))
        assertEquals(-1f, scene.propPose(HEN, 100).ring)
        assertEquals(land + timing.swingMs, scene.settleAt)
        // Le même élément ne sonne pas deux fois.
        assertTrue(scene.apply(found, 2000).isEmpty())
        assertFalse(scene.bellPose(5, land).lit)
    }

    @Test
    fun `une fausse alerte pose une croix qui s'efface - la derniere aussi`() {
        val scene = VillageScene(SAMPLE, timing)
        scene.reset(start)
        val missed = Rules.inspect(start, HOUSE)
        assertEquals(CueKind.MISS, scene.apply(missed, 1000).single().kind)
        assertEquals(1f, scene.propPose(HOUSE, 1000).miss)
        assertTrue(abs(scene.propPose(HOUSE, 1000 + timing.missMs / 6).wobble) > 0.1f)
        assertEquals(-1f, scene.propPose(HOUSE, 1000 + timing.missMs).miss)
        assertEquals(0f, scene.propPose(HOUSE, 1000 + timing.missMs).wobble)
        val lost = Rules.inspect(Rules.stateOf(missed)!!, VILLAGER)
        assertEquals(CueKind.LOST, scene.apply(lost, 2000).single().kind)
        assertTrue(scene.apply(MoveResult.Ignored, 0).isEmpty())
        assertTrue(scene.apply(MoveResult.Known(HOUSE), 0).isEmpty())
    }

    @Test
    fun `une partie reprise montre ses cloches deja pleines`() {
        val s1 = Rules.stateOf(Rules.inspect(start, HEN))!!
        val scene = VillageScene(SAMPLE, timing)
        scene.reset(s1, appearFrom = 0)
        assertTrue(scene.bellPose(0, 0).lit)
        assertEquals(0f, scene.bellPose(0, 0).swing)
        assertEquals(1f, scene.propPose(HEN, 0).ring)
        assertEquals(-1f, scene.propPose(HEN, 0).flight)
        val won = Rules.inspect(s1, TREE)
        scene.apply(won, 10)
        assertEquals(1, scene.slot(TREE))
        VillageScene(SAMPLE, Timing.INSTANT).also { it.apply(won, 5) }.let { assertEquals(1, it.bellsLit(5)) }
    }

    @Test
    fun `le tableau est centre - le toucher retrouve l'element - le vide ne compte pas`() {
        val g = SceneGeometry(400f, 600f)
        assertEquals(4f, g.unit)
        assertEquals(0f, g.left)
        assertEquals(50f, g.top)
        assertEquals(400f, g.sceneWidth)
        assertEquals(500f, g.sceneHeight)
        val tree = SAMPLE.props[TREE].box
        val r = g.rect(tree)
        assertEquals(g.x(tree.x), r.centerX, 0.01f)
        assertEquals(g.y(tree.y), r.centerY, 0.01f)
        assertEquals(TREE, g.hit(SAMPLE, r.centerX, r.centerY))
        assertNull(g.hit(SAMPLE, 2f, 300f))
        val wide = SceneGeometry(800f, 500f)
        assertEquals(4f, wide.unit)
        assertEquals(200f, wide.left)
        val c = g.circle(Circle(10f, 20f, 5f))
        assertEquals(PxCircle(40f, 130f, 20f), c)
    }

    @Test
    fun `aucune cible ne fait moins de 44 dp sur le plus petit telephone`() {
        assertTrue(SceneGeometry.minTargetDp(Scene.MIN_WIDTH_DP) >= Scene.TOUCH_DP)
        assertTrue(SceneGeometry.minTargetDp(300f) < Scene.TOUCH_DP)
    }

    @Test
    fun `fonctions d'animation`() {
        assertEquals(0f, VillageScene.wave(0f))
        assertEquals(0f, VillageScene.wave(1f), 0.0001f)
        assertEquals(0f, VillageScene.easeOutBack(0f), 0.0001f)
        assertEquals(1f, VillageScene.easeOutBack(1f), 0.0001f)
    }

    @Test
    fun `la palette se lit - y compris en daltonisme`() {
        val grounds = listOf(Palette.CREAM, Palette.CREAM_DEEP, Palette.PAPER)
        for (bg in grounds) {
            assertTrue(ColorMath.contrast(Palette.INK, bg) >= 7.0, "encre")
            assertTrue(ColorMath.contrast(Palette.INK_SOFT, bg) >= 4.5, "encre douce")
            assertTrue(ColorMath.contrast(Palette.ACTION, bg) >= 4.5, "action")
        }
        assertTrue(ColorMath.contrast(Palette.WHITE, Palette.ACTION) >= 4.5)
        assertTrue(ColorMath.contrast(Palette.WHITE, Palette.SCRIM_SOLID) >= 4.5)
        assertTrue(ColorMath.contrast(Palette.INK, Palette.GOLD) >= 4.5)
        for (vision in Vision.entries) {
            val (gold, danger) = Palette.RULE_COLORS
            assertTrue(ColorMath.deltaE(gold, danger, vision) >= 10, "$vision or / rouge")
            assertTrue(ColorMath.deltaE(Palette.ACTION, Palette.CREAM, vision) >= 10, "$vision action / fond")
            assertTrue(ColorMath.deltaE(gold, Palette.CREAM, vision) >= 10, "$vision or / fond")
        }
    }
}

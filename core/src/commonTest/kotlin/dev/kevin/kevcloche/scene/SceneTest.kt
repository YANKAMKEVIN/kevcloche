package dev.kevin.kevcloche.scene

import dev.kevin.kevcloche.SAMPLE
import dev.kevin.kevcloche.SAMPLE_CLOCK
import dev.kevin.kevcloche.SAMPLE_SHOP
import dev.kevin.kevcloche.domain.model.Box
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
    fun `les elements apparaissent en file, avec un rebond`() {
        val scene = CaseScene(SAMPLE, timing)
        scene.reset(start, appearFrom = 1000)
        assertEquals(0f, scene.itemPose(0, 999).scale)
        assertEquals(1f, scene.itemPose(0, 1000 + timing.appearMs).scale, 0.001f)
        assertEquals(0f, scene.itemPose(3, 1000 + 2 * timing.staggerMs).scale)
        assertTrue(scene.itemPose(0, 1000 + timing.appearMs * 2 / 3).scale > 1f)
        assertTrue(scene.animating(1000))
        assertFalse(scene.animating(scene.settleAt))
        scene.reset(start)
        assertEquals(1f, scene.itemPose(0, 0).scale)
        assertFalse(scene.animating(0))
    }

    @Test
    fun `trouver trace le cercle, rater pose une croix qui s'efface`() {
        val scene = CaseScene(SAMPLE, timing)
        scene.reset(start)
        val found = Rules.inspect(start, SAMPLE_CLOCK)
        assertEquals(listOf(Cue(100, CueKind.FOUND)), scene.apply(found, 100))
        assertEquals(0f, scene.itemPose(SAMPLE_CLOCK, 100).ring)
        assertEquals(1f, scene.itemPose(SAMPLE_CLOCK, 100 + timing.ringMs).ring)
        assertEquals(-1f, scene.itemPose(SAMPLE_SHOP, 100).ring)
        val missed = Rules.inspect(start, SAMPLE_SHOP)
        assertEquals(CueKind.MISS, scene.apply(missed, 1000).single().kind)
        assertEquals(1f, scene.itemPose(SAMPLE_SHOP, 1000).miss)
        assertTrue(abs(scene.itemPose(SAMPLE_SHOP, 1000 + timing.missMs / 6).wobble) > 0.1f)
        assertEquals(-1f, scene.itemPose(SAMPLE_SHOP, 1000 + timing.missMs).miss)
        assertEquals(0f, scene.itemPose(SAMPLE_SHOP, 1000 + timing.missMs).wobble)
        assertEquals(1000 + timing.missMs, scene.settleAt)
    }

    @Test
    fun `accuser - le tampon tombe sur le menteur, l'innocent tremble`() {
        val scene = CaseScene(SAMPLE, timing)
        val found = (Rules.inspect(start, SAMPLE_CLOCK) as MoveResult.Found).state
        scene.reset(found)
        assertEquals(1f, scene.itemPose(SAMPLE_CLOCK, 0).ring)
        val wrong = Rules.accuse(found, 1)
        assertEquals(CueKind.WRONG, scene.apply(wrong, 0).single().kind)
        assertTrue(abs(scene.cardPose(1, timing.shakeMs / 6).shake) > 0.1f)
        assertEquals(0f, scene.cardPose(1, timing.shakeMs).shake)
        assertEquals(-1f, scene.cardPose(1, 0).stamp)
        val solved = Rules.accuse(found, 0)
        val cues = scene.apply(solved, 1000)
        assertEquals(listOf(Cue(1000, CueKind.STAMP)), cues)
        assertEquals(-1f, scene.cardPose(0, 999).stamp)
        assertEquals(0f, scene.cardPose(0, 1000).stamp)
        assertEquals(1f, scene.cardPose(0, 1000 + timing.stampMs).stamp)
        assertEquals(1000 + timing.stampMs, scene.settleAt)
        assertTrue(scene.apply(MoveResult.Ignored, 0).isEmpty() && scene.apply(MoveResult.NeedDetail, 0).isEmpty())
    }

    @Test
    fun `un seul geste - le detail se trace puis le tampon tombe`() {
        val one =
            dev.kevin.kevcloche.domain.campaign.Campaign
                .level(1)
        val scene = CaseScene(one, timing)
        val init = Rules.initial(one)
        scene.reset(init, stamped = null)
        val key = Rules.contradictions(one).single().first
        val cues = scene.apply(Rules.inspect(init, key), 5)
        assertEquals(listOf(Cue(5, CueKind.FOUND), Cue(5 + timing.ringMs, CueKind.STAMP)), cues)
        assertEquals(-1f, scene.cardPose(0, 5).stamp)
        assertEquals(0f, scene.itemPose(key, 5).ring)
        scene.reset(init)
        CaseScene(one, Timing.INSTANT).also { s -> s.apply(Rules.inspect(init, key), 5) }.let { s ->
            assertEquals(1f, s.itemPose(key, 5).ring)
            assertEquals(1f, s.cardPose(0, 5).stamp)
        }
        scene.reset(init, stamped = 0)
        assertEquals(1f, scene.cardPose(0, 0).stamp)
    }

    @Test
    fun `la photo est un carre centre, et le toucher retrouve l'element`() {
        val g = SceneGeometry(400f, 600f)
        assertEquals(4f, g.unit)
        assertEquals(0f, g.left)
        assertEquals(100f, g.top)
        assertEquals(400f, g.size)
        val clock = SAMPLE.items[SAMPLE_CLOCK].box
        val r = g.rect(clock)
        assertEquals(g.x(clock.x), r.centerX, 0.01f)
        assertEquals(g.y(clock.y), r.centerY, 0.01f)
        assertEquals(SAMPLE_CLOCK, g.hit(SAMPLE, r.centerX, r.centerY))
        assertEquals(0, g.hit(SAMPLE, 200f, 110f))
        assertNull(g.hit(SAMPLE, 200f, 50f))
        val wide = SceneGeometry(800f, 400f)
        assertEquals(200f, wide.left)
        assertEquals(0f, wide.top)
    }

    @Test
    fun `la loupe contient le detail sans le viser au centre`() {
        val g = SceneGeometry(100f, 100f)
        for (box in listOf(Box(12f, 86f, 18f, 15f), Box(50f, 9f, 100f, 18f), Box(85f, 34f, 16f, 15f))) {
            val c = g.loupe(box)
            assertTrue(c.radius <= Scene.SIZE / 2)
            listOf(box.left to box.top, box.right to box.bottom).forEach { (x, y) ->
                val d = kotlin.math.hypot(x - c.x, y - c.y)
                assertTrue(d <= c.radius + 1f || c.radius == Scene.SIZE / 2, "$box")
            }
        }
        val corner = g.loupe(Box(12f, 86f, 18f, 15f))
        assertTrue(corner.x > 12f && corner.y < 86f)
    }

    @Test
    fun `fonctions d'animation`() {
        assertEquals(0f, CaseScene.wave(0f))
        assertEquals(0f, CaseScene.wave(1f), 0.0001f)
        assertEquals(0f, CaseScene.easeOutBack(0f), 0.0001f)
        assertEquals(1f, CaseScene.easeOutBack(1f), 0.0001f)
    }

    @Test
    fun `la palette se lit, y compris en daltonisme`() {
        val grounds = listOf(Palette.CREAM, Palette.CREAM_DEEP, Palette.PAPER)
        for (bg in grounds) {
            assertTrue(ColorMath.contrast(Palette.INK, bg) >= 7.0, "encre")
            assertTrue(ColorMath.contrast(Palette.INK_SOFT, bg) >= 4.5, "encre douce")
            assertTrue(ColorMath.contrast(Palette.ACTION, bg) >= 4.5, "action")
        }
        assertTrue(ColorMath.contrast(Palette.WHITE, Palette.ACTION) >= 4.5)
        assertTrue(ColorMath.contrast(Palette.WHITE, Palette.SCRIM_SOLID) >= 4.5)
        Palette.BADGES.zip(Palette.BADGE_GLYPHS).forEach { (badge, glyph) ->
            assertTrue(ColorMath.contrast(badge, glyph) >= 3.0, "initiale")
        }
        for (vision in Vision.entries) {
            val b = Palette.BADGES
            for (i in b.indices) {
                for (j in i + 1 until b.size) assertTrue(ColorMath.deltaE(b[i], b[j], vision) >= 12, "$vision badges $i $j")
                assertTrue(ColorMath.deltaE(b[i], Palette.ACTION, vision) >= 10, "$vision badge $i / action")
            }
            assertTrue(ColorMath.deltaE(Palette.GOLD, Palette.DANGER, vision) >= 12, "$vision or / rouge")
            assertTrue(ColorMath.deltaE(Palette.ACTION, Palette.CREAM, vision) >= 10, "$vision action / fond")
        }
        assertEquals(listOf(BadgeShape.CIRCLE, BadgeShape.SQUARE, BadgeShape.DIAMOND, BadgeShape.CIRCLE), (0..3).map { badgeShape(it) })
    }
}

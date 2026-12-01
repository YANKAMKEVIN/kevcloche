package dev.kevin.kevcloche.domain

import dev.kevin.kevcloche.SAMPLE
import dev.kevin.kevcloche.domain.check.Checker
import dev.kevin.kevcloche.domain.generator.GenParams
import dev.kevin.kevcloche.domain.generator.Layout
import dev.kevin.kevcloche.domain.generator.Pools
import dev.kevin.kevcloche.domain.generator.VillageGenerator
import dev.kevin.kevcloche.domain.model.Band
import dev.kevin.kevcloche.domain.model.Box
import dev.kevin.kevcloche.domain.model.Family
import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.Prop
import dev.kevin.kevcloche.domain.model.PropKind
import dev.kevin.kevcloche.domain.model.Quarter
import dev.kevin.kevcloche.domain.model.Scene
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class GeneratorTest {
    private val params = GenParams(Quarter.MARCHE, props = 12)

    @Test
    fun `meme graine meme scene - autre graine autre scene`() {
        assertEquals(VillageGenerator.generate(params, 7), VillageGenerator.generate(params, 7))
        assertNotEquals(VillageGenerator.generate(params, 7), VillageGenerator.generate(params, 8))
    }

    @Test
    fun `chaque coin du village donne des scenes justes - cinq anomalies sans chevauchement`() {
        for (quarter in Quarter.entries) {
            for (seed in 0L until 15L) {
                val p = GenParams(quarter, props = if (quarter == Quarter.FLEUVE) 13 else 15, quirks = 2, bias = 1.5)
                val v = VillageGenerator.generate(p, seed)
                assertEquals(emptyList(), Checker.problems(v), "$quarter $seed")
                assertEquals(5, v.anomalies.size)
                assertEquals(
                    5,
                    v.props
                        .mapNotNull { it.oddity?.kind }
                        .toSet()
                        .size,
                    "une anomalie par sorte d'élément",
                )
                assertEquals(2, v.props.count { it.quirk != null })
                assertTrue(v.props.all { it.kind in Pools.of(quarter) })
                assertTrue(v.props.all { it.box.w >= Scene.MIN_TARGET && it.box.h >= Scene.MIN_TARGET })
            }
        }
    }

    @Test
    fun `les familles et la discretion sont respectees - la nouveaute est imposee`() {
        repeat(20) { seed ->
            val p =
                GenParams(
                    Quarter.ECOLE,
                    props = 11,
                    families = setOf(Family.PLACE, Family.FORME, Family.OMBRE),
                    must = Family.OMBRE,
                    maxSubtle = 3,
                )
            val odd = VillageGenerator.generate(p, seed.toLong()).props.mapNotNull { it.oddity }
            assertTrue(odd.all { it.family in p.families })
            assertTrue(odd.any { it.family == Family.OMBRE })
            val easy = VillageGenerator.generate(GenParams(Quarter.MARCHE, props = 10, maxSubtle = 2), seed.toLong())
            assertTrue(easy.props.mapNotNull { it.oddity }.all { it.subtle <= 2 })
        }
    }

    @Test
    fun `une demande impossible echoue franchement`() {
        assertFailsWith<IllegalStateException> {
            VillageGenerator.generate(GenParams(Quarter.MARCHE, props = 8, families = setOf(Family.OMBRE), maxSubtle = 1), 1)
        }
    }

    @Test
    fun `l'ordre de dessin va du ciel au premier plan`() {
        val v = VillageGenerator.generate(params, 3)
        val bands = v.props.map { it.kind.band.ordinal }
        assertEquals(bands.sorted(), bands)
        val ground = v.props.filter { it.kind.band == Band.GROUND }.map { it.box.bottom }
        assertEquals(ground.sorted(), ground)
    }

    @Test
    fun `le controleur denonce chaque defaut`() {
        assertTrue(Checker.valid(SAMPLE))
        val tiny = SAMPLE.copy(props = SAMPLE.props + Prop(PropKind.POULE, Box.standing(60f, 120f, 10f, 10f)))
        assertTrue(Checker.problems(tiny).any { "petit" in it })
        val stacked = SAMPLE.copy(props = SAMPLE.props + Prop(PropKind.VILLAGEOIS, SAMPLE.props[4].box))
        assertTrue(Checker.problems(stacked).any { "chevauchent" in it })
        val floating = SAMPLE.copy(props = SAMPLE.props + Prop(PropKind.CHEVRE, Box(50f, 40f, 20f, 16f)))
        assertTrue(Checker.problems(floating).any { "bande" in it })
        val sunny = SAMPLE.copy(props = SAMPLE.props + Prop(PropKind.NUAGE, Box(14f, 14f, 22f, 14f)))
        assertTrue(Checker.problems(sunny).any { "soleil" in it })
        val none = SAMPLE.copy(props = SAMPLE.props.map { it.copy(oddity = null) })
        assertTrue(Checker.problems(none).any { "anomalies" in it })
        val twice =
            SAMPLE.copy(
                props =
                    SAMPLE.props + Prop(PropKind.ARBRE, Box.standing(88f, Scene.HORIZON, 22f, 30f), Oddity.ARBRE_POISSON),
            )
        assertTrue(Checker.problems(twice).any { "double" in it })
        assertFalse(Checker.valid(SAMPLE.copy(alerts = -1)))
    }

    @Test
    fun `chaque bande garde sa place`() {
        assertTrue(Layout.fits(PropKind.PIROGUE, Box.standing(50f, 78f, 30f, 14f), Quarter.FLEUVE))
        assertFalse(Layout.fits(PropKind.PIROGUE, Box.standing(50f, 78f, 30f, 14f), Quarter.MARCHE))
        assertFalse(Layout.fits(PropKind.POULE, Box.standing(50f, 85f, 14f, 14f), Quarter.FLEUVE))
        assertTrue(Layout.fits(PropKind.POULE, Box.standing(50f, 85f, 14f, 14f), Quarter.COUR))
        assertEquals(Layout.RIVER_BANK, Layout.groundTop(Quarter.FLEUVE))
    }
}

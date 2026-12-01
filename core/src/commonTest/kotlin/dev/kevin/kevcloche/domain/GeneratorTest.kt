package dev.kevin.kevcloche.domain

import dev.kevin.kevcloche.domain.generator.CaseGenerator
import dev.kevin.kevcloche.domain.generator.Cast
import dev.kevin.kevcloche.domain.generator.Catalog
import dev.kevin.kevcloche.domain.generator.Difficulty
import dev.kevin.kevcloche.domain.generator.GenParams
import dev.kevin.kevcloche.domain.generator.Kind
import dev.kevin.kevcloche.domain.generator.Layout
import dev.kevin.kevcloche.domain.generator.LieKind
import dev.kevin.kevcloche.domain.generator.shuffle
import dev.kevin.kevcloche.domain.model.Facts
import dev.kevin.kevcloche.domain.model.Person
import dev.kevin.kevcloche.domain.model.Quarter
import dev.kevin.kevcloche.domain.model.Sky
import dev.kevin.kevcloche.domain.model.TopicKind
import dev.kevin.kevcloche.domain.model.Zone
import dev.kevin.kevcloche.domain.solver.Verdict
import dev.kevin.kevcloche.domain.solver.Verifier
import dev.kevin.kit.random.Mulberry32
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

class GeneratorTest {
    private val all = LieKind.entries.toSet()

    @Test
    fun `meme graine, meme affaire`() {
        val p = GenParams(Quarter.PORT, walls = 3, grounds = 3, lies = all, unlocked = all, passerby = true)
        assertEquals(CaseGenerator.generate(p, 42), CaseGenerator.generate(p, 42))
        assertTrue(CaseGenerator.generate(p, 42) != CaseGenerator.generate(p, 43))
    }

    @Test
    fun `chaque affaire generee est juste, dans tous les quartiers et tous les reglages`() {
        for (quarter in Quarter.entries) {
            for (size in 0..Layout.SLOTS) {
                val p = GenParams(quarter, walls = size, grounds = Layout.SLOTS - size, lies = all, unlocked = all, subtle = size % 2 == 0)
                repeat(SAMPLES) { seed ->
                    val case = CaseGenerator.generate(p, seed * 31L + size)
                    assertIs<Verdict.Unique>(Verifier.verify(case), "$quarter $size $seed")
                    assertTrue(Difficulty.score(case) > 0)
                }
            }
        }
    }

    @Test
    fun `le mensonge respecte la famille demandee`() {
        for (kind in LieKind.entries) {
            val p = GenParams(Quarter.MARIAGE, walls = 2, grounds = 2, lies = setOf(kind), unlocked = all)
            repeat(SAMPLES) { seed ->
                val case = CaseGenerator.generate(p, seed.toLong())
                val s = checkNotNull(Verifier.solve(case))
                val lie = case.witnesses[s.liar].claim
                val ok =
                    when (kind) {
                        LieKind.SCENE -> lie.topic.kind == TopicKind.SCENE
                        LieKind.COUNT -> lie.topic.kind == TopicKind.COUNT
                        LieKind.PERSON -> lie.person == s.liar
                        LieKind.HEARSAY -> lie.topic.personal && lie.person != s.liar
                    }
                assertTrue(ok, "$kind : $lie")
            }
        }
    }

    @Test
    fun `sans les familles debloquees, ni quantites ni phrases sur les gens`() {
        val p = GenParams(Quarter.MARCHE, walls = 4, grounds = 4)
        repeat(SAMPLES * 2) { seed ->
            val case = CaseGenerator.generate(p, seed.toLong())
            assertTrue(case.items.none { item -> item.reveals().any { it.topic.kind == TopicKind.COUNT } })
            assertTrue(case.witnesses.none { it.claim.topic.personal })
            assertEquals(3, case.items.count { it is Person })
        }
    }

    @Test
    fun `la photo a son ciel, ses cloches, son passant, et la nuit au quartier de nuit`() {
        val p = GenParams(Quarter.NUIT, walls = 4, grounds = 4, passerby = true, unlocked = all)
        repeat(SAMPLES) { seed ->
            val case = CaseGenerator.generate(p, seed.toLong())
            assertTrue((case.items.first() as Sky).night)
            assertEquals(1, case.items.count { it is Person && it.witness == Facts.NOBODY })
            assertTrue(case.items.size >= 1 + 3 + 4)
        }
        val single = CaseGenerator.generate(GenParams(Quarter.MARCHE, 1, 1, witnesses = 1), 5)
        assertEquals(1, single.witnesses.size)
    }

    @Test
    fun `un reglage impossible echoue clairement`() {
        // Aucun objet, aucune phrase sur les gens, et un mensonge qui ne peut être qu'une quantité.
        val p = GenParams(Quarter.MARCHE, walls = 0, grounds = 0, lies = setOf(LieKind.COUNT))
        assertFailsWith<IllegalStateException> { CaseGenerator.generate(p, 1) }
    }

    @Test
    fun `les places ne se chevauchent jamais et restent assez grandes`() {
        val rng = Mulberry32(9)
        repeat(SAMPLES) {
            val boxes = Zone.entries.flatMap { Layout.slots(it, rng) }
            boxes.forEach { assertTrue(it.w >= Verifier.MIN_TARGET && it.h >= Verifier.MIN_TARGET) }
            for (i in boxes.indices) for (j in i + 1 until boxes.size) assertTrue(!boxes[i].overlaps(boxes[j]))
        }
        assertEquals(Layout.SKY, Layout.at(Zone.SKY, 0))
    }

    @Test
    fun `chaque quartier a de quoi remplir ses facades et son sol`() {
        Quarter.entries.forEach { q ->
            val kinds = Catalog.kinds(q)
            assertTrue(kinds.count { it.zone == Zone.WALL } >= 3, "$q façades")
            assertTrue(kinds.count { it.zone == Zone.GROUND } >= 3, "$q sol")
            assertEquals(kinds.size, kinds.toSet().size)
        }
        assertTrue(Kind.entries.all { k -> Quarter.entries.any { k in Catalog.kinds(it) } })
    }

    @Test
    fun `les prenoms tires ont des initiales differentes`() {
        val rng = Mulberry32(3)
        repeat(SAMPLES) {
            val names = Cast.names(3, rng)
            assertEquals(3, names.map { it.first.first() }.toSet().size)
        }
        assertEquals(
            Cast.NAMES.size,
            Cast.NAMES
                .map { it.first }
                .toSet()
                .size,
        )
        assertEquals(listOf(1, 2, 3), shuffle(listOf(1, 2, 3), Mulberry32(1)).sorted())
    }

    private companion object {
        const val SAMPLES = 40
    }
}

package dev.kevin.kevcloche.domain

import dev.kevin.kevcloche.HEN
import dev.kevin.kevcloche.HOUSE
import dev.kevin.kevcloche.SAMPLE
import dev.kevin.kevcloche.TREE
import dev.kevin.kevcloche.VILLAGER
import dev.kevin.kevcloche.domain.model.Box
import dev.kevin.kevcloche.domain.model.Family
import dev.kevin.kevcloche.domain.model.HuntState
import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.Prop
import dev.kevin.kevcloche.domain.model.PropKind
import dev.kevin.kevcloche.domain.model.Quarter
import dev.kevin.kevcloche.domain.model.Quirk
import dev.kevin.kevcloche.domain.model.Village
import dev.kevin.kevcloche.domain.text.Cabinet
import dev.kevin.kevcloche.domain.text.Explain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class TextTest {
    private fun single(prop: Prop) = Village(Quarter.MARCHE, true, listOf(prop))

    @Test
    fun `chaque anomalie a deux blagues et un indice - chaque element sa phrase`() {
        Oddity.entries.forEach { o ->
            val box = Box(50f, 50f, o.kind.w, o.kind.h)
            val a = Explain.found(single(Prop(o.kind, box, o, look = 0)), 0)
            val b = Explain.found(single(Prop(o.kind, box, o, look = 1)), 0)
            assertNotEquals(a, b, "$o")
            assertTrue(Explain.clue(o).isNotBlank())
            assertTrue(Explain.zone(o).startsWith("Dans la loupe"))
        }
        PropKind.entries.forEach { k -> assertTrue(Explain.cleared(single(Prop(k, Box(50f, 50f, k.w, k.h))), 0).isNotBlank()) }
        Quirk.entries.forEach { q ->
            assertTrue(
                Explain.cleared(single(Prop(q.kind, Box(50f, 50f, q.kind.w, q.kind.h), quirk = q)), 0).contains("Bizarre, mais vrai"),
            )
        }
        assertEquals(
            Family.entries.size,
            Oddity.entries
                .map { Explain.zone(it) }
                .toSet()
                .size,
        )
    }

    @Test
    fun `les fausses alertes sont expliquees et decomptees`() {
        val one = HuntState(SAMPLE, cleared = listOf(VILLAGER), alarms = 1)
        assertTrue(Explain.missed(SAMPLE, VILLAGER, one).endsWith("plus qu’une fausse alerte permise."))
        val roomy = SAMPLE.copy(alerts = 3)
        assertTrue(Explain.missed(roomy, VILLAGER, one).endsWith("Encore 2 fausses alertes permises."))
        assertEquals(Explain.cleared(SAMPLE, VILLAGER), Explain.missed(SAMPLE.copy(alerts = 0), VILLAGER, one))
        assertTrue(Explain.cleared(SAMPLE, HOUSE).startsWith("Une chèvre sur le toit"))
        assertTrue(Explain.lost(SAMPLE).startsWith("2 fausses alertes"))
        assertTrue(Explain.known(SAMPLE, TREE).startsWith("Celui-là, tu l’as déjà trouvé"))
        assertEquals(Explain.cleared(SAMPLE, VILLAGER), Explain.known(SAMPLE, VILLAGER))
        assertFailsWith<IllegalStateException> { Explain.found(SAMPLE, VILLAGER) }
    }

    @Test
    fun `le verdict nomme la performance`() {
        val clean = HuntState(SAMPLE, found = listOf(TREE, HEN))
        assertEquals("2 sur 2, sans une seule fausse alerte : un œil de perroquet !", Explain.verdict(clean, 0))
        assertEquals("2 sur 2 sans indice, avec 1 fausse alerte.", Explain.verdict(clean.copy(cleared = listOf(HOUSE)), 0))
        assertEquals("2 sur 2 sans indice, avec 2 fausses alertes.", Explain.verdict(clean.copy(cleared = listOf(HOUSE, VILLAGER)), 0))
        assertEquals("2 sur 2, avec 3 coups de loupe.", Explain.verdict(clean, 3))
        assertEquals("2 sur 2, avec 1 coup de loupe.", Explain.verdict(clean, 1))
    }

    @Test
    fun `le cabinet range chaque anomalie vue sous un petit nom - par famille`() {
        Oddity.entries.forEach { assertTrue(Cabinet.title(it).isNotBlank()) }
        assertEquals(
            Oddity.entries.size,
            Oddity.entries
                .map { Cabinet.title(it) }
                .toSet()
                .size,
        )
        val shelves = Cabinet.shelves(setOf(Oddity.ARBRE_POISSON, Oddity.MOTO_ROUES_CARREES, Oddity.BALLON_CARRE))
        assertEquals(Family.entries, shelves.map { it.family })
        assertEquals(Oddity.entries.size, shelves.sumOf { it.total })
        assertEquals(listOf(Oddity.ARBRE_POISSON), shelves.first { it.family == Family.PLACE }.seen)
        assertEquals(listOf(Oddity.MOTO_ROUES_CARREES, Oddity.BALLON_CARRE), shelves.first { it.family == Family.FORME }.seen)
        assertTrue(Cabinet.shelves(emptySet()).all { it.seen.isEmpty() })
    }
}

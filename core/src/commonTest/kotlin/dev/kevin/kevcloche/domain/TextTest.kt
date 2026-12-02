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
import dev.kevin.kevcloche.domain.text.Line
import dev.kevin.kevcloche.domain.text.VerdictKind
import dev.kevin.kit.i18n.AppLanguage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class TextTest {
    private fun single(prop: Prop) = Village(Quarter.MARCHE, true, listOf(prop))

    @Test
    fun `chaque anomalie a deux blagues tirees par l'apparence - et son indice en deux marches`() {
        Oddity.entries.forEach { o ->
            val box = Box(50f, 50f, o.kind.w, o.kind.h)
            val a = Explain.found(single(Prop(o.kind, box, o, look = 0)), 0)
            val b = Explain.found(single(Prop(o.kind, box, o, look = 1)), 0)
            assertNotEquals(a, b, "$o")
            assertEquals(a, Explain.found(single(Prop(o.kind, box, o, look = 2)), 0), "$o : les tournures alternent")
            assertEquals(Line.Zone(o.family), Explain.zone(o))
            assertEquals(Line.Clue(o), Explain.clue(o))
        }
        PropKind.entries.forEach { k ->
            assertEquals(Line.Normal(k, 1), Explain.cleared(single(Prop(k, Box(50f, 50f, k.w, k.h), look = -1)), 0))
        }
        Quirk.entries.forEach { q ->
            assertEquals(Line.Curious(q), Explain.cleared(single(Prop(q.kind, Box(50f, 50f, q.kind.w, q.kind.h), quirk = q)), 0))
        }
    }

    @Test
    fun `les fausses alertes sont expliquees et decomptees`() {
        val one = HuntState(SAMPLE, cleared = listOf(VILLAGER), alarms = 1)
        assertEquals(Line.Missed(Line.Normal(PropKind.VILLAGEOIS, 0), 1), Explain.missed(SAMPLE, VILLAGER, one))
        assertEquals(Line.Missed(Line.Normal(PropKind.VILLAGEOIS, 0), 2), Explain.missed(SAMPLE.copy(alerts = 3), VILLAGER, one))
        // Sans limite (scènes d'apprentissage) : l'explication seule, pas de décompte.
        assertEquals(Explain.cleared(SAMPLE, VILLAGER), Explain.missed(SAMPLE.copy(alerts = 0), VILLAGER, one))
        assertEquals(Line.Curious(Quirk.MAISON_CHEVRE_SUR_LE_TOIT), Explain.cleared(SAMPLE, HOUSE))
        assertEquals(Line.Lost(2), Explain.lost(SAMPLE))
        assertEquals(Line.Known(Line.Found(Oddity.ARBRE_POISSON, 0)), Explain.known(SAMPLE, TREE))
        assertEquals(Line.Known(Line.Found(Oddity.POULE_OEUF_CARRE, 1)), Explain.known(SAMPLE, HEN))
        assertEquals(Explain.cleared(SAMPLE, VILLAGER), Explain.known(SAMPLE, VILLAGER))
        assertFailsWith<IllegalStateException> { Explain.found(SAMPLE, VILLAGER) }
    }

    @Test
    fun `le verdict nomme la performance`() {
        val clean = HuntState(SAMPLE, found = listOf(TREE, HEN))
        assertEquals(Line.Verdict(2, 0, 0), Explain.verdict(clean, 0))
        assertEquals(VerdictKind.FLAWLESS, Explain.verdict(clean, 0).kind)
        val missed = Explain.verdict(clean.copy(cleared = listOf(HOUSE, VILLAGER)), 0)
        assertEquals(Line.Verdict(2, 2, 0), missed)
        assertEquals(VerdictKind.MISSES, missed.kind)
        // L'aide de la loupe l'emporte : c'est elle que le verdict retient.
        assertEquals(VerdictKind.HINTS, Explain.verdict(clean.copy(cleared = listOf(HOUSE)), 3).kind)
        assertEquals(3, Explain.verdict(clean, 3).hints)
    }

    @Test
    fun `le cabinet range chaque anomalie vue sous un petit nom - par famille`() {
        assertEquals("Le poisson dans l’arbre", Cabinet.title(Oddity.ARBRE_POISSON))
        assertEquals("The fish in the tree", Cabinet.title(Oddity.ARBRE_POISSON, AppLanguage.ENGLISH))
        val shelves = Cabinet.shelves(setOf(Oddity.ARBRE_POISSON, Oddity.MOTO_ROUES_CARREES, Oddity.BALLON_CARRE))
        assertEquals(Family.entries, shelves.map { it.family })
        assertEquals(Oddity.entries.size, shelves.sumOf { it.total })
        assertEquals(listOf(Oddity.ARBRE_POISSON), shelves.first { it.family == Family.PLACE }.seen)
        assertEquals(listOf(Oddity.MOTO_ROUES_CARREES, Oddity.BALLON_CARRE), shelves.first { it.family == Family.FORME }.seen)
        assertTrue(Cabinet.shelves(emptySet()).all { it.seen.isEmpty() })
    }
}

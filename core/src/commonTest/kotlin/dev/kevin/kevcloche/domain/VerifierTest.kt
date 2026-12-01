package dev.kevin.kevcloche.domain

import dev.kevin.kevcloche.DAY
import dev.kevin.kevcloche.SAMPLE
import dev.kevin.kevcloche.SAMPLE_CLOCK
import dev.kevin.kevcloche.SAMPLE_ITEMS
import dev.kevin.kevcloche.domain.generator.Layout
import dev.kevin.kevcloche.domain.model.Box
import dev.kevin.kevcloche.domain.model.Case
import dev.kevin.kevcloche.domain.model.Clock
import dev.kevin.kevcloche.domain.model.Fact
import dev.kevin.kevcloche.domain.model.Facts
import dev.kevin.kevcloche.domain.model.Gender
import dev.kevin.kevcloche.domain.model.Shop
import dev.kevin.kevcloche.domain.model.Topic
import dev.kevin.kevcloche.domain.model.Witness
import dev.kevin.kevcloche.domain.model.Zone
import dev.kevin.kevcloche.domain.solver.Verdict
import dev.kevin.kevcloche.domain.solver.Verifier
import dev.kevin.kevcloche.person
import dev.kevin.kevcloche.witness
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

/** Le juge refuse toute affaire injuste ou injouable, et dit pourquoi. */
class VerifierTest {
    private fun reason(case: Case): String = assertIs<Verdict.Invalid>(Verifier.verify(case)).reason

    private fun withClaim(
        w: Int,
        fact: Fact,
    ): Case = SAMPLE.copy(witnesses = SAMPLE.witnesses.toMutableList().also { it[w] = it[w].copy(claim = fact) })

    @Test
    fun `l'affaire d'ecole a une seule reponse`() {
        assertEquals(Verdict.Unique(liar = 0, key = SAMPLE_CLOCK), Verifier.verify(SAMPLE))
        assertEquals(0, Verifier.solve(SAMPLE)?.liar)
    }

    @Test
    fun `aucun menteur ou plusieurs menteurs sont refuses`() {
        assertEquals("Aucun témoin n'est contredit", reason(withClaim(0, Fact(Topic.HEURE, 10))))
        assertEquals("Plusieurs témoins sont contredits", reason(withClaim(1, Fact(Topic.BOUTIQUE, Facts.NO))))
        assertNull(Verifier.solve(withClaim(1, Fact(Topic.BOUTIQUE, Facts.NO))))
    }

    @Test
    fun `un sujet montre deux fois est refuse, montre une fois il suffit`() {
        val twice =
            SAMPLE.copy(
                witnesses = listOf(witness("Awa", Topic.MOMENT, Facts.YES), witness("Kofi", Topic.HEURE, 10, gender = Gender.M)),
                items = SAMPLE_ITEMS.take(5) + listOf(person(0, 0), person(1, 1)),
            )
        assertEquals(Verdict.Unique(0, 0), Verifier.verify(twice))
        // Le même sujet montré deux fois : refusé avant même de chercher le menteur.
        val doubled = SAMPLE.copy(items = SAMPLE.items + Clock(3, Layout.at(Zone.GROUND, 0)))
        assertEquals("Deux éléments montrent la même chose", reason(doubled))
    }

    @Test
    fun `structure - cloches, initiales, ciel, personnes`() {
        assertEquals("De 1 à 3 témoins", reason(SAMPLE.copy(witnesses = emptyList())))
        val sameInitial = SAMPLE.witnesses.toMutableList().also { it[1] = it[1].copy(name = "Aminata") }
        assertEquals("Deux témoins ont la même initiale", reason(SAMPLE.copy(witnesses = sameInitial)))
        assertEquals("Il faut un ciel et un seul", reason(SAMPLE.copy(items = SAMPLE.items.drop(1))))
        assertEquals("Chaque témoin doit être sur la photo", reason(SAMPLE.copy(items = SAMPLE.items.dropLast(1))))
        val stranger = SAMPLE.items.dropLast(1) + person(5, 3)
        assertEquals("Chaque témoin doit être sur la photo", reason(SAMPLE.copy(items = stranger)))
        val extra = SAMPLE.items + person(5, 3)
        assertEquals("Personne sans témoin", reason(SAMPLE.copy(items = extra)))
        val badClock = SAMPLE.items.toMutableList().also { it[SAMPLE_CLOCK] = Clock(13, Layout.at(Zone.WALL, 0)) }
        assertEquals("Valeur hors limites sur la photo", reason(SAMPLE.copy(items = badClock)))
    }

    @Test
    fun `mise en page - dans la photo, assez grand, sans chevauchement`() {
        fun moved(box: Box) = SAMPLE.copy(items = SAMPLE.items.toMutableList().also { it[SAMPLE_CLOCK] = Clock(10, box) })
        assertEquals("Élément hors de la photo", reason(moved(Box(99f, 30f, 16f, 16f))))
        assertEquals("Cible trop petite", reason(moved(Box(15f, 34f, 10f, 16f))))
        assertEquals("Deux cibles se chevauchent", reason(moved(Layout.at(Zone.WALL, 2))))
    }

    @Test
    fun `phrases - limites, personnes, doublons, dementis sans detail`() {
        assertEquals("Phrase hors limites", reason(withClaim(0, Fact(Topic.HEURE, 0))))
        assertEquals("Phrase sans personne", reason(withClaim(0, Fact(Topic.CHAPEAU, 1))))
        assertEquals("Phrase sans personne", reason(withClaim(0, Fact(Topic.HEURE, 3, 1))))
        assertEquals("Phrase sur un inconnu", reason(withClaim(0, Fact(Topic.CHAPEAU, 1, 4))))
        assertEquals("Deux phrases sur le même sujet", reason(withClaim(0, Fact(Topic.BOUTIQUE, Facts.YES))))
        // « Il y avait une chèvre » alors qu'aucune n'est sur la photo : démenti sans rien à toucher.
        assertEquals("Phrase démentie sans détail à toucher", reason(withClaim(0, Fact(Topic.CHEVRE, Facts.YES))))
        assertEquals("Phrase démentie sans détail à toucher", reason(withClaim(0, Fact(Topic.VITRE, Facts.YES))))
    }

    @Test
    fun `l'heure sans horloge et l'absence d'une chevre sont permises`() {
        val noClock =
            Case(
                SAMPLE.quarter,
                listOf(DAY, Shop(false, Layout.at(Zone.WALL, 1)), person(0, 0), person(1, 1)),
                listOf(Witness("Awa", Gender.F, Fact(Topic.HEURE, 3)), Witness("Kofi", Gender.M, Fact(Topic.BOUTIQUE, Facts.YES))),
            )
        assertEquals(Verdict.Unique(liar = 1, key = 1), Verifier.verify(noClock))
        val goat = noClock.copy(witnesses = listOf(noClock.witnesses[0].copy(claim = Fact(Topic.CHEVRE, Facts.NO)), noClock.witnesses[1]))
        assertEquals(Verdict.Unique(liar = 1, key = 1), Verifier.verify(goat))
    }
}

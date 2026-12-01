package dev.kevin.kevcloche.domain

import dev.kevin.kevcloche.SAMPLE
import dev.kevin.kevcloche.SAMPLE_CLOCK
import dev.kevin.kevcloche.SAMPLE_SHOP
import dev.kevin.kevcloche.SAMPLE_TEA
import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.domain.generator.Layout
import dev.kevin.kevcloche.domain.model.Balloons
import dev.kevin.kevcloche.domain.model.Cage
import dev.kevin.kevcloche.domain.model.Case
import dev.kevin.kevcloche.domain.model.Fact
import dev.kevin.kevcloche.domain.model.Facts
import dev.kevin.kevcloche.domain.model.FishBasin
import dev.kevin.kevcloche.domain.model.Gender
import dev.kevin.kevcloche.domain.model.Held
import dev.kevin.kevcloche.domain.model.Topic
import dev.kevin.kevcloche.domain.model.Zone
import dev.kevin.kevcloche.domain.text.Explain
import dev.kevin.kevcloche.domain.text.Phrases
import dev.kevin.kevcloche.person
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Les phrases et les explications se lisent en bon français, sans trou ni marque oubliée. */
class TextTest {
    private fun saying(
        case: Case,
        w: Int,
        fact: Fact,
    ): Case = case.copy(witnesses = case.witnesses.mapIndexed { i, x -> if (i == w) x.copy(claim = fact) else x })

    @Test
    fun `nombres, heures, elision et accords`() {
        assertEquals("1 heure", Phrases.hour(1))
        assertEquals("10 heures", Phrases.hour(10))
        assertEquals("aucun poulet", Phrases.count(0, "poulet"))
        assertEquals("un seul poulet", Phrases.count(1, "poulet"))
        assertEquals("trois poulets", Phrases.count(3, "poulet"))
        assertEquals("9 poulets", Phrases.count(9, "poulet"))
        assertEquals("d’Awa", Phrases.de("Awa"))
        assertEquals("d’Habiba", Phrases.de("Habiba"))
        assertEquals("de Yao", Phrases.de("Yao"))
        assertEquals("de Kofi", Phrases.de("Kofi"))
        assertEquals("de ", Phrases.de(""))
        assertEquals("Elle est trempée, les mains d’Esi.", Phrases.fill("[Il|Elle] est [trempé|trempée], les mains %de.", Gender.F, "Esi"))
        assertEquals("Il est trempé, Yao.", Phrases.fill("[Il|Elle] est [trempé|trempée], %n.", Gender.M, "Yao"))
    }

    @Test
    fun `les phrases des cloches - sur le lieu, sur soi, sur un autre`() {
        assertEquals("Il était 8 heures pile, j’ai regardé l’heure.", Phrases.claim(SAMPLE, 0))
        assertEquals("La boutique avait déjà baissé son rideau.", Phrases.claim(SAMPLE, 1))
        assertEquals("Je tenais un panier, c’est tout.", Phrases.claim(SAMPLE, 2))
        val other = saying(SAMPLE, 1, Fact(Topic.CHAPEAU, 1, 0)).let { c -> c.copy(witnesses = c.witnesses.map { it.copy(variant = 1) }) }
        assertEquals("Awa avait un chapeau sur la tête.", Phrases.claim(other, 1))
        for ((topic, noun) in listOf(Topic.POULETS to "poulet", Topic.POISSONS to "poisson", Topic.BALLONS to "ballon")) {
            val counted = saying(SAMPLE, 0, Fact(topic, 2))
            assertTrue(Phrases.claim(counted, 0).contains("deux ${noun}s"))
        }
    }

    @Test
    fun `ce que montre un detail, et pourquoi un toucher tombe a cote`() {
        assertEquals("L’horloge marque 10 heures. Ça ne colle pas avec une des phrases : qui ment ?", Explain.found(SAMPLE, SAMPLE_CLOCK))
        assertEquals("La boutique a baissé son rideau. Comme l’a dit Kofi : rien ne cloche ici.", Explain.missed(SAMPLE, SAMPLE_SHOP, 1))
        assertTrue(Explain.missed(SAMPLE, SAMPLE_TEA, null).endsWith("Aucun témoin n’en parle."))
        assertEquals("Le ciel : plein jour, temps sec. Aucun témoin n’en parle.", Explain.describe(SAMPLE, 0))
        assertEquals("Rien chez Awa ne dément une phrase.", Explain.describe(SAMPLE, 5))
        val crowd = SAMPLE.copy(items = SAMPLE.items + person(Facts.NOBODY, 3))
        assertEquals("Un passant du quartier : il ne témoigne pas.", Explain.describe(crowd, crowd.items.lastIndex))
        assertEquals("Moussa tient un panier.", Explain.shows(SAMPLE, 7, Fact(Topic.MAINS, Held.PANIER.ordinal, 2)))
    }

    @Test
    fun `les quantites se comptent sur la photo`() {
        val counted =
            SAMPLE.copy(
                items =
                    listOf(
                        Cage(1, Layout.at(Zone.GROUND, 0)),
                        FishBasin(3, Layout.at(Zone.GROUND, 1)),
                        Balloons(2, Layout.at(Zone.WALL, 1)),
                    ),
            )
        assertEquals("La cage contient un seul poulet.", Explain.shows(counted, 0, Fact(Topic.POULETS, 1)))
        assertEquals("La bassine contient trois poissons.", Explain.shows(counted, 1, Fact(Topic.POISSONS, 3)))
        assertEquals("On compte deux ballons au mur.", Explain.shows(counted, 2, Fact(Topic.BALLONS, 2)))
    }

    @Test
    fun `accuser a tort explique pourquoi le cloche disait vrai`() {
        val reread = " Relis les autres phrases."
        assertEquals("Kofi disait vrai : ce détail ne dit rien de la boutique.$reread", Explain.wrong(SAMPLE, SAMPLE_CLOCK, 1))
        assertEquals("Moussa disait vrai : ce détail ne dit rien de ce qu’il tenait.$reread", Explain.wrong(SAMPLE, SAMPLE_CLOCK, 2))
        assertEquals("Kofi disait vrai : ce détail lui donne raison. Relis les autres phrases.", Explain.wrong(SAMPLE, SAMPLE_SHOP, 1))
        assertEquals("Awa a menti. L’horloge marque 10 heures.", Explain.solved(SAMPLE, 0, SAMPLE_CLOCK))
    }

    @Test
    fun `les indices guident sans donner la reponse`() {
        assertEquals(
            "Awa parle de l’heure, Kofi de la boutique et Moussa de ce qu’il tenait : vérifie chaque phrase sur la photo.",
            Explain.method(SAMPLE),
        )
        assertEquals("Awa parle de l’heure : cherche sur la photo ce qui la contredit.", Explain.method(Campaign.level(1)))
        assertEquals("Regarde du côté du ciel : un détail y dément un témoin.", Explain.zone(SAMPLE, 0))
        assertTrue(Explain.zone(SAMPLE, SAMPLE_CLOCK).contains("des façades"))
        assertTrue(Explain.zone(SAMPLE, 5).contains("des gens"))
        assertTrue(Explain.zone(SAMPLE, SAMPLE_TEA).contains("du sol"))
        assertEquals("L’horloge marque 10 heures. Qui a parlé de l’heure ?", Explain.compare(SAMPLE, SAMPLE_CLOCK))
        val lie = saying(saying(SAMPLE, 0, Fact(Topic.HEURE, 10)), 2, Fact(Topic.MAINS, Held.SAC.ordinal, 2))
        assertEquals("Moussa tient un panier. Qui a parlé des mains de Moussa ?", Explain.compare(lie, 7))
        assertEquals("du chapeau d’Awa", Explain.subject(SAMPLE, Fact(Topic.CHAPEAU, 1, 0), 1))
        assertEquals("de son pansement", Explain.subject(SAMPLE, Fact(Topic.BANDAGE, 1, 1), 1))
    }

    @Test
    fun `les explications de toute la campagne se lisent`() {
        (1..Campaign.LEVELS).map { Campaign.level(it) }.forEach { case ->
            val texts = listOf(Explain.method(case)) + case.items.indices.map { Explain.describe(case, it) }
            texts.forEach { assertTrue(!it.contains('[') && !it.contains('%') && !it.contains("  "), it) }
        }
    }
}

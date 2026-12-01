package dev.kevin.kevcloche.domain

import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.domain.campaign.Daily
import dev.kevin.kevcloche.domain.campaign.Feature
import dev.kevin.kevcloche.domain.campaign.Lesson
import dev.kevin.kevcloche.domain.generator.Difficulty
import dev.kevin.kevcloche.domain.generator.LieKind
import dev.kevin.kevcloche.domain.model.Case
import dev.kevin.kevcloche.domain.model.Quarter
import dev.kevin.kevcloche.domain.model.TopicKind
import dev.kevin.kevcloche.domain.solver.Verdict
import dev.kevin.kevcloche.domain.solver.Verifier
import dev.kevin.kevcloche.domain.text.Phrases
import dev.kevin.kit.save.fnv1a
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CampaignTest {
    private val cases = (1..Campaign.LEVELS).map { Campaign.level(it) }

    @Test
    fun `les 60 affaires sont justes - un seul cloche contredit, par un seul detail`() {
        cases.forEachIndexed { i, case -> assertIs<Verdict.Unique>(Verifier.verify(case), "affaire ${i + 1}") }
    }

    @Test
    fun `les affaires generees sont figees - la meme empreinte a chaque version`() {
        val print = cases.joinToString("\n") { signature(it) }
        assertEquals(FINGERPRINT, fnv1a(print), "Le générateur a changé : relancer ChoisirGraines et mettre à jour l'empreinte")
    }

    @Test
    fun `les quatre premieres affaires apprennent une regle a la fois`() {
        assertEquals(listOf(Lesson.TAP_DETAIL, Lesson.ACCUSE, Lesson.FIND_THEN_ACCUSE, Lesson.HINT), (1..4).map { Campaign.lesson(it) })
        assertNull(Campaign.lesson(5))
        assertEquals(1, cases[0].witnesses.size)
        assertTrue(cases[1].given)
        assertTrue(cases.drop(1).all { it.witnesses.size == 3 })
        assertTrue(cases.drop(2).none { it.given })
    }

    @Test
    fun `six quartiers de dix, dans l'ordre`() {
        assertEquals(Campaign.STAGES, Quarter.entries.size)
        cases.forEachIndexed { i, case -> assertEquals(Quarter.entries[i / Campaign.STAGE], case.quarter, "affaire ${i + 1}") }
        assertEquals(0, Campaign.stage(1))
        assertEquals(5, Campaign.stage(60))
        assertEquals(5, Campaign.stage(200))
    }

    @Test
    fun `chaque nouveaute est le mensonge de l'affaire ou elle apparait, et jamais avant`() {
        fun lieKind(n: Int): TopicKind =
            cases[n - 1].let {
                it.witnesses[checkNotNull(Verifier.solve(it)).liar]
                    .claim.topic.kind
            }
        assertEquals(TopicKind.COUNT, lieKind(Feature.COUNTING.level))
        assertEquals(TopicKind.PERSON, lieKind(Feature.PEOPLE.level))
        assertEquals(TopicKind.PERSON, lieKind(Feature.HEARSAY.level))
        val hearsay = cases[Feature.HEARSAY.level - 1]
        val s = checkNotNull(Verifier.solve(hearsay))
        assertTrue(hearsay.witnesses[s.liar].claim.person != s.liar)
        for (n in 1 until Feature.COUNTING.level) {
            assertTrue(cases[n - 1].items.none { item -> item.reveals().any { it.topic.kind == TopicKind.COUNT } }, "affaire $n")
        }
        for (n in 1 until Feature.PEOPLE.level) assertTrue(cases[n - 1].witnesses.none { it.claim.topic.personal }, "affaire $n")
        assertEquals(setOf(LieKind.SCENE), Campaign.unlocked(1))
        assertEquals(LieKind.entries.toSet(), Campaign.unlocked(Feature.HEARSAY.level))
        assertEquals(Feature.PASSERBY, Campaign.unlockedAt(Feature.PASSERBY.level))
        assertNull(Campaign.unlockedAt(12))
    }

    @Test
    fun `la difficulte monte de quartier en quartier, et ne repete pas le sujet du mensonge`() {
        val scores = cases.drop(4).map { Difficulty.score(it) }
        val stages = scores.chunked(Campaign.STAGE).map { it.average() }
        for (i in 1 until stages.size) assertTrue(stages[i] > stages[i - 1], "quartiers : $stages")
        for (n in 5..Campaign.LEVELS) assertTrue(kotlin.math.abs(Difficulty.score(cases[n - 1]) - Campaign.target(n)) <= 4, "affaire $n")
        assertTrue(Campaign.target(10) > Campaign.target(9) && Campaign.target(11) < Campaign.target(10))
    }

    @Test
    fun `coffres et affaires corsees`() {
        assertTrue(Campaign.isHard(10) && Campaign.isHard(15) && !Campaign.isHard(5) && !Campaign.isHard(11))
        assertEquals(10, Campaign.toNextChest(0))
        assertEquals(1, Campaign.toNextChest(9))
        assertEquals(10, Campaign.toNextChest(10))
        assertEquals(0, Campaign.chests(9))
        assertEquals(Campaign.STAGES, Campaign.chests(500))
        assertFailsWith<IllegalArgumentException> { Campaign.level(0) }
    }

    @Test
    fun `apres la campagne, les affaires continuent sans fin`() {
        for (n in Campaign.LEVELS + 1..Campaign.LEVELS + 12) {
            val case = Campaign.level(n)
            assertIs<Verdict.Unique>(Verifier.verify(case), "affaire $n")
            assertTrue(Campaign.params(n).passerby)
        }
        assertTrue(Campaign.seed(61) != Campaign.seed(62))
    }

    @Test
    fun `l'affaire du jour est juste tous les jours et la meme pour tous`() {
        for (day in 20_000L until 20_000L + DAYS) assertIs<Verdict.Unique>(Verifier.verify(Daily.level(day)), "jour $day")
        assertEquals(Daily.level(20_500), Daily.level(20_500))
        assertTrue(Daily.level(20_500) != Daily.level(20_501))
    }

    @Test
    fun `la serie du jour avance, se garde ou retombe`() {
        assertEquals(1, Daily.nextStreak(10, -1, 0))
        assertEquals(4, Daily.nextStreak(10, 9, 3))
        assertEquals(3, Daily.nextStreak(10, 10, 3))
        assertEquals(1, Daily.nextStreak(10, 7, 3))
        assertEquals(3, Daily.liveStreak(10, 9, 3))
        assertEquals(0, Daily.liveStreak(10, 8, 3))
    }

    @Test
    fun `toutes les phrases de la campagne se lisent`() {
        cases.forEach { case ->
            case.witnesses.indices.forEach { w ->
                val text = Phrases.claim(case, w)
                assertFalse(text.contains('[') || text.contains('%'), text)
                assertTrue(text.last() in ".!", text)
            }
        }
    }

    /** Empreinte lisible et identique sur toutes les plateformes (positions arrondies au dixième). */
    private fun signature(case: Case): String =
        case.quarter.name + case.given +
            case.items.joinToString { item ->
                val b = item.box
                "${item::class.simpleName}${item.reveals()}@${(b.x * 10).roundToInt()},${(b.y * 10).roundToInt()}"
            } + case.witnesses.joinToString { "${it.name}${it.claim}${it.variant}" }

    private companion object {
        const val DAYS = 120
        const val FINGERPRINT = "e9e63b1a"
    }
}

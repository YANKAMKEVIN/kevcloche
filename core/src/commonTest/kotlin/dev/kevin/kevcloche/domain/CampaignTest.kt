package dev.kevin.kevcloche.domain

import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.domain.campaign.Daily
import dev.kevin.kevcloche.domain.campaign.Feature
import dev.kevin.kevcloche.domain.campaign.Lesson
import dev.kevin.kevcloche.domain.check.Checker
import dev.kevin.kevcloche.domain.generator.Difficulty
import dev.kevin.kevcloche.domain.model.Family
import dev.kevin.kevcloche.domain.model.Quarter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CampaignTest {
    private val levels = (1..Campaign.LEVELS).map { Campaign.level(it) }

    @Test
    fun `les soixante scenes sont toutes justes et figees`() {
        levels.forEachIndexed { i, v ->
            assertEquals(emptyList(), Checker.problems(v), "scène ${i + 1}")
            assertEquals(v, Campaign.level(i + 1))
            assertEquals(Quarter.entries[Campaign.stage(i + 1)], v.quarter)
        }
        assertEquals(levels.size, levels.toSet().size)
    }

    @Test
    fun `le tutoriel monte d'une anomalie a la fois - le premier niveau se gagne en un geste`() {
        assertEquals(listOf(1, 2, 3, 4), levels.take(4).map { it.anomalies.size })
        assertEquals(0, levels[0].alerts)
        assertEquals(0, levels[1].alerts)
        assertTrue(levels[2].alerts > 0)
        assertEquals(Lesson.entries, (1..4).map { Campaign.lesson(it) })
        assertNull(Campaign.lesson(5))
        (5..Campaign.LEVELS).forEach { assertEquals(5, levels[it - 1].anomalies.size, "scène $it") }
    }

    @Test
    fun `les familles s'ouvrent a leur heure et la nouveaute est dans sa scene`() {
        levels.forEachIndexed { i, v ->
            val n = i + 1
            val allowed = Campaign.families(n)
            assertTrue(v.props.mapNotNull { it.oddity?.family }.all { it in allowed }, "scène $n")
            if (n < Feature.CURIOSITES.level) assertTrue(v.props.none { it.quirk != null }, "scène $n")
        }
        assertTrue(levels[10].props.any { it.oddity?.family == Family.PESANTEUR })
        assertTrue(levels[20].props.any { it.oddity?.family == Family.NOMBRE })
        assertTrue(levels[30].props.any { it.oddity?.family == Family.OMBRE })
        assertTrue(levels[40].props.any { it.quirk != null })
        assertEquals(Feature.PESANTEUR, Campaign.unlockedAt(11))
        assertNull(Campaign.unlockedAt(12))
    }

    @Test
    fun `la difficulte monte de coin en coin`() {
        val stages =
            (4 until Campaign.LEVELS).groupBy { it / Campaign.STAGE }.values.map { idx ->
                idx.map { Difficulty.score(levels[it]) }.average()
            }
        stages.zipWithNext().forEach { (a, b) -> assertTrue(b > a, "moyennes $stages") }
        assertTrue(
            levels
                .take(4)
                .map { it.props.size }
                .zipWithNext()
                .all { (a, b) -> b >= a },
        )
    }

    @Test
    fun `apres la campagne - les scenes continuent sans fin`() {
        (61..75).forEach { assertTrue(Checker.valid(Campaign.level(it)), "scène $it") }
        assertEquals(Campaign.STAGES - 1, Campaign.stage(200))
        assertFailsWith<IllegalArgumentException> { Campaign.level(0) }
    }

    @Test
    fun `coffres et scenes corsees`() {
        assertEquals(10, Campaign.toNextChest(0))
        assertEquals(1, Campaign.toNextChest(9))
        assertEquals(10, Campaign.toNextChest(10))
        assertEquals(0, Campaign.chests(9))
        assertEquals(6, Campaign.chests(99))
        assertFalse(Campaign.isHard(5))
        assertTrue(Campaign.isHard(10))
        assertTrue(Campaign.isHard(15))
        assertFalse(Campaign.isHard(16))
        assertTrue(Campaign.params(15).props > Campaign.params(14).props)
    }

    @Test
    fun `la scene du jour change chaque jour et fait la serie`() {
        (20_000L until 20_030L).forEach { d ->
            val v = Daily.level(d)
            assertTrue(Checker.valid(v), "jour $d")
            assertEquals(5, v.anomalies.size)
            assertEquals(v, Daily.level(d))
        }
        assertTrue(Daily.level(20_000L) != Daily.level(20_001L))
        assertEquals(20_000L + 500_000L, Daily.seed(20_000L))
        assertEquals(4, Daily.nextStreak(10, 10, 4))
        assertEquals(5, Daily.nextStreak(11, 10, 4))
        assertEquals(1, Daily.nextStreak(13, 10, 4))
        assertEquals(4, Daily.liveStreak(11, 10, 4))
        assertEquals(0, Daily.liveStreak(12, 10, 4))
    }
}

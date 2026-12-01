package dev.kevin.kevcloche.domain

import dev.kevin.kevcloche.SAMPLE
import dev.kevin.kevcloche.SAMPLE_CLOCK
import dev.kevin.kevcloche.SAMPLE_SHOP
import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.domain.model.MoveResult
import dev.kevin.kevcloche.domain.model.Status
import dev.kevin.kevcloche.domain.rules.Rules
import dev.kevin.kevcloche.domain.session.GameSession
import dev.kevin.kevcloche.domain.session.HintStep
import dev.kevin.kevcloche.domain.session.SavedRun
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SessionTest {
    @Test
    fun `sans aide ni erreur, trois etoiles`() {
        val s = GameSession(SAMPLE)
        assertEquals(0, s.solution.liar)
        assertIs<MoveResult.Found>(s.inspect(SAMPLE_CLOCK))
        assertIs<MoveResult.Solved>(s.accuse(0))
        assertEquals(3, s.stars())
        assertEquals(listOf(SAMPLE_CLOCK, Rules.ACCUSE), s.moves)
    }

    @Test
    fun `un toucher a cote coute une etoile, un indice deux`() {
        val s = GameSession(SAMPLE)
        assertIs<MoveResult.Missed>(s.inspect(SAMPLE_SHOP))
        s.inspect(SAMPLE_CLOCK)
        s.accuse(0)
        assertEquals(2, s.stars())
        val helped = GameSession(SAMPLE)
        helped.hint()
        assertEquals(1, helped.stars())
    }

    @Test
    fun `les indices avancent d'une marche - methode, loupe, comparaison`() {
        val s = GameSession(SAMPLE)
        val method = checkNotNull(s.hint())
        assertEquals(HintStep.METHOD, method.step)
        assertNull(method.focus)
        val zone = checkNotNull(s.hint())
        assertEquals(HintStep.ZONE, zone.step)
        assertEquals(SAMPLE_CLOCK, zone.focus)
        s.inspect(SAMPLE_CLOCK)
        assertEquals(HintStep.COMPARE, s.hint()?.step)
        assertEquals(3, s.hints)
        assertEquals(HintStep.COMPARE, GameSession(Campaign.level(2)).hint()?.step)
    }

    @Test
    fun `une fausse accusation se reprend juste avant`() {
        val s = GameSession(SAMPLE)
        assertFalse(s.retry())
        s.inspect(SAMPLE_CLOCK)
        assertIs<MoveResult.Wrong>(s.accuse(1))
        assertEquals(Status.LOST, s.state.status)
        assertNull(s.hint())
        assertTrue(s.canRetry)
        assertTrue(s.retry())
        assertEquals(1, s.retries)
        assertEquals(SAMPLE_CLOCK, s.state.found)
        assertIs<MoveResult.Solved>(s.accuse(0))
        assertEquals(2, s.stars())
        assertEquals(SavedRun(listOf(SAMPLE_CLOCK, Rules.ACCUSE), 1, 0), s.snapshot())
    }

    @Test
    fun `recommencer efface tout`() {
        val s = GameSession(SAMPLE, SavedRun(listOf(SAMPLE_SHOP, SAMPLE_CLOCK), retries = 2, hints = 1))
        assertEquals(SAMPLE_CLOCK, s.state.found)
        assertEquals(1, s.state.misses)
        s.restart()
        assertEquals(SavedRun(), s.snapshot())
        assertEquals(Rules.initial(SAMPLE), s.state)
    }

    @Test
    fun `une sauvegarde abimee s'arrete au premier geste sans effet`() {
        val s = GameSession(SAMPLE, SavedRun(listOf(99, SAMPLE_CLOCK)))
        assertNull(s.state.found)
        assertTrue(s.moves.isEmpty())
        assertEquals(MoveResult.Ignored, s.inspect(99))
        assertEquals(MoveResult.NeedDetail, s.accuse(0))
    }

    @Test
    fun `une affaire injuste est refusee`() {
        val unfair = SAMPLE.copy(witnesses = SAMPLE.witnesses.drop(1))
        assertFailsWith<IllegalStateException> { GameSession(unfair) }
    }
}

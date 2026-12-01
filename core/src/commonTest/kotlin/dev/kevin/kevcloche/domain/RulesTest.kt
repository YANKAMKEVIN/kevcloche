package dev.kevin.kevcloche.domain

import dev.kevin.kevcloche.SAMPLE
import dev.kevin.kevcloche.SAMPLE_CLOCK
import dev.kevin.kevcloche.SAMPLE_MOTO
import dev.kevin.kevcloche.SAMPLE_SHOP
import dev.kevin.kevcloche.SAMPLE_TEA
import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.domain.model.Fact
import dev.kevin.kevcloche.domain.model.Facts
import dev.kevin.kevcloche.domain.model.MoveResult
import dev.kevin.kevcloche.domain.model.Status
import dev.kevin.kevcloche.domain.model.Topic
import dev.kevin.kevcloche.domain.rules.Rules
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RulesTest {
    private val start = Rules.initial(SAMPLE)

    @Test
    fun `un element contredit une phrase s'il montre le meme sujet autrement`() {
        val clock = SAMPLE.items[SAMPLE_CLOCK]
        assertTrue(Rules.contradicts(clock, Fact(Topic.HEURE, 8)))
        assertTrue(Rules.confirms(clock, Fact(Topic.HEURE, 10)))
        assertTrue(!Rules.contradicts(clock, Fact(Topic.THE, 1)) && !Rules.confirms(clock, Fact(Topic.THE, 1)))
        assertEquals(listOf(SAMPLE_CLOCK to 0), Rules.contradictions(SAMPLE))
    }

    @Test
    fun `toucher le detail qui cloche l'entoure`() {
        val found = assertIs<MoveResult.Found>(Rules.inspect(start, SAMPLE_CLOCK))
        assertEquals(SAMPLE_CLOCK, found.state.found)
        assertEquals(Status.PLAYING, found.state.status)
        assertEquals(MoveResult.Ignored, Rules.inspect(found.state, SAMPLE_CLOCK))
    }

    @Test
    fun `toucher a cote dit qui le detail confirme`() {
        val shop = assertIs<MoveResult.Missed>(Rules.inspect(start, SAMPLE_SHOP))
        assertEquals(1, shop.confirms)
        assertEquals(1, shop.state.misses)
        val tea = assertIs<MoveResult.Missed>(Rules.inspect(shop.state, SAMPLE_TEA))
        assertNull(tea.confirms)
        assertEquals(2, tea.state.misses)
        val moussa = assertIs<MoveResult.Missed>(Rules.inspect(start, 7))
        assertEquals(2, moussa.confirms)
        assertNull(assertIs<MoveResult.Missed>(Rules.inspect(start, SAMPLE_MOTO)).confirms)
    }

    @Test
    fun `on n'accuse pas sans preuve, puis le bon cloche gagne et le mauvais perd`() {
        assertEquals(MoveResult.NeedDetail, Rules.accuse(start, 0))
        val found = (Rules.inspect(start, SAMPLE_CLOCK) as MoveResult.Found).state
        val wrong = assertIs<MoveResult.Wrong>(Rules.accuse(found, 1))
        assertEquals(Status.LOST, wrong.state.status)
        assertEquals(1, wrong.state.accused)
        assertEquals(MoveResult.Ignored, Rules.accuse(wrong.state, 0))
        assertEquals(MoveResult.Ignored, Rules.inspect(wrong.state, 0))
        val won = assertIs<MoveResult.Solved>(Rules.accuse(found, 0))
        assertEquals(Status.WON, won.state.status)
        assertEquals(MoveResult.Ignored, Rules.accuse(found, 7))
        assertEquals(MoveResult.Ignored, Rules.inspect(found, 99))
    }

    @Test
    fun `les gestes codes se rejouent`() {
        val found = checkNotNull(Rules.stateOf(Rules.play(start, SAMPLE_CLOCK)))
        assertEquals(Status.WON, Rules.stateOf(Rules.play(found, Rules.ACCUSE))?.status)
        assertNull(Rules.stateOf(MoveResult.NeedDetail))
        assertNull(Rules.stateOf(MoveResult.Ignored))
    }

    @Test
    fun `un seul cloche - trouver le detail suffit, en un geste`() {
        val one = Campaign.level(1)
        val key = Rules.contradictions(one).single().first
        val solved = assertIs<MoveResult.Solved>(Rules.inspect(Rules.initial(one), key))
        assertEquals(Status.WON, solved.state.status)
    }

    @Test
    fun `une affaire donnee commence detail entoure`() {
        val two = Campaign.level(2)
        assertTrue(two.given)
        val s = Rules.initial(two)
        assertEquals(Rules.contradictions(two).single().first, s.found)
        assertEquals(Facts.NO, two.witnesses[0].claim.value)
    }
}

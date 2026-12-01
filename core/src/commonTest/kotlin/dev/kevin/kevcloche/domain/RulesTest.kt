package dev.kevin.kevcloche.domain

import dev.kevin.kevcloche.CLOUD
import dev.kevin.kevcloche.HEN
import dev.kevin.kevcloche.HOUSE
import dev.kevin.kevcloche.SAMPLE
import dev.kevin.kevcloche.TREE
import dev.kevin.kevcloche.VILLAGER
import dev.kevin.kevcloche.domain.model.Box
import dev.kevin.kevcloche.domain.model.Circle
import dev.kevin.kevcloche.domain.model.Family
import dev.kevin.kevcloche.domain.model.MoveResult
import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.Prop
import dev.kevin.kevcloche.domain.model.PropKind
import dev.kevin.kevcloche.domain.model.Quirk
import dev.kevin.kevcloche.domain.model.Scene
import dev.kevin.kevcloche.domain.model.Status
import dev.kevin.kevcloche.domain.rules.Rules
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RulesTest {
    private val start = Rules.initial(SAMPLE)

    @Test
    fun `trouver toutes les anomalies gagne la scene`() {
        assertEquals(listOf(TREE, HEN), SAMPLE.anomalies)
        assertEquals(2, start.left)
        val first = assertIs<MoveResult.Found>(Rules.inspect(start, TREE))
        assertEquals(1, first.state.left)
        val won = assertIs<MoveResult.Won>(Rules.inspect(first.state, HEN))
        assertEquals(Status.WON, won.state.status)
        assertEquals(listOf(TREE, HEN), won.state.found)
        assertEquals(MoveResult.Ignored, Rules.inspect(won.state, CLOUD))
    }

    @Test
    fun `une fausse alerte compte - la curiosite aussi - et la derniere arrete la partie`() {
        val missed = assertIs<MoveResult.Missed>(Rules.inspect(start, HOUSE))
        assertEquals(1, missed.state.alarms)
        assertEquals(listOf(HOUSE), missed.state.cleared)
        assertEquals(MoveResult.Known(HOUSE), Rules.inspect(missed.state, HOUSE))
        val lost = assertIs<MoveResult.Lost>(Rules.inspect(missed.state, VILLAGER))
        assertEquals(Status.LOST, lost.state.status)
        val again = checkNotNull(Rules.retry(lost.state))
        assertEquals(Status.PLAYING, again.status)
        assertEquals(0, again.alarms)
        assertEquals(listOf(HOUSE, VILLAGER), again.cleared)
        assertNull(Rules.retry(again))
    }

    @Test
    fun `sans limite d'alertes - on ne perd jamais`() {
        var s = Rules.initial(SAMPLE.copy(alerts = 0))
        for (p in listOf(CLOUD, HOUSE, VILLAGER)) s = checkNotNull(Rules.stateOf(Rules.inspect(s, p)))
        assertEquals(Status.PLAYING, s.status)
        assertEquals(3, s.alarms)
    }

    @Test
    fun `les gestes se rejouent - les autres sont sans effet`() {
        assertEquals(MoveResult.Ignored, Rules.inspect(start, 42))
        assertEquals(MoveResult.Known(TREE), Rules.inspect(Rules.stateOf(Rules.inspect(start, TREE))!!, TREE))
        assertNull(Rules.replay(start, -3))
        assertNull(Rules.replay(start, Rules.RETRY))
        assertEquals(listOf(TREE), Rules.replay(start, TREE)?.found)
        assertNull(Rules.stateOf(MoveResult.Ignored))
    }

    @Test
    fun `boites - cercles et ombres`() {
        val b = Box(10f, 10f, 4f, 6f)
        assertTrue(b.contains(12f, 13f))
        assertFalse(b.contains(12.1f, 13f))
        assertTrue(b.overlaps(Box(15f, 10f, 4f, 4f), margin = 1.5f))
        assertFalse(b.overlaps(Box(15f, 10f, 4f, 4f)))
        assertFalse(Box(1f, 1f, 4f, 4f).inside)
        assertTrue(Circle(0f, 0f, 10f).covers(Box(0f, 0f, 6f, 6f)))
        assertFalse(Circle(0f, 0f, 3f).covers(Box(0f, 0f, 6f, 6f)))
        assertEquals(1, SAMPLE.shadowSide)
        assertEquals(1, SAMPLE.shadowOf(VILLAGER))
        val shadowy = SAMPLE.copy(props = SAMPLE.props + Prop(PropKind.CHEVRE, Box.standing(50f, 120f, 20f, 16f), Oddity.CHEVRE_OMBRE))
        assertEquals(-1, shadowy.shadowOf(5))
        assertTrue(SAMPLE.sun.left < Scene.WIDTH / 2)
        assertTrue(SAMPLE.copy(sunLeft = false).sun.left > Scene.WIDTH / 2)
    }

    @Test
    fun `le catalogue est coherent`() {
        PropKind.entries.forEach {
            assertTrue(it.w >= Scene.MIN_TARGET && it.h >= Scene.MIN_TARGET, "$it")
            assertTrue(it.oddities.isNotEmpty(), "$it sans anomalie")
        }
        Family.entries.forEach { f -> assertTrue(Oddity.entries.count { it.family == f } >= 3, "$f") }
        Oddity.entries.forEach { assertTrue(it.subtle in 1..3) }
        Quirk.entries.forEach { assertTrue(it in it.kind.quirks) }
        assertFalse(PropKind.NUAGE.casts)
        assertTrue(PropKind.CHEVRE.casts)
        assertFailsWith<IllegalArgumentException> { Prop(PropKind.NUAGE, Box(0f, 0f, 1f, 1f), Oddity.BALLON_CARRE) }
        assertFailsWith<IllegalArgumentException> { Prop(PropKind.NUAGE, Box(0f, 0f, 1f, 1f), quirk = Quirk.MOTO_CHARGEMENT_GEANT) }
        assertFailsWith<IllegalArgumentException> {
            Prop(PropKind.MOTO, Box(0f, 0f, 1f, 1f), Oddity.MOTO_OMBRE, Quirk.MOTO_CHARGEMENT_GEANT)
        }
    }
}

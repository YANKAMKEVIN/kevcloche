package dev.kevin.kevcloche.domain

import dev.kevin.kevcloche.HEN
import dev.kevin.kevcloche.HOUSE
import dev.kevin.kevcloche.SAMPLE
import dev.kevin.kevcloche.TREE
import dev.kevin.kevcloche.VILLAGER
import dev.kevin.kevcloche.domain.model.Box
import dev.kevin.kevcloche.domain.model.Family
import dev.kevin.kevcloche.domain.model.MoveResult
import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.Scene
import dev.kevin.kevcloche.domain.model.Status
import dev.kevin.kevcloche.domain.rules.Rules
import dev.kevin.kevcloche.domain.session.GameSession
import dev.kevin.kevcloche.domain.session.HintStep
import dev.kevin.kevcloche.domain.session.Loupe
import dev.kevin.kevcloche.domain.session.SavedRun
import dev.kevin.kevcloche.domain.text.Line
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SessionTest {
    @Test
    fun `trois etoiles sans aide - deux avec un indice - une au-dela`() {
        val s = GameSession(SAMPLE)
        assertEquals(3, s.stars())
        s.inspect(HOUSE)
        assertEquals(3, s.stars())
        s.inspect(VILLAGER)
        assertEquals(Status.LOST, s.state.status)
        assertTrue(s.canRetry)
        assertTrue(s.retry())
        assertFalse(s.retry())
        assertEquals(1, s.stars())
        s.restart()
        assertEquals(3, s.stars())
        s.hint()
        assertEquals(2, s.stars())
        s.hint()
        assertEquals(1, s.stars())
        assertIs<MoveResult.Found>(s.inspect(TREE))
        assertIs<MoveResult.Won>(s.inspect(HEN))
        assertNull(s.hint())
    }

    @Test
    fun `l'indice pose une grande loupe puis la resserre - puis passe a l'anomalie suivante`() {
        val s = GameSession(SAMPLE)
        val wide = checkNotNull(s.hint())
        assertEquals(HintStep.WIDE, wide.step)
        // La plus voyante d'abord : le poisson dans le manguier.
        assertEquals(TREE, wide.target)
        assertTrue(wide.loupe.covers(SAMPLE.props[TREE].box))
        assertEquals(Line.Zone(Family.PLACE), wide.line)
        val tight = checkNotNull(s.hint())
        assertEquals(HintStep.TIGHT, tight.step)
        assertEquals(Line.Clue(Oddity.ARBRE_POISSON), tight.line)
        assertEquals(TREE, tight.target)
        assertTrue(tight.loupe.r < wide.loupe.r)
        assertTrue(tight.loupe.covers(SAMPLE.props[TREE].box))
        s.inspect(TREE)
        val next = checkNotNull(s.hint())
        assertEquals(HintStep.WIDE, next.step)
        assertEquals(HEN, next.target)
        assertEquals(3, s.hints)
    }

    @Test
    fun `la loupe couvre toujours l'element sans le centrer`() {
        listOf(Box(5f, 5f, 14f, 14f), Box(50f, 62f, 26f, 26f), Box(90f, 110f, 24f, 17f), Box(Scene.WIDTH / 2, Scene.HEIGHT / 2, 14f, 14f))
            .forEach { b ->
                val w = Loupe.wide(b)
                assertTrue(w.covers(b), "$b")
                assertTrue(Loupe.tight(b).covers(b), "$b")
                assertTrue(w.r >= 26f)
                assertTrue(w.x != b.x || w.y != b.y)
            }
    }

    @Test
    fun `une partie sauvegardee se rejoue - une sauvegarde abimee s'arrete au premier geste sans effet`() {
        val s = GameSession(SAMPLE)
        s.inspect(HOUSE)
        s.inspect(VILLAGER)
        s.retry()
        s.inspect(TREE)
        s.hint()
        val saved = s.snapshot()
        assertEquals(SavedRun(listOf(HOUSE, VILLAGER, Rules.RETRY, TREE), 1, 1), saved)
        val again = GameSession(SAMPLE, saved)
        assertEquals(s.state, again.state)
        assertEquals(1, again.retries)
        val broken = GameSession(SAMPLE, SavedRun(listOf(TREE, 77, HEN)))
        assertEquals(listOf(TREE), broken.state.found)
        assertEquals(listOf(TREE), broken.moves)
        assertEquals(MoveResult.Ignored, broken.inspect(-1))
    }
}

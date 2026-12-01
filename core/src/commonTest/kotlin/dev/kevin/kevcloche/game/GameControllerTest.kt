package dev.kevin.kevcloche.game

import dev.kevin.kevcloche.FakeProgressRepository
import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.domain.campaign.Daily
import dev.kevin.kevcloche.domain.campaign.Feature
import dev.kevin.kevcloche.domain.campaign.Lesson
import dev.kevin.kevcloche.domain.model.DailyProgress
import dev.kevin.kevcloche.domain.model.MoveResult
import dev.kevin.kevcloche.domain.model.Progress
import dev.kevin.kevcloche.domain.model.Status
import dev.kevin.kevcloche.domain.rules.Rules
import dev.kevin.kevcloche.domain.session.HintStep
import dev.kevin.kevcloche.domain.session.SavedRun
import dev.kevin.kevcloche.domain.solver.Verifier
import dev.kevin.kevcloche.domain.text.Explain
import dev.kevin.kevcloche.domain.usecase.ObserveProgressUseCase
import dev.kevin.kevcloche.domain.usecase.RecordDailyWinUseCase
import dev.kevin.kevcloche.domain.usecase.RecordWinUseCase
import dev.kevin.kevcloche.domain.usecase.SaveDailyRunUseCase
import dev.kevin.kevcloche.domain.usecase.SaveRunUseCase
import dev.kevin.kevcloche.scene.Timing
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Enregistre les sons demandés, dans l'ordre. */
private class RecordingFeedback : CaseFeedback {
    val log = ArrayList<String>()

    override fun appear() = log.add("appear").let { }

    override fun found() = log.add("found").let { }

    override fun miss() = log.add("miss").let { }

    override fun stamp() = log.add("stamp").let { }

    override fun wrong() = log.add("wrong").let { }

    override fun needDetail() = log.add("need").let { }

    override fun retry() = log.add("retry").let { }

    override fun hint() = log.add("hint").let { }

    override fun win() = log.add("win").let { }

    override fun lose() = log.add("lose").let { }
}

@OptIn(ExperimentalCoroutinesApi::class)
class GameControllerTest {
    private val feedback = RecordingFeedback()
    private val three = Campaign.level(3)
    private val answer = checkNotNull(Verifier.solve(three))
    private val innocent = (answer.liar + 1) % 3

    /** Un élément qui ne contredit personne. */
    private val beside = three.items.indices.first { Rules.inspect(Rules.initial(three), it) is MoveResult.Missed }

    private fun TestScope.controller(
        mode: GameMode,
        repo: FakeProgressRepository = FakeProgressRepository(),
        timing: Timing = Timing.INSTANT,
    ): GameController {
        val deps =
            GameDeps(
                ObserveProgressUseCase(repo),
                SaveRunUseCase(repo),
                SaveDailyRunUseCase(repo),
                RecordWinUseCase(repo),
                RecordDailyWinUseCase(repo),
                feedback,
                timing,
                clock = { currentTime },
            )
        return GameController(mode, deps, backgroundScope).also { settle() }
    }

    private fun TestScope.settle() {
        advanceTimeBy(60_000)
        runCurrent()
    }

    private fun TestScope.send(
        c: GameController,
        vararg events: GameEvent,
    ) {
        events.forEach { c.onEvent(it) }
        settle()
    }

    @Test
    fun `la premiere affaire montre le detail et se gagne en un geste`() =
        runTest {
            val repo = FakeProgressRepository()
            val c = controller(GameMode.Route(1), repo)
            val key = Rules.contradictions(c.case).single().first
            assertEquals(Lesson.TAP_DETAIL, c.state.value.lesson)
            assertEquals(key, c.state.value.pointAt)
            assertEquals(Feature.COUNTING, c.state.value.upcoming)
            assertEquals(
                "Awa",
                c.state.value.witnesses
                    .single()
                    .name,
            )
            send(c, GameEvent.ItemTapped(key))
            val won = assertIs<Overlay.Won>(c.state.value.overlay)
            assertEquals(3, won.stars)
            assertEquals(9, won.toChest)
            assertEquals(-1, won.chest)
            assertTrue(won.verdict.startsWith("Awa a menti."))
            assertEquals(0, c.state.value.liar)
            assertNull(c.state.value.pointAt)
            assertEquals(2, repo.progress.value.level)
            assertNull(repo.progress.value.run)
            assertEquals(listOf("appear", "found", "stamp", "win"), feedback.log)
        }

    @Test
    fun `toucher a cote explique, trouver puis accuser gagne`() =
        runTest {
            val repo = FakeProgressRepository(Progress(level = 3, stars = listOf(3, 3)))
            val c = controller(GameMode.Route(3), repo)
            send(c, GameEvent.WitnessTapped(answer.liar))
            assertEquals(
                Explain.NEED_DETAIL,
                c.state.value.note
                    ?.text,
            )
            send(c, GameEvent.ItemTapped(beside))
            assertEquals(
                Tone.WARN,
                c.state.value.note
                    ?.tone,
            )
            assertEquals(1, c.state.value.game.misses)
            assertEquals(2, c.state.value.stars)
            assertTrue(c.state.value.canRestart)
            send(c, GameEvent.ItemTapped(answer.key))
            assertEquals(
                Tone.GOOD,
                c.state.value.note
                    ?.tone,
            )
            assertEquals(
                listOf(beside, answer.key),
                repo.progress.value.run
                    ?.moves,
            )
            send(c, GameEvent.WitnessTapped(answer.liar))
            assertEquals(2, assertIs<Overlay.Won>(c.state.value.overlay).stars)
            assertEquals(listOf(3, 3, 2), repo.progress.value.stars)
            assertEquals(listOf("appear", "need", "miss", "found", "stamp", "win"), feedback.log)
        }

    @Test
    fun `accuser a tort explique, puis se reprend en un toucher`() =
        runTest {
            val repo = FakeProgressRepository(Progress(level = 3))
            val c = controller(GameMode.Route(3), repo)
            send(c, GameEvent.ItemTapped(answer.key), GameEvent.WitnessTapped(innocent))
            val lost = assertIs<Overlay.Lost>(c.state.value.overlay)
            assertEquals(Explain.wrong(three, answer.key, innocent), lost.reason)
            assertEquals(Status.LOST, c.state.value.game.status)
            assertTrue(c.state.value.canRetry)
            assertTrue(feedback.log.containsAll(listOf("wrong", "lose")))
            // Une enquête perdue reprend sur son échec à la réouverture.
            assertIs<Overlay.Lost>(controller(GameMode.Route(3), repo).state.value.overlay)
            send(c, GameEvent.RetryClicked)
            assertEquals(Overlay.None, c.state.value.overlay)
            assertEquals(answer.key, c.state.value.game.found)
            assertEquals(
                1,
                repo.progress.value.run
                    ?.retries,
            )
            send(c, GameEvent.WitnessTapped(answer.liar))
            assertEquals(2, assertIs<Overlay.Won>(c.state.value.overlay).stars)
        }

    @Test
    fun `les indices avancent, la loupe se pose, recommencer efface tout`() =
        runTest {
            val repo = FakeProgressRepository(Progress(level = 3))
            val c = controller(GameMode.Route(3), repo)
            assertEquals(3, c.state.value.stars)
            send(c, GameEvent.HintClicked)
            assertEquals(
                HintStep.METHOD,
                c.state.value.hint
                    ?.step,
            )
            assertEquals(1, c.state.value.stars)
            send(c, GameEvent.HintClicked)
            assertEquals(
                answer.key,
                c.state.value.hint
                    ?.focus,
            )
            send(c, GameEvent.HintDismissed)
            assertNull(c.state.value.hint)
            assertEquals(
                2,
                repo.progress.value.run
                    ?.hints,
            )
            send(c, GameEvent.ItemTapped(answer.key), GameEvent.RestartClicked)
            assertNull(c.state.value.game.found)
            assertFalse(c.state.value.canRestart)
            assertNull(repo.progress.value.run)
            send(c, GameEvent.ItemTapped(answer.key), GameEvent.WitnessTapped(answer.liar))
            assertEquals(3, assertIs<Overlay.Won>(c.state.value.overlay).stars)
        }

    @Test
    fun `la pause bloque les gestes`() =
        runTest {
            val c = controller(GameMode.Route(3), FakeProgressRepository(Progress(level = 3)))
            send(c, GameEvent.PauseClicked, GameEvent.ItemTapped(answer.key), GameEvent.WitnessTapped(0), GameEvent.HintClicked)
            assertEquals(Overlay.Pause, c.state.value.overlay)
            assertNull(c.state.value.game.found)
            send(c, GameEvent.ResumeClicked, GameEvent.ResumeClicked, GameEvent.NextClicked, GameEvent.HomeClicked, GameEvent.RetryClicked)
            assertEquals(Overlay.None, c.state.value.overlay)
        }

    @Test
    fun `l'issue attend la fin des animations`() =
        runTest {
            val timing = Timing()
            val c = controller(GameMode.Route(3), FakeProgressRepository(Progress(level = 3)), timing)
            c.onEvent(GameEvent.ItemTapped(answer.key))
            c.onEvent(GameEvent.WitnessTapped(answer.liar))
            runCurrent()
            assertEquals(Overlay.None, c.state.value.overlay)
            assertTrue(c.scene.animating(currentTime))
            advanceTimeBy(timing.ringMs + timing.stampMs + 1)
            runCurrent()
            assertIs<Overlay.Won>(c.state.value.overlay)
        }

    @Test
    fun `le coffre s'ouvre a la dixieme affaire, la nouveaute s'annonce`() =
        runTest {
            val repo = FakeProgressRepository(Progress(level = 10, stars = List(9) { 3 }))
            val c = controller(GameMode.Route(10), repo)
            val s = checkNotNull(Verifier.solve(c.case))
            send(c, GameEvent.ItemTapped(s.key), GameEvent.WitnessTapped(s.liar))
            val won = assertIs<Overlay.Won>(c.state.value.overlay)
            assertEquals(0, won.chest)
            assertEquals(0, won.toChest)
            assertEquals(Feature.COUNTING, won.unlocks)
        }

    @Test
    fun `l'affaire du jour se sauvegarde a part et fait la serie`() =
        runTest {
            val day = 20_500L
            val repo = FakeProgressRepository(Progress(daily = DailyProgress(lastWin = day - 1, streak = 4)))
            val c = controller(GameMode.Daily(day), repo)
            assertNull(c.state.value.lesson)
            assertNull(c.state.value.upcoming)
            val s = checkNotNull(Verifier.solve(Daily.level(day)))
            send(c, GameEvent.ItemTapped(s.key))
            assertEquals(day, repo.progress.value.daily.runDay)
            assertEquals(
                listOf(s.key),
                repo.progress.value.daily.run
                    ?.moves,
            )
            assertEquals(
                s.key,
                controller(GameMode.Daily(day), repo)
                    .state.value.game.found,
            )
            send(c, GameEvent.WitnessTapped(s.liar))
            val won = assertIs<Overlay.Won>(c.state.value.overlay)
            assertEquals(5, won.streak)
            assertEquals(-1, won.chest)
        }
}

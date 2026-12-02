package dev.kevin.kevcloche.game

import dev.kevin.kevcloche.FakeProgressRepository
import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.domain.campaign.Daily
import dev.kevin.kevcloche.domain.campaign.Feature
import dev.kevin.kevcloche.domain.campaign.Lesson
import dev.kevin.kevcloche.domain.model.DailyProgress
import dev.kevin.kevcloche.domain.model.Progress
import dev.kevin.kevcloche.domain.model.Status
import dev.kevin.kevcloche.domain.rules.Rules
import dev.kevin.kevcloche.domain.session.HintStep
import dev.kevin.kevcloche.domain.text.Explain
import dev.kevin.kevcloche.domain.text.Line
import dev.kevin.kevcloche.domain.usecase.ObserveProgressUseCase
import dev.kevin.kevcloche.domain.usecase.RecordDailyWinUseCase
import dev.kevin.kevcloche.domain.usecase.RecordSeenUseCase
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
private class RecordingFeedback : HuntFeedback {
    val log = ArrayList<String>()

    override fun appear() = log.add("appear").let { }

    override fun found() = log.add("found").let { }

    override fun bell() = log.add("bell").let { }

    override fun miss() = log.add("miss").let { }

    override fun known() = log.add("known").let { }

    override fun retry() = log.add("retry").let { }

    override fun hint() = log.add("hint").let { }

    override fun win() = log.add("win").let { }

    override fun lose() = log.add("lose").let { }
}

@OptIn(ExperimentalCoroutinesApi::class)
class GameControllerTest {
    private val feedback = RecordingFeedback()
    private val three = Campaign.level(3)
    private val odd = three.anomalies
    private val normal = three.props.indices.filter { !three.props[it].odd }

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
                RecordSeenUseCase(repo),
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
    fun `la premiere scene montre l'anomalie et se gagne en un geste`() =
        runTest {
            val repo = FakeProgressRepository()
            val c = controller(GameMode.Route(1), repo)
            val key = c.village.anomalies.single()
            assertEquals(Lesson.TAP, c.state.value.lesson)
            assertEquals(key, c.state.value.pointAt)
            assertEquals(Feature.PESANTEUR, c.state.value.upcoming)
            send(c, GameEvent.PropTapped(key))
            val won = assertIs<Overlay.Won>(c.state.value.overlay)
            assertEquals(3, won.stars)
            assertEquals(9, won.toChest)
            assertEquals(-1, won.chest)
            assertEquals(-1L, won.seed)
            assertEquals(Line.Verdict(total = 1, misses = 0, hints = 0), won.verdict)
            assertEquals(
                Tone.GOOD,
                c.state.value.note
                    ?.tone,
            )
            assertNull(c.state.value.pointAt)
            assertEquals(2, repo.progress.value.level)
            assertNull(repo.progress.value.run)
            assertEquals(setOf(c.village.props[key].oddity), repo.progress.value.seen)
            assertEquals(listOf("appear", "found", "bell", "win"), feedback.log)
        }

    @Test
    fun `une fausse alerte s'explique - un element deja vu ne compte pas`() =
        runTest {
            val repo = FakeProgressRepository(Progress(level = 3, stars = listOf(3, 3)))
            val c = controller(GameMode.Route(3), repo)
            send(c, GameEvent.PropTapped(normal[0]))
            assertEquals(
                Tone.WARN,
                c.state.value.note
                    ?.tone,
            )
            assertEquals(
                2,
                assertIs<Line.Missed>(
                    c.state.value.note
                        ?.line,
                ).left,
            )
            assertEquals(1, c.state.value.game.alarms)
            assertEquals(3, c.state.value.stars)
            assertTrue(c.state.value.canRestart)
            send(c, GameEvent.PropTapped(normal[0]))
            assertEquals(
                Tone.INFO,
                c.state.value.note
                    ?.tone,
            )
            assertEquals(1, c.state.value.game.alarms)
            send(c, GameEvent.PropTapped(odd[0]))
            assertEquals(
                Explain.found(three, odd[0]),
                c.state.value.note
                    ?.line,
            )
            assertEquals(
                listOf(normal[0], odd[0]),
                repo.progress.value.run
                    ?.moves,
            )
            send(c, GameEvent.PropTapped(odd[1]), GameEvent.PropTapped(odd[2]))
            assertEquals(3, assertIs<Overlay.Won>(c.state.value.overlay).stars)
            assertEquals(listOf(3, 3, 3), repo.progress.value.stars)
            assertEquals(listOf("appear", "miss", "known", "found", "bell", "found", "bell", "found", "bell", "win"), feedback.log)
        }

    @Test
    fun `trop de fausses alertes arretent la partie - qui se reprend en un toucher`() =
        runTest {
            val repo = FakeProgressRepository(Progress(level = 3))
            val c = controller(GameMode.Route(3), repo)
            send(c, GameEvent.PropTapped(odd[0]))
            normal.take(3).forEach { send(c, GameEvent.PropTapped(it)) }
            val lost = assertIs<Overlay.Lost>(c.state.value.overlay)
            assertEquals(Explain.lost(three), lost.reason)
            assertEquals(Status.LOST, c.state.value.game.status)
            assertTrue(feedback.log.containsAll(listOf("miss", "lose")))
            // Une partie arrêtée reprend sur son échec à la réouverture.
            assertIs<Overlay.Lost>(controller(GameMode.Route(3), repo).state.value.overlay)
            send(c, GameEvent.PropTapped(odd[1]))
            assertEquals(listOf(odd[0]), c.state.value.game.found)
            send(c, GameEvent.RetryClicked)
            assertEquals(Overlay.None, c.state.value.overlay)
            assertEquals(listOf(odd[0]), c.state.value.game.found)
            assertEquals(
                1,
                repo.progress.value.run
                    ?.retries,
            )
            send(c, GameEvent.RetryClicked, GameEvent.PropTapped(odd[1]), GameEvent.PropTapped(odd[2]))
            assertEquals(1, assertIs<Overlay.Won>(c.state.value.overlay).stars)
        }

    @Test
    fun `la loupe se pose puis se resserre - recommencer efface tout`() =
        runTest {
            val repo = FakeProgressRepository(Progress(level = 3))
            val c = controller(GameMode.Route(3), repo)
            send(c, GameEvent.HintClicked)
            val wide = checkNotNull(c.state.value.hint)
            assertEquals(HintStep.WIDE, wide.step)
            assertEquals(2, c.state.value.stars)
            send(c, GameEvent.HintClicked)
            assertEquals(
                HintStep.TIGHT,
                c.state.value.hint
                    ?.step,
            )
            assertEquals(1, c.state.value.stars)
            send(c, GameEvent.PropTapped(normal[0]))
            assertEquals(
                wide.target,
                c.state.value.hint
                    ?.target,
            )
            send(c, GameEvent.PropTapped(wide.target))
            assertNull(c.state.value.hint)
            send(c, GameEvent.HintClicked, GameEvent.HintDismissed)
            assertNull(c.state.value.hint)
            assertEquals(
                3,
                repo.progress.value.run
                    ?.hints,
            )
            send(c, GameEvent.RestartClicked)
            assertEquals(emptyList(), c.state.value.game.found)
            assertFalse(c.state.value.canRestart)
            assertNull(repo.progress.value.run)
            odd.forEach { send(c, GameEvent.PropTapped(it)) }
            assertEquals(3, assertIs<Overlay.Won>(c.state.value.overlay).stars)
        }

    @Test
    fun `la pause bloque les gestes`() =
        runTest {
            val c = controller(GameMode.Route(3), FakeProgressRepository(Progress(level = 3)))
            send(c, GameEvent.PauseClicked, GameEvent.PropTapped(odd[0]), GameEvent.HintClicked)
            assertEquals(Overlay.Pause, c.state.value.overlay)
            assertEquals(emptyList(), c.state.value.game.found)
            send(c, GameEvent.ResumeClicked, GameEvent.ResumeClicked, GameEvent.NextClicked, GameEvent.HomeClicked, GameEvent.RetryClicked)
            assertEquals(Overlay.None, c.state.value.overlay)
            send(c, GameEvent.PropTapped(99))
            assertNull(c.state.value.note)
        }

    @Test
    fun `l'issue attend la fin des animations`() =
        runTest {
            val timing = Timing()
            val c = controller(GameMode.Route(1), FakeProgressRepository(), timing)
            c.onEvent(GameEvent.PropTapped(c.village.anomalies.single()))
            runCurrent()
            assertEquals(Overlay.None, c.state.value.overlay)
            assertTrue(c.scene.animating(currentTime))
            advanceTimeBy(timing.ringMs + timing.flyMs + timing.swingMs + 1)
            runCurrent()
            // Animations finies : la grille résolue reste seule à l'écran un moment.
            assertEquals(Overlay.None, c.state.value.overlay)
            advanceTimeBy(timing.solvedHoldMs)
            runCurrent()
            assertIs<Overlay.Won>(c.state.value.overlay)
        }

    @Test
    fun `le coffre s'ouvre a la dixieme scene - la nouveaute s'annonce`() =
        runTest {
            val repo = FakeProgressRepository(Progress(level = 10, stars = List(9) { 3 }))
            val c = controller(GameMode.Route(10), repo)
            c.village.anomalies.forEach { send(c, GameEvent.PropTapped(it)) }
            val won = assertIs<Overlay.Won>(c.state.value.overlay)
            assertEquals(0, won.chest)
            assertEquals(0, won.toChest)
            assertEquals(Feature.PESANTEUR, won.unlocks)
            assertEquals(Rules.initial(c.village).total, won.verdict.total)
        }

    @Test
    fun `la scene du jour se sauvegarde a part - fait la serie et montre sa graine`() =
        runTest {
            val day = 20_500L
            val repo = FakeProgressRepository(Progress(daily = DailyProgress(lastWin = day - 1, streak = 4)))
            val c = controller(GameMode.Daily(day), repo)
            assertNull(c.state.value.lesson)
            assertNull(c.state.value.upcoming)
            val odd = Daily.level(day).anomalies
            send(c, GameEvent.PropTapped(odd[0]))
            assertEquals(day, repo.progress.value.daily.runDay)
            assertEquals(
                listOf(odd[0]),
                repo.progress.value.daily.run
                    ?.moves,
            )
            assertEquals(
                listOf(odd[0]),
                controller(GameMode.Daily(day), repo)
                    .state.value.game.found,
            )
            odd.drop(1).forEach { send(c, GameEvent.PropTapped(it)) }
            val won = assertIs<Overlay.Won>(c.state.value.overlay)
            assertEquals(5, won.streak)
            assertEquals(-1, won.chest)
            assertEquals(Daily.seed(day), won.seed)
        }
}

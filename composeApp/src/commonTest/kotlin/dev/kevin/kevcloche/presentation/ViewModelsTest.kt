package dev.kevin.kevcloche.presentation

import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.domain.model.DailyProgress
import dev.kevin.kevcloche.domain.model.Family
import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.Progress
import dev.kevin.kevcloche.domain.repository.Calendar
import dev.kevin.kevcloche.domain.session.SavedRun
import dev.kevin.kevcloche.domain.usecase.ObserveProgressUseCase
import dev.kevin.kevcloche.domain.usecase.RecordDailyWinUseCase
import dev.kevin.kevcloche.domain.usecase.RecordSeenUseCase
import dev.kevin.kevcloche.domain.usecase.RecordWinUseCase
import dev.kevin.kevcloche.domain.usecase.ResetProgressUseCase
import dev.kevin.kevcloche.domain.usecase.SaveDailyRunUseCase
import dev.kevin.kevcloche.domain.usecase.SaveRunUseCase
import dev.kevin.kevcloche.domain.usecase.TodayUseCase
import dev.kevin.kevcloche.domain.usecase.UpdateSettingsUseCase
import dev.kevin.kevcloche.game.GameDeps
import dev.kevin.kevcloche.game.GameEvent
import dev.kevin.kevcloche.game.GameMode
import dev.kevin.kevcloche.game.Overlay
import dev.kevin.kevcloche.presentation.album.AlbumViewModel
import dev.kevin.kevcloche.presentation.feedback.Sounds
import dev.kevin.kevcloche.presentation.game.GameViewModel
import dev.kevin.kevcloche.presentation.home.HomeEvent
import dev.kevin.kevcloche.presentation.home.HomeViewModel
import dev.kevin.kevcloche.presentation.navigation.AppNavigator
import dev.kevin.kevcloche.presentation.navigation.Route
import dev.kevin.kevcloche.presentation.settings.SettingsEvent
import dev.kevin.kevcloche.presentation.settings.SettingsViewModel
import dev.kevin.kevcloche.scene.Timing
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ViewModelsTest {
    private val day = 20_000L
    private val calendar = Calendar { day }
    private val navigator = AppNavigator()
    private val config = AppConfig(fast = true, version = "1.2.3")

    /** L'unique anomalie de la première scène : un seul geste la gagne. */
    private val firstKey = Campaign.level(1).anomalies.single()

    private fun home(repo: FakeProgressRepository) = HomeViewModel(ObserveProgressUseCase(repo), TodayUseCase(calendar), navigator, config)

    private fun game(
        repo: FakeProgressRepository,
        mode: GameMode,
        sounds: RecordingSounds = RecordingSounds(),
    ): GameViewModel {
        val feedback = feedbackFor(repo, sounds)
        val clock = GameClock()
        val deps =
            GameDeps(
                observeProgress = ObserveProgressUseCase(repo),
                saveRun = SaveRunUseCase(repo),
                saveDailyRun = SaveDailyRunUseCase(repo),
                recordWin = RecordWinUseCase(repo),
                recordDailyWin = RecordDailyWinUseCase(repo),
                recordSeen = RecordSeenUseCase(repo),
                feedback = feedback,
                timing = Timing.INSTANT,
                clock = clock::now,
            )
        return GameViewModel(mode, deps, navigator, feedback, clock)
    }

    @Test
    fun `l'accueil d'un nouveau joueur propose le niveau 1 et ferme la scene du jour`() =
        withMain {
            val vm = home(FakeProgressRepository())
            val s = vm.state.value
            assertEquals(1, s.level)
            assertEquals(0, s.stage)
            assertFalse(s.inProgress)
            assertFalse(s.dailyOpen)
            assertEquals(Campaign.STAGE, s.toChest)
            assertEquals("1.2.3", s.version)
            vm.onEvent(HomeEvent.DailyClicked)
            assertEquals(Route.Home, navigator.current)
            vm.onEvent(HomeEvent.PlayClicked)
            assertEquals(Route.Game(GameMode.Route(1)), navigator.current)
        }

    @Test
    fun `l'accueil suit la progression - partie en cours et etoiles et coffre et serie`() =
        withMain {
            val repo =
                FakeProgressRepository(
                    Progress(
                        level = 14,
                        stars = List(13) { 2 },
                        run = SavedRun(listOf(1)),
                        daily = DailyProgress(lastWin = day - 1, streak = 4, bestStreak = 6),
                    ),
                )
            val vm = home(repo)
            val s = vm.state.value
            assertEquals(14, s.level)
            assertEquals(1, s.stage)
            assertTrue(s.inProgress)
            assertEquals(26, s.stars)
            assertEquals(7, s.toChest)
            assertTrue(s.dailyOpen)
            assertFalse(s.dailyDone)
            assertEquals(4, s.streak)
            vm.onEvent(HomeEvent.DailyClicked)
            assertEquals(Route.Game(GameMode.Daily(day)), navigator.current)
            navigator.home()
            vm.onEvent(HomeEvent.AlbumClicked)
            assertEquals(Route.Album, navigator.current)
            navigator.home()
            vm.onEvent(HomeEvent.SettingsClicked)
            assertEquals(Route.Settings, navigator.current)
        }

    @Test
    fun `une serie interrompue retombe a zero et la scene du jour gagne se ferme`() =
        withMain {
            val broken = home(FakeProgressRepository(Progress(level = 9, daily = DailyProgress(lastWin = day - 3, streak = 5))))
            assertEquals(0, broken.state.value.streak)
            val done = home(FakeProgressRepository(Progress(level = 9, daily = DailyProgress(lastWin = day, streak = 5))))
            assertTrue(done.state.value.dailyDone)
            assertEquals(5, done.state.value.streak)
        }

    @Test
    fun `les reglages s'ecrivent tout de suite et l'effacement demande deux touchers`() =
        withMain {
            val repo = FakeProgressRepository(Progress(level = 8, stars = List(7) { 3 }))
            navigator.open(Route.Settings)
            val vm =
                SettingsViewModel(ObserveProgressUseCase(repo), UpdateSettingsUseCase(repo), ResetProgressUseCase(repo), navigator, config)
            vm.onEvent(SettingsEvent.MusicChanged(0.2f))
            vm.onEvent(SettingsEvent.SfxChanged(7f))
            vm.onEvent(SettingsEvent.HapticsToggled)
            assertEquals(0.2f, vm.state.value.music)
            assertEquals(1f, vm.state.value.sfx)
            assertFalse(vm.state.value.haptics)
            vm.onEvent(SettingsEvent.ResetClicked)
            assertTrue(vm.state.value.isResetArmed)
            assertEquals(8, repo.progress.value.level)
            vm.onEvent(SettingsEvent.ResetClicked)
            assertFalse(vm.state.value.isResetArmed)
            assertEquals(1, repo.progress.value.level)
            assertFalse(repo.progress.value.settings.haptics)
            vm.onEvent(SettingsEvent.BackClicked)
            assertEquals(Route.Home, navigator.current)
        }

    @Test
    fun `le carnet tamponne les coins finis - montre le coin en cours et le cabinet`() =
        withMain {
            val repo =
                FakeProgressRepository(
                    Progress(level = 14, stars = List(13) { 3 }, daily = DailyProgress(bestStreak = 6), seen = setOf(Oddity.BALLON_CARRE)),
                )
            navigator.open(Route.Album)
            val vm = AlbumViewModel(ObserveProgressUseCase(repo), navigator)
            val s = vm.state.value
            assertEquals(Campaign.STAGES, s.stages.size)
            assertTrue(s.stages[0].stamped)
            assertEquals(30, s.stages[0].stars)
            assertEquals(3, s.stages[1].won)
            assertTrue(s.stages[1].current)
            assertFalse(s.stages[1].stamped)
            assertEquals(0, s.stages[2].won)
            assertEquals(39, s.stars)
            assertEquals(6, s.bestStreak)
            assertEquals(0, s.beyond)
            assertEquals(listOf(Oddity.BALLON_CARRE), s.cabinet.single { it.family == Family.FORME }.seen)
            assertEquals(1, s.cabinet.sumOf { it.seen.size })
            vm.onBack()
            assertEquals(Route.Home, navigator.current)
        }

    @Test
    fun `apres la route le carnet compte les niveaux en plus`() =
        withMain {
            val repo = FakeProgressRepository(Progress(level = 64, stars = List(63) { 1 }))
            val s = AlbumViewModel(ObserveProgressUseCase(repo), navigator).state.value
            assertTrue(s.stages.all { it.stamped && !it.current })
            assertEquals(3, s.beyond)
        }

    @Test
    fun `gagner le niveau 1 puis suivant ouvre le niveau 2 a la place`() =
        withMain {
            val repo = FakeProgressRepository()
            val sounds = RecordingSounds()
            navigator.open(Route.Game(GameMode.Route(1)))
            val vm = game(repo, GameMode.Route(1), sounds)
            assertTrue(vm.now() >= 0)
            vm.onEvent(GameEvent.PropTapped(firstKey))
            val won = assertIs<Overlay.Won>(vm.state.value.overlay)
            assertEquals(3, won.stars)
            assertEquals(2, repo.progress.value.level)
            assertTrue(Campaign.level(1).props[firstKey].oddity in repo.progress.value.seen)
            vm.starShown(0)
            vm.chestShown()
            assertEquals(listOf(Sounds.star(0), Sounds.CHEST), sounds.played.takeLast(2))
            vm.onEvent(GameEvent.NextClicked)
            assertEquals(listOf(Route.Home, Route.Game(GameMode.Route(2))), navigator.entries.value.map { it.route })
        }

    @Test
    fun `le retour systeme ouvre la pause puis la referme et quitte une partie finie`() =
        withMain {
            val repo = FakeProgressRepository()
            navigator.open(Route.Game(GameMode.Route(1)))
            val vm = game(repo, GameMode.Route(1))
            vm.onBack()
            assertEquals(Overlay.Pause, vm.state.value.overlay)
            vm.onBack()
            assertEquals(Overlay.None, vm.state.value.overlay)
            vm.onEvent(GameEvent.PropTapped(firstKey))
            vm.onBack()
            assertEquals(Route.Home, navigator.current)
        }

    @Test
    fun `accueil depuis la pause et suite de la scene du jour ramenent a l'accueil`() =
        withMain {
            val repo = FakeProgressRepository(Progress(level = 9))
            navigator.open(Route.Game(GameMode.Daily(day)))
            val vm = game(repo, GameMode.Daily(day))
            vm.onEvent(GameEvent.PauseClicked)
            vm.onEvent(GameEvent.HomeClicked)
            assertEquals(Route.Home, navigator.current)
            navigator.open(Route.Game(GameMode.Daily(day)))
            vm.onEvent(GameEvent.NextClicked)
            assertEquals(Route.Home, navigator.current)
        }
}

package dev.kevin.kevcloche.game

import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.domain.campaign.Daily
import dev.kevin.kevcloche.domain.campaign.Feature
import dev.kevin.kevcloche.domain.campaign.Lesson
import dev.kevin.kevcloche.domain.model.MoveResult
import dev.kevin.kevcloche.domain.model.Status
import dev.kevin.kevcloche.domain.model.Village
import dev.kevin.kevcloche.domain.session.GameSession
import dev.kevin.kevcloche.domain.session.SavedRun
import dev.kevin.kevcloche.domain.text.Explain
import dev.kevin.kevcloche.domain.usecase.ObserveProgressUseCase
import dev.kevin.kevcloche.domain.usecase.RecordDailyWinUseCase
import dev.kevin.kevcloche.domain.usecase.RecordSeenUseCase
import dev.kevin.kevcloche.domain.usecase.RecordWinUseCase
import dev.kevin.kevcloche.domain.usecase.SaveDailyRunUseCase
import dev.kevin.kevcloche.domain.usecase.SaveRunUseCase
import dev.kevin.kevcloche.scene.Cue
import dev.kevin.kevcloche.scene.CueKind
import dev.kevin.kevcloche.scene.Timing
import dev.kevin.kevcloche.scene.VillageScene
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Ce dont une partie a besoin, fourni par l'appli. */
class GameDeps(
    val observeProgress: ObserveProgressUseCase,
    val saveRun: SaveRunUseCase,
    val saveDailyRun: SaveDailyRunUseCase,
    val recordWin: RecordWinUseCase,
    val recordDailyWin: RecordDailyWinUseCase,
    val recordSeen: RecordSeenUseCase,
    val feedback: HuntFeedback,
    val timing: Timing,
    /** Horloge monotone en millisecondes, partagée avec l'écran qui dessine la scène. */
    val clock: () -> Long,
)

/**
 * Le déroulé d'une partie, en Kotlin pur : il applique les touchers aux règles, programme la scène
 * animée et les sons, fait parler Jaco, sauvegarde à chaque geste et présente victoire ou échec une
 * fois les animations finies (la célébration ne bloque jamais la main).
 */
class GameController(
    val mode: GameMode,
    private val deps: GameDeps,
    private val scope: CoroutineScope,
) {
    val village: Village
    private val session: GameSession
    val scene: VillageScene
    private val mutable: MutableStateFlow<GameUiState>
    private var noteStamp = 0
    private var outcome: Job? = null

    val state: StateFlow<GameUiState>

    init {
        val progress = deps.observeProgress().value
        val saved: SavedRun?
        when (mode) {
            is GameMode.Route -> {
                village = Campaign.level(mode.number)
                saved = progress.run.takeIf { mode.number == progress.level }
            }
            is GameMode.Daily -> {
                village = Daily.level(mode.day)
                saved = progress.daily.run.takeIf { progress.daily.runDay == mode.day }
            }
        }
        session = GameSession(village, saved ?: SavedRun())
        scene = VillageScene(village, deps.timing).also { it.reset(session.state, appearFrom = deps.clock()) }
        mutable = MutableStateFlow(snapshot(GameUiState(mode, session.state)))
        state = mutable.asStateFlow()
        deps.feedback.appear()
        if (session.state.status == Status.LOST) mutable.update { it.copy(overlay = Overlay.Lost(Explain.lost(village))) }
    }

    fun onEvent(event: GameEvent) {
        when (event) {
            is GameEvent.PropTapped -> inspect(event.prop)
            GameEvent.HintClicked -> hint()
            GameEvent.RetryClicked -> retry()
            GameEvent.RestartClicked -> restart()
            GameEvent.PauseClicked -> if (state.value.overlay == Overlay.None) mutable.update { it.copy(overlay = Overlay.Pause) }
            GameEvent.ResumeClicked -> if (state.value.overlay == Overlay.Pause) mutable.update { it.copy(overlay = Overlay.None) }
            GameEvent.HintDismissed -> mutable.update { it.copy(hint = null) }
            GameEvent.NextClicked, GameEvent.HomeClicked -> Unit
        }
    }

    private fun inspect(prop: Int) {
        if (state.value.overlay != Overlay.None) return
        val result = session.inspect(prop)
        when (result) {
            is MoveResult.Found -> {
                seen(prop)
                moved(result, Note(Explain.found(village, prop), Tone.GOOD, ++noteStamp))
            }
            is MoveResult.Won -> {
                seen(prop)
                moved(result, Note(Explain.found(village, prop), Tone.GOOD, ++noteStamp))
                won()
            }
            is MoveResult.Missed -> moved(result, Note(Explain.missed(village, prop, result.state), Tone.WARN, ++noteStamp))
            is MoveResult.Lost -> {
                moved(result, Note(Explain.cleared(village, prop), Tone.WARN, ++noteStamp))
                conclude(Overlay.Lost(Explain.lost(village))) { deps.feedback.lose() }
            }
            is MoveResult.Known -> {
                deps.feedback.known()
                mutable.update { it.copy(note = Note(Explain.known(village, prop), Tone.INFO, ++noteStamp)) }
            }
            MoveResult.Ignored -> Unit
        }
    }

    private fun seen(prop: Int) {
        village.props[prop].oddity?.let { deps.recordSeen(it) }
    }

    private fun moved(
        result: MoveResult,
        note: Note?,
    ) {
        play(scene.apply(result, deps.clock()))
        save()
        val keepHint = state.value.hint?.takeIf { h -> h.target !in session.state.found }
        mutable.update { snapshot(it).copy(note = note, hint = keepHint) }
    }

    private fun retry() {
        if (!session.retry()) return
        outcome?.cancel()
        deps.feedback.retry()
        save()
        mutable.update { snapshot(it).copy(overlay = Overlay.None, note = null, hint = null) }
    }

    private fun restart() {
        outcome?.cancel()
        session.restart()
        scene.reset(session.state, appearFrom = deps.clock())
        deps.feedback.appear()
        save()
        mutable.update { snapshot(it).copy(overlay = Overlay.None, note = null, hint = null) }
    }

    private fun hint() {
        if (state.value.overlay != Overlay.None) return
        val hint = session.hint() ?: return
        deps.feedback.hint()
        save()
        mutable.update { snapshot(it).copy(hint = hint, note = null) }
    }

    private fun won() {
        val stars = session.stars()
        val verdict = Explain.verdict(session.state, session.hints)
        val overlay =
            when (mode) {
                is GameMode.Route -> {
                    deps.recordWin(mode.number, stars)
                    val inCampaign = mode.number <= Campaign.LEVELS
                    Overlay.Won(
                        stars = stars,
                        title = (mode.number * TITLE_STEP + stars) % VICTORY_TITLES,
                        verdict = verdict,
                        toChest = if (inCampaign) Campaign.toNextChest(mode.number) % Campaign.STAGE else 0,
                        chest = if (inCampaign && mode.number % Campaign.STAGE == 0) mode.number / Campaign.STAGE - 1 else -1,
                        unlocks = Campaign.unlockedAt(mode.number + 1),
                        streak = 0,
                    )
                }
                is GameMode.Daily -> {
                    deps.recordDailyWin(mode.day)
                    val streak =
                        deps
                            .observeProgress()
                            .value.daily.streak
                    val title = ((mode.day % VICTORY_TITLES).toInt() + stars) % VICTORY_TITLES
                    Overlay.Won(stars, title, verdict, 0, -1, null, streak, Daily.seed(mode.day))
                }
            }
        conclude(overlay) { deps.feedback.win() }
    }

    /** Présente l'issue une fois les animations du dernier geste terminées. */
    private fun conclude(
        overlay: Overlay,
        cue: () -> Unit,
    ) {
        outcome?.cancel()
        outcome =
            scope.launch {
                // Victoire : on savoure la grille résolue un instant avant que la fenêtre ne la recouvre.
                val hold = if (overlay is Overlay.Won) deps.timing.solvedHoldMs else 0L
                delay((scene.settleAt - deps.clock()).coerceIn(0, MAX_CUE_DELAY) + hold)
                cue()
                mutable.update { it.copy(overlay = overlay) }
            }
    }

    private fun play(cues: List<Cue>) {
        if (cues.isEmpty()) return
        scope.launch {
            for (cue in cues) {
                delay((cue.at - deps.clock()).coerceIn(0, MAX_CUE_DELAY))
                when (cue.kind) {
                    CueKind.APPEAR -> deps.feedback.appear()
                    CueKind.FOUND -> deps.feedback.found()
                    CueKind.BELL -> deps.feedback.bell()
                    CueKind.MISS, CueKind.LOST -> deps.feedback.miss()
                }
            }
        }
    }

    private fun save() {
        val run = session.snapshot().takeIf { session.state.status != Status.WON }
        when (mode) {
            is GameMode.Route -> deps.saveRun(run)
            is GameMode.Daily -> deps.saveDailyRun(mode.day, run)
        }
    }

    private fun lesson(): Lesson? = (mode as? GameMode.Route)?.let { Campaign.lesson(it.number) }

    private fun upcoming(): Feature? {
        val number = (mode as? GameMode.Route)?.number ?: return null
        return Feature.entries.firstOrNull { it.level > number }
    }

    private fun snapshot(previous: GameUiState): GameUiState {
        val s = session.state
        val teaching = lesson() == Lesson.TAP && s.found.isEmpty() && s.status == Status.PLAYING
        return previous.copy(
            game = s,
            lesson = lesson(),
            upcoming = upcoming(),
            pointAt = if (teaching) village.anomalies.firstOrNull() else null,
            canRestart = session.moves.isNotEmpty() || session.hints > 0,
            stars = session.stars(),
        )
    }

    companion object {
        /** Nombre de titres de victoire différents. */
        const val VICTORY_TITLES = 8
        private const val TITLE_STEP = 3
        private const val MAX_CUE_DELAY = 5_000L
    }
}

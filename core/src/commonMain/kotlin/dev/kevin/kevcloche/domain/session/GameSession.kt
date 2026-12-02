package dev.kevin.kevcloche.domain.session

import dev.kevin.kevcloche.domain.model.Circle
import dev.kevin.kevcloche.domain.model.HuntState
import dev.kevin.kevcloche.domain.model.MoveResult
import dev.kevin.kevcloche.domain.model.Status
import dev.kevin.kevcloche.domain.model.Village
import dev.kevin.kevcloche.domain.rules.Rules
import dev.kevin.kevcloche.domain.text.Explain
import dev.kevin.kevcloche.domain.text.Line

/** Les marches de l'indice : la grande loupe et la famille de règle, puis la loupe resserrée et quoi regarder. */
enum class HintStep { WIDE, TIGHT }

/** Un indice qui explique le raisonnement ; [loupe] entoure la zone où chercher l'élément [target]. */
data class Hint(
    val step: HintStep,
    val line: Line,
    val target: Int,
    val loupe: Circle,
)

/** Partie en cours, telle qu'on la sauvegarde : les gestes joués et l'aide utilisée. */
data class SavedRun(
    val moves: List<Int> = emptyList(),
    val retries: Int = 0,
    val hints: Int = 0,
)

/** Une partie : état courant, gestes joués, reprises, indices et décompte des étoiles. */
class GameSession(
    val village: Village,
    saved: SavedRun = SavedRun(),
) {
    private val played = ArrayList<Int>()
    private var hintTarget: Int? = null

    var state: HuntState = Rules.initial(village)
        private set

    var retries: Int = saved.retries
        private set

    var hints: Int = saved.hints
        private set

    val moves: List<Int> get() = played.toList()

    val canRetry: Boolean get() = state.status == Status.LOST

    init {
        // Une sauvegarde abîmée s'arrête au premier geste sans effet : la partie reste jouable.
        for (move in saved.moves) {
            state = Rules.replay(state, move) ?: break
            played += move
        }
    }

    /** Le joueur touche l'élément [prop]. */
    fun inspect(prop: Int): MoveResult {
        val result = Rules.inspect(state, prop)
        Rules.stateOf(result)?.let {
            state = it
            played += prop
            if (prop == hintTarget) hintTarget = null
        }
        return result
    }

    /** Reprend après la fausse alerte de trop : les trouvailles restent. */
    fun retry(): Boolean {
        val next = Rules.retry(state) ?: return false
        state = next
        played += Rules.RETRY
        retries++
        return true
    }

    fun restart() {
        played.clear()
        hintTarget = null
        state = Rules.initial(village)
        retries = 0
        hints = 0
    }

    fun snapshot(): SavedRun = SavedRun(moves, retries, hints)

    /**
     * Demande un indice : il coûte une étoile. Le premier pose une grande loupe sur la zone d'une
     * anomalie (la plus voyante qui reste) et dit quelle règle y est enfreinte ; le suivant resserre
     * la loupe et dit quoi regarder.
     */
    fun hint(): Hint? {
        if (state.status != Status.PLAYING) return null
        val current = hintTarget
        val target = current ?: nextTarget() ?: return null
        val step = if (current == null) HintStep.WIDE else HintStep.TIGHT
        hintTarget = target
        hints++
        val prop = village.props[target]
        val oddity = checkNotNull(prop.oddity)
        return when (step) {
            HintStep.WIDE -> Hint(step, Explain.zone(oddity), target, Loupe.wide(prop.box))
            HintStep.TIGHT -> Hint(step, Explain.clue(oddity), target, Loupe.tight(prop.box))
        }
    }

    private fun nextTarget(): Int? =
        village.anomalies
            .filter { it !in state.found }
            .minWithOrNull(compareBy({ village.props[it].oddity?.subtle }, { it }))

    /** Étoiles d'une victoire : 3 sans aide et au plus une fausse alerte, 2 avec un seul indice, 1 sinon. */
    fun stars(): Int =
        when {
            hints == 0 && retries == 0 && state.cleared.size <= 1 -> 3
            hints <= 1 && retries == 0 -> 2
            else -> 1
        }
}

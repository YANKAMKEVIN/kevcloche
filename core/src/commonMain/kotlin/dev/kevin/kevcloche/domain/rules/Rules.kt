package dev.kevin.kevcloche.domain.rules

import dev.kevin.kevcloche.domain.model.HuntState
import dev.kevin.kevcloche.domain.model.MoveResult
import dev.kevin.kevcloche.domain.model.Status
import dev.kevin.kevcloche.domain.model.Village

/**
 * Règles de la chasse aux anomalies.
 *  - Toucher un élément qui porte une anomalie la trouve ; toutes trouvées, la scène est gagnée.
 *  - Toucher un élément normal, ou seulement curieux, est une fausse alerte, expliquée.
 *  - Toucher de nouveau un élément déjà examiné ne compte pas.
 *  - Au bout de [Village.alerts] fausses alertes (si la scène en fixe), la partie s'arrête ; une
 *    reprise remet les alertes à zéro et garde les trouvailles.
 */
object Rules {
    /** Codage des gestes sauvegardés : un élément touché vaut son numéro, une reprise vaut [RETRY]. */
    const val RETRY = 100

    fun initial(village: Village): HuntState = HuntState(village)

    /** Le joueur touche l'élément [prop]. */
    fun inspect(
        state: HuntState,
        prop: Int,
    ): MoveResult {
        val village = state.village
        if (state.status != Status.PLAYING || prop !in village.props.indices) return MoveResult.Ignored
        if (prop in state.found || prop in state.cleared) return MoveResult.Known(prop)
        if (village.props[prop].odd) {
            val next = state.copy(found = state.found + prop)
            return if (next.left == 0) MoveResult.Won(prop, next.copy(status = Status.WON)) else MoveResult.Found(prop, next)
        }
        val next = state.copy(cleared = state.cleared + prop, alarms = state.alarms + 1)
        val over = village.alerts > 0 && next.alarms >= village.alerts
        return if (over) MoveResult.Lost(prop, next.copy(status = Status.LOST)) else MoveResult.Missed(prop, next)
    }

    /** Reprend une partie arrêtée : les alertes repartent de zéro, les trouvailles restent. */
    fun retry(state: HuntState): HuntState? = if (state.status == Status.LOST) state.copy(status = Status.PLAYING, alarms = 0) else null

    /** Rejoue un geste codé (voir [RETRY]) ; renvoie le nouvel état, ou `null` s'il ne change rien. */
    fun replay(
        state: HuntState,
        move: Int,
    ): HuntState? = if (move == RETRY) retry(state) else stateOf(inspect(state, move))

    /** Nouvel état après un geste, s'il en produit un. */
    fun stateOf(result: MoveResult): HuntState? =
        when (result) {
            is MoveResult.Found -> result.state
            is MoveResult.Won -> result.state
            is MoveResult.Missed -> result.state
            is MoveResult.Lost -> result.state
            is MoveResult.Known, MoveResult.Ignored -> null
        }
}

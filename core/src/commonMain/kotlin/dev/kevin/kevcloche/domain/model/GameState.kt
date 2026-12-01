package dev.kevin.kevcloche.domain.model

enum class Status { PLAYING, WON, LOST }

/**
 * État d'une partie : les anomalies trouvées ([found], dans l'ordre), les éléments normaux touchés
 * ([cleared]), les fausses alertes depuis la dernière reprise ([alarms]).
 */
data class HuntState(
    val village: Village,
    val found: List<Int> = emptyList(),
    val cleared: List<Int> = emptyList(),
    val alarms: Int = 0,
    val status: Status = Status.PLAYING,
) {
    val total: Int get() = village.anomalies.size

    val left: Int get() = total - found.size
}

/** Résultat d'un toucher. L'écran l'explique et l'anime tel quel. */
sealed interface MoveResult {
    /** Une anomalie de plus : elle s'entoure d'or et sa cloche sonne. */
    data class Found(
        val prop: Int,
        val state: HuntState,
    ) : MoveResult

    /** La dernière anomalie : la scène est gagnée. */
    data class Won(
        val prop: Int,
        val state: HuntState,
    ) : MoveResult

    /** Un élément normal (ou seulement curieux) : fausse alerte, expliquée. */
    data class Missed(
        val prop: Int,
        val state: HuntState,
    ) : MoveResult

    /** La fausse alerte de trop : la partie s'arrête (un toucher la reprend). */
    data class Lost(
        val prop: Int,
        val state: HuntState,
    ) : MoveResult

    /** Un élément déjà examiné : on rappelle ce qu'il est, sans rien compter. */
    data class Known(
        val prop: Int,
    ) : MoveResult

    /** Geste sans objet (partie finie, numéro inconnu). */
    data object Ignored : MoveResult
}

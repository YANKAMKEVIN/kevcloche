package dev.kevin.kevcloche.domain.text

import dev.kevin.kevcloche.domain.model.HuntState
import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.Village

/**
 * Tout ce que dit Jaco : la blague d'une anomalie trouvée, pourquoi un élément ne cloche pas,
 * pourquoi la partie s'arrête, et les indices qui apprennent à chercher sans jouer à ta place.
 * Les tournures sont tirées au sort par l'élément lui-même (son apparence), donc reproductibles.
 */
object Explain {
    /** Nombre de tournures de chaque blague (anomalie trouvée, élément normal). */
    const val VARIANTS = 2

    /** La blague de l'anomalie de l'élément [prop]. */
    fun found(
        village: Village,
        prop: Int,
    ): Line.Found {
        val p = village.props[prop]
        val oddity = checkNotNull(p.oddity) { "L'élément $prop est normal" }
        return Line.Found(oddity, p.look.mod(VARIANTS))
    }

    /** Pourquoi l'élément [prop] ne cloche pas (ou n'est que curieux). */
    fun cleared(
        village: Village,
        prop: Int,
    ): Line {
        val p = village.props[prop]
        return p.quirk?.let { Line.Curious(it) } ?: Line.Normal(p.kind, p.look.mod(VARIANTS))
    }

    /** Fausse alerte : l'explication, puis les alertes qu'il reste (rien de plus quand elles sont illimitées). */
    fun missed(
        village: Village,
        prop: Int,
        state: HuntState,
    ): Line {
        val why = cleared(village, prop)
        return if (village.alerts == 0) why else Line.Missed(why, village.alerts - state.alarms)
    }

    /** Pourquoi la partie s'arrête : trop de fausses alertes, et la règle rappelée. */
    fun lost(village: Village): Line = Line.Lost(village.alerts)

    /** Le rappel du perroquet sur un élément déjà examiné. */
    fun known(
        village: Village,
        prop: Int,
    ): Line = if (village.props[prop].odd) Line.Known(found(village, prop)) else cleared(village, prop)

    /** Première marche de l'indice : la famille de règle enfreinte dans la grande loupe. */
    fun zone(oddity: Oddity): Line = Line.Zone(oddity.family)

    /** Seconde marche : la loupe se resserre et Jaco dit quoi regarder. */
    fun clue(oddity: Oddity): Line = Line.Clue(oddity)

    /** La phrase de victoire qui nomme la performance. */
    fun verdict(
        state: HuntState,
        hints: Int,
    ): Line.Verdict = Line.Verdict(state.total, state.cleared.size, hints)
}

package dev.kevin.kevcloche.domain.text

import dev.kevin.kevcloche.domain.model.Family
import dev.kevin.kevcloche.domain.model.HuntState
import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.Village

/**
 * Tout ce que dit Jaco : la blague d'une anomalie trouvée, pourquoi un élément ne cloche pas,
 * pourquoi la partie s'arrête, et les indices qui apprennent à chercher sans jouer à ta place.
 */
object Explain {
    /** La blague de l'anomalie de l'élément [prop]. */
    fun found(
        village: Village,
        prop: Int,
    ): String {
        val p = village.props[prop]
        val oddity = checkNotNull(p.oddity) { "L'élément $prop est normal" }
        return Jokes.FOUND.getValue(oddity).pick(p.look)
    }

    /** Pourquoi l'élément [prop] ne cloche pas (ou n'est que curieux). */
    fun cleared(
        village: Village,
        prop: Int,
    ): String {
        val p = village.props[prop]
        p.quirk?.let { return Jokes.QUIRK.getValue(it) }
        return Jokes.NORMAL.getValue(p.kind).pick(p.look)
    }

    /** Fausse alerte : l'explication, puis les alertes qu'il reste. */
    fun missed(
        village: Village,
        prop: Int,
        state: HuntState,
    ): String {
        val left = village.alerts - state.alarms
        val tail =
            when {
                village.alerts == 0 -> ""
                left == 1 -> " Attention : plus qu’une fausse alerte permise."
                else -> " Encore $left fausses alertes permises."
            }
        return cleared(village, prop) + tail
    }

    /** Pourquoi la partie s'arrête : trop de fausses alertes, et la règle rappelée. */
    fun lost(village: Village): String =
        "${village.alerts} fausses alertes ! Ce qui cloche est impossible, pas seulement curieux. " +
            "Tes trouvailles restent : reprends et regarde bien."

    /** Le rappel du perroquet sur un élément déjà examiné. */
    fun known(
        village: Village,
        prop: Int,
    ): String = if (village.props[prop].odd) "Celui-là, tu l’as déjà trouvé ! ${found(village, prop)}" else cleared(village, prop)

    /** Première marche de l'indice : la famille de règle enfreinte dans la grande loupe. */
    fun zone(oddity: Oddity): String =
        when (oddity.family) {
            Family.PLACE -> "Dans la loupe, une chose n’est pas à sa place."
            Family.FORME -> "Dans la loupe, une chose a une forme impossible."
            Family.PESANTEUR -> "Dans la loupe, une chose défie la pesanteur."
            Family.NOMBRE -> "Dans la loupe, un compte ne tombe pas juste."
            Family.OMBRE -> "Dans la loupe, une ombre n’obéit pas au soleil."
        }

    /** Seconde marche : la loupe se resserre et Jaco dit quoi regarder. */
    fun clue(oddity: Oddity): String = Jokes.CLUE.getValue(oddity)

    /** La phrase de victoire qui nomme la performance. */
    fun verdict(
        state: HuntState,
        hints: Int,
    ): String {
        val total = state.total
        val misses = state.cleared.size
        return when {
            misses == 0 && hints == 0 -> "$total sur $total, sans une seule fausse alerte : un œil de perroquet !"
            hints == 0 -> "$total sur $total sans indice, avec ${plural(misses, "fausse alerte")}."
            else -> "$total sur $total, avec ${plural(hints, "coup de loupe", "coups de loupe")}."
        }
    }

    private fun plural(
        n: Int,
        one: String,
        many: String = one.split(' ').joinToString(" ") { it + "s" },
    ): String = if (n == 1) "1 $one" else "$n $many"

    private fun List<String>.pick(look: Int): String = this[look.mod(size)]
}

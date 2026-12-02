package dev.kevin.kevcloche.domain.text

import dev.kevin.kevcloche.domain.model.Family
import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.PropKind
import dev.kevin.kevcloche.domain.model.Quirk

/**
 * Ce que dit Jaco, sous forme typée : le domaine décide QUOI dire, l'interface le dit dans la langue du
 * joueur (les blagues viennent des [dev.kevin.kevcloche.domain.text.voice.Voice], les phrases à nombres
 * des ressources, avec leurs pluriels). Changer de langue en pleine partie traduit aussitôt la réplique affichée.
 */
sealed interface Line {
    /** La blague d'une anomalie trouvée ; [variant] choisit l'une des deux tournures. */
    data class Found(
        val oddity: Oddity,
        val variant: Int,
    ) : Line

    /** Pourquoi un élément normal ne cloche pas ; [variant] choisit l'une des deux tournures. */
    data class Normal(
        val kind: PropKind,
        val variant: Int,
    ) : Line

    /** La vérité sur une curiosité : bizarre, mais possible. */
    data class Curious(
        val quirk: Quirk,
    ) : Line

    /** Fausse alerte : l'explication [why], puis les [left] alertes qu'il reste (toujours au moins une). */
    data class Missed(
        val why: Line,
        val left: Int,
    ) : Line

    /** Le rappel d'une anomalie déjà trouvée. */
    data class Known(
        val found: Found,
    ) : Line

    /** Partie arrêtée après [alerts] fausses alertes, avec la règle rappelée. */
    data class Lost(
        val alerts: Int,
    ) : Line

    /** Première marche de l'indice : la famille de règle enfreinte dans la grande loupe. */
    data class Zone(
        val family: Family,
    ) : Line

    /** Seconde marche de l'indice : quoi regarder dans la loupe resserrée. */
    data class Clue(
        val oddity: Oddity,
    ) : Line

    /** La phrase de victoire : [total] trouvailles, [misses] fausses alertes, [hints] coups de loupe. */
    data class Verdict(
        val total: Int,
        val misses: Int,
        val hints: Int,
    ) : Line {
        val kind: VerdictKind
            get() =
                when {
                    misses == 0 && hints == 0 -> VerdictKind.FLAWLESS
                    hints == 0 -> VerdictKind.MISSES
                    else -> VerdictKind.HINTS
                }
    }
}

/** Ce que retient le verdict : un sans-faute, les fausses alertes, ou l'aide de la loupe. */
enum class VerdictKind { FLAWLESS, MISSES, HINTS }

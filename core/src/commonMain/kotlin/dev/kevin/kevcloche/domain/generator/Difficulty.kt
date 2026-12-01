package dev.kevin.kevcloche.domain.generator

import dev.kevin.kevcloche.domain.model.Village

/**
 * Mesure de difficulté d'une scène : plus il y a d'éléments à passer en revue, plus les anomalies
 * sont discrètes et plus il y a de curiosités qui ressemblent à des anomalies, plus la scène est dure.
 */
object Difficulty {
    fun score(village: Village): Int {
        val props = village.props
        val subtle = props.sumOf { it.oddity?.subtle ?: 0 }
        val quirks = props.count { it.quirk != null }
        // Deux éléments de même sorte, l'un normal l'autre non : il faut comparer.
        val twins = props.count { p -> p.odd && props.any { it !== p && it.kind == p.kind && !it.odd } }
        return props.size + SUBTLE_WEIGHT * subtle + QUIRK_WEIGHT * quirks + twins
    }

    private const val SUBTLE_WEIGHT = 2
    private const val QUIRK_WEIGHT = 3
}

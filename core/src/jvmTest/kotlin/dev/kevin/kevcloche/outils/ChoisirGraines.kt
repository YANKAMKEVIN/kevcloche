package dev.kevin.kevcloche.outils

import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.domain.generator.CaseGenerator
import dev.kevin.kevcloche.domain.generator.Difficulty
import dev.kevin.kevcloche.domain.model.Case
import dev.kevin.kevcloche.domain.model.Topic
import dev.kevin.kevcloche.domain.solver.Verifier
import kotlin.test.Test

/**
 * Outil de conception : choisit la graine de chaque affaire générée de la campagne pour suivre la
 * courbe de difficulté, sans répéter le sujet du mensonge d'une affaire à l'autre. À lancer avec
 * `KEV_GRAINES=1`, puis recopier la table dans `Seeds.OFFSETS`.
 */
class ChoisirGraines {
    @Test
    fun `choisit les graines de la campagne`() {
        if (System.getenv("KEV_GRAINES") == null) return
        val offsets = IntArray(Campaign.LEVELS)
        var previous: String? = null
        for (number in FIRST_GENERATED..Campaign.LEVELS) {
            val target = Campaign.target(number)
            val params = Campaign.params(number)
            var chosen = -1
            var case: Case? = null
            for (tolerance in 0..MAX_TOLERANCE) {
                chosen =
                    (0 until SPAN).firstOrNull { k ->
                        val c = CaseGenerator.generate(params, number * BASE + k)
                        val s = Difficulty.score(c)
                        abs(s - target) <= tolerance && lieTopic(c) != previous
                    } ?: -1
                if (chosen >= 0) break
            }
            check(chosen >= 0) { "Aucune graine pour l'affaire $number (cible $target)" }
            case = CaseGenerator.generate(params, number * BASE + chosen)
            previous = lieTopic(case)
            offsets[number - 1] = chosen
            println("affaire $number : décalage $chosen, score ${Difficulty.score(case)} (cible $target), mensonge $previous")
        }
        println(offsets.toList().chunked(PER_LINE).joinToString(",\n") { "\"" + it.joinToString(" ") + "\"" })
    }

    /** Sujet du mensonge ; le ciel (jour, nuit, pluie) compte pour un seul sujet. */
    private fun lieTopic(case: Case): String {
        val s = checkNotNull(Verifier.solve(case))
        val topic = case.witnesses[s.liar].claim.topic
        return if (topic == Topic.MOMENT || topic == Topic.METEO) "CIEL" else topic.name
    }

    private fun abs(x: Int) = if (x < 0) -x else x

    private companion object {
        const val FIRST_GENERATED = 5
        const val SPAN = 1000
        const val BASE = 1_000L
        const val MAX_TOLERANCE = 4
        const val PER_LINE = 10
    }
}

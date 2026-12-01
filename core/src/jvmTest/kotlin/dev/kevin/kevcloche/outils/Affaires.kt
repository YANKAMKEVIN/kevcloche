package dev.kevin.kevcloche.outils

import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.domain.generator.Difficulty
import dev.kevin.kevcloche.domain.solver.Verifier
import dev.kevin.kevcloche.domain.text.Explain
import dev.kevin.kevcloche.domain.text.Phrases
import kotlin.test.Test

/** Outil de relecture : imprime chaque affaire de la campagne (phrases, réponse, explication). `KEV_AFFAIRES=1`. */
class Affaires {
    @Test
    fun `imprime les affaires de la campagne`() {
        if (System.getenv("KEV_AFFAIRES") == null) return
        for (n in 1..Campaign.LEVELS) {
            val case = Campaign.level(n)
            val s = checkNotNull(Verifier.solve(case))
            println("— Affaire $n (${case.quarter}, difficulté ${Difficulty.score(case)}, ${case.items.size} éléments)")
            case.witnesses.indices.forEach { println("   ${case.witnesses[it].name} : « ${Phrases.claim(case, it)} »") }
            println("   indice : ${Explain.method(case)}")
            println("   réponse : ${Explain.solved(case, s.liar, s.key)}")
        }
    }
}

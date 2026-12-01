package dev.kevin.kevcloche.outils

import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.domain.generator.Difficulty
import kotlin.test.Test

/** Outil de relecture : imprime chaque scène de la campagne (coin, difficulté, anomalies). `KEV_SCENES=1`. */
class Scenes {
    @Test
    fun `imprime les scenes de la campagne`() {
        if (System.getenv("KEV_SCENES") == null) return
        for (n in 1..Campaign.LEVELS) {
            val v = Campaign.level(n)
            val odd = v.props.mapNotNull { it.oddity }.joinToString()
            val quirks = v.props.mapNotNull { it.quirk }.joinToString()
            println(
                "Scène $n (${v.quarter}, ${v.props.size} éléments, difficulté ${Difficulty.score(
                    v,
                )}) : $odd ${if (quirks.isEmpty()) "" else "| $quirks"}",
            )
        }
    }
}

package dev.kevin.kevcloche.domain.campaign

import dev.kevin.kevcloche.domain.generator.GenParams
import dev.kevin.kevcloche.domain.generator.VillageGenerator
import dev.kevin.kevcloche.domain.model.Quarter
import dev.kevin.kevcloche.domain.model.Village

/** La scène du jour : une par jour, la même pour tout le monde (la graine est le jour). */
object Daily {
    /** Réglages du jour : un coin qui tourne, une scène bien remplie, toutes les familles, une fausse piste. */
    fun params(day: Long): GenParams {
        val quarter = Quarter.entries[(day % Quarter.entries.size).toInt()]
        return GenParams(
            quarter = quarter,
            props = if (quarter == Quarter.FLEUVE) PROPS - 1 else PROPS,
            maxSubtle = 3,
            bias = BIAS,
            quirks = 1,
        )
    }

    fun level(day: Long): Village = VillageGenerator.generate(params(day), seed(day))

    /** Graine du jour, affichée en fin de partie : la scène se rejoue à l'identique. */
    fun seed(day: Long): Long = DAY_SEED + day

    /** Série après une victoire le jour [day], sachant la dernière victoire [lastDay] et la série [streak]. */
    fun nextStreak(
        day: Long,
        lastDay: Long,
        streak: Int,
    ): Int =
        when (day) {
            lastDay -> streak
            lastDay + 1 -> streak + 1
            else -> 1
        }

    /** Série encore vivante le jour [day] (elle tombe si un jour entier a été sauté). */
    fun liveStreak(
        day: Long,
        lastDay: Long,
        streak: Int,
    ): Int = if (day - lastDay <= 1) streak else 0

    private const val DAY_SEED = 500_000L
    private const val PROPS = 14
    private const val BIAS = 1.0
}

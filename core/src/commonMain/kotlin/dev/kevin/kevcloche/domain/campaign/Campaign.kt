package dev.kevin.kevcloche.domain.campaign

import dev.kevin.kevcloche.domain.generator.GenParams
import dev.kevin.kevcloche.domain.generator.VillageGenerator
import dev.kevin.kevcloche.domain.model.Family
import dev.kevin.kevcloche.domain.model.Quarter
import dev.kevin.kevcloche.domain.model.Village

/** Une nouveauté de la campagne, annoncée à l'avance puis débloquée à sa scène. */
enum class Feature(
    val level: Int,
) {
    /** La pesanteur à l'envers : de l'eau qui monte, un toit renversé. */
    PESANTEUR(11),

    /** Les comptes qui ne tombent pas juste : pattes, ailes, heures. */
    NOMBRE(21),

    /** Les ombres tournées vers le soleil. */
    OMBRE(31),

    /** Les curiosités : bizarres, mais possibles. Des fausses pistes. */
    CURIOSITES(41),
}

/** Ce que chacune des quatre premières scènes apprend (une règle à la fois, par l'action). */
enum class Lesson { TAP, SEVERAL, ALERTS, HINT }

/**
 * La campagne : 60 scènes en 6 coins du village, 10 par coin. Les quatre premières sont faites main
 * (elles apprennent les règles), les autres sortent du générateur avec une graine fixe et des réglages
 * qui suivent la courbe de difficulté. Après la 60e, les scènes continuent sans fin : pas de mur.
 */
object Campaign {
    const val LEVELS = 60
    const val STAGE = 10
    const val STAGES = LEVELS / STAGE

    fun level(number: Int): Village {
        require(number >= 1) { "Les scènes commencent à 1" }
        Tutorial.SCENES.getOrNull(number - 1)?.let { return it }
        return cache.getOrPut(number) {
            // Les anomalies de la scène précédente passent en dernier : pas de redite d'une scène à l'autre.
            val previous = if (number - 1 > Tutorial.SCENES.size) level(number - 1).props.mapNotNull { it.oddity }.toSet() else emptySet()
            VillageGenerator.generate(params(number).copy(avoid = previous), seed(number))
        }
    }

    /** Les scènes déjà composées (chacune dépend de la précédente : on ne la refait pas). */
    private val cache = HashMap<Int, Village>()

    fun lesson(number: Int): Lesson? = Lesson.entries.getOrNull(number - 1)

    /** Coin du village (0..5) de la scène ; au-delà de la campagne, le dernier. */
    fun stage(number: Int): Int = ((number - 1) / STAGE).coerceIn(0, STAGES - 1)

    /** Scènes corsées : la 5e et la 10e de chaque coin (sauf au tout début). */
    fun isHard(number: Int): Boolean = number > STAGE / 2 && number % (STAGE / 2) == 0

    /** Nouveauté qui apparaît exactement à cette scène. */
    fun unlockedAt(number: Int): Feature? = Feature.entries.firstOrNull { it.level == number }

    /** Scènes qu'il reste à gagner avant le prochain coffre, une fois [won] gagnées (1..10). */
    fun toNextChest(won: Int): Int = STAGE - won % STAGE

    /** Coffres ouverts après [won] scènes gagnées. */
    fun chests(won: Int): Int = (won / STAGE).coerceAtMost(STAGES)

    fun seed(number: Int): Long = if (number <= LEVELS) CAMPAIGN_SEED + number * SEED_STEP else ENDLESS_SEED + number

    /** Familles d'anomalies ouvertes à la scène [number]. */
    fun families(number: Int): Set<Family> =
        buildSet {
            add(Family.PLACE)
            add(Family.FORME)
            if (number >= Feature.PESANTEUR.level) add(Family.PESANTEUR)
            if (number >= Feature.NOMBRE.level) add(Family.NOMBRE)
            if (number >= Feature.OMBRE.level) add(Family.OMBRE)
        }

    /**
     * Réglages du générateur : la scène se remplit de coin en coin, les anomalies deviennent plus
     * discrètes, les curiosités arrivent à la fin ; une scène corsée toutes les cinq.
     */
    fun params(number: Int): GenParams {
        val endless = number > LEVELS
        val stage = stage(number)
        val step = if (endless) ENDLESS_STEP else (number - 1) % STAGE
        val hard = isHard(number) || endless
        val quarter = if (endless) Quarter.entries[number % Quarter.entries.size] else Quarter.entries[stage]
        val crowd = BASE_PROPS + stage + step / GROWTH + (if (hard) 1 else 0)
        val curious = number >= Feature.CURIOSITES.level
        return GenParams(
            quarter = quarter,
            props = crowd.coerceAtMost(MAX_PROPS) - (if (quarter == Quarter.FLEUVE) RIVER_LESS else 0),
            families = families(number),
            // À la scène où elle apparaît, la nouveauté est forcément dans le tableau : on la découvre en jouant.
            must =
                when (unlockedAt(number)) {
                    Feature.PESANTEUR -> Family.PESANTEUR
                    Feature.NOMBRE -> Family.NOMBRE
                    Feature.OMBRE -> Family.OMBRE
                    else -> null
                },
            maxSubtle = if (stage < SUBTLE_FROM) 2 else 3,
            bias = stage * BIAS_STEP + if (hard) BIAS_STEP else 0.0,
            quirks = if (!curious) 0 else (if (stage == STAGES - 1) 2 else 1) + (if (hard) 1 else 0),
        )
    }

    private const val BASE_PROPS = 9
    private const val GROWTH = 4
    private const val MAX_PROPS = 15
    private const val ENDLESS_STEP = 7
    private const val RIVER_LESS = 2
    private const val SUBTLE_FROM = 2
    private const val BIAS_STEP = 0.35
    private const val CAMPAIGN_SEED = 70_000L
    private const val SEED_STEP = 101L
    private const val ENDLESS_SEED = 7_000_000L
}

package dev.kevin.kevcloche.scene

import dev.kevin.kevcloche.domain.model.Case
import dev.kevin.kevcloche.domain.model.CaseState
import dev.kevin.kevcloche.domain.model.MoveResult
import kotlin.math.PI
import kotlin.math.sin

/** Durées des animations, en millisecondes. Tout à zéro en mode rapide (parcours automatisés). */
data class Timing(
    val appearMs: Long = 420,
    val staggerMs: Long = 70,
    val ringMs: Long = 340,
    val missMs: Long = 380,
    val stampMs: Long = 450,
    val shakeMs: Long = 400,
) {
    companion object {
        val INSTANT = Timing(0, 0, 0, 0, 0, 0)
    }
}

/** Où en est un élément de la photo à un instant donné. */
data class ItemPose(
    /** Échelle (rebond d'apparition, 0 avant d'apparaître). */
    val scale: Float,
    /** Petit « non » de la tête (-1..1) quand le toucher tombe à côté. */
    val wobble: Float,
    /** Cercle d'or autour du détail trouvé (0..1 pendant qu'il se trace), ou -1. */
    val ring: Float,
    /** Croix rouge d'un toucher à côté (1 puis s'efface), ou -1. */
    val miss: Float,
)

/** Où en est la carte d'un témoin. */
data class CardPose(
    /** Secousse d'une fausse accusation (-1..1). */
    val shake: Float,
    /** Tampon « MENTEUR » (0..1 pendant qu'il tombe), ou -1. */
    val stamp: Float,
)

enum class CueKind { APPEAR, FOUND, MISS, STAMP, WRONG }

/** Un son à jouer à l'instant [at]. */
data class Cue(
    val at: Long,
    val kind: CueKind,
)

/**
 * La scène animée de l'enquête, en Kotlin pur : elle transforme les gestes en une chronologie
 * (apparition en rebond, cercle d'or, croix, secousse, tampon) que l'écran lit à chaque image.
 */
class CaseScene(
    case: Case,
    private val timing: Timing = Timing(),
) {
    private val appearAt = LongArray(case.items.size) { PAST }
    private val missAt = LongArray(case.items.size) { NEVER }
    private val shakeAt = LongArray(case.witnesses.size) { NEVER }
    private val stampAt = LongArray(case.witnesses.size) { NEVER }
    private var found = -1
    private var foundAt = NEVER

    /** Instant où toutes les animations lancées seront finies. */
    var settleAt: Long = PAST
        private set

    /**
     * Remet la scène dans l'état [state] ; [appearFrom] lance l'apparition en rebond des éléments,
     * un par un, à partir de cet instant ; [stamped] : témoin déjà démasqué.
     */
    fun reset(
        state: CaseState,
        appearFrom: Long? = null,
        stamped: Int? = null,
    ) {
        missAt.fill(NEVER)
        shakeAt.fill(NEVER)
        stampAt.fill(NEVER)
        settleAt = PAST
        appearAt.indices.forEach { i ->
            appearAt[i] = if (appearFrom == null) PAST else appearFrom + i * timing.staggerMs
        }
        if (appearFrom != null) settle(appearFrom + appearAt.size * timing.staggerMs + timing.appearMs)
        found = state.found ?: -1
        foundAt = if (state.found != null) PAST else NEVER
        if (stamped != null) stampAt[stamped] = PAST
    }

    /** Programme l'animation d'un geste joué à l'instant [now] ; renvoie les sons à jouer. */
    fun apply(
        result: MoveResult,
        now: Long,
    ): List<Cue> =
        when (result) {
            is MoveResult.Found -> {
                found = result.item
                foundAt = now
                settle(now + timing.ringMs)
                listOf(Cue(now, CueKind.FOUND))
            }
            is MoveResult.Missed -> {
                missAt[result.item] = now
                settle(now + timing.missMs)
                listOf(Cue(now, CueKind.MISS))
            }
            is MoveResult.Solved -> {
                // Détail déjà entouré : le tampon tombe tout de suite. Sinon (un seul témoin), le
                // cercle se trace d'abord.
                val fresh = result.state.found != null && result.state.found != found
                val stamp = if (fresh) now + timing.ringMs else now
                if (fresh) {
                    found = checkNotNull(result.state.found)
                    foundAt = now
                }
                stampAt[result.witness] = stamp
                settle(stamp + timing.stampMs)
                listOfNotNull(Cue(now, CueKind.FOUND).takeIf { fresh }, Cue(stamp, CueKind.STAMP))
            }
            is MoveResult.Wrong -> {
                shakeAt[result.witness] = now
                settle(now + timing.shakeMs)
                listOf(Cue(now, CueKind.WRONG))
            }
            MoveResult.NeedDetail, MoveResult.Ignored -> emptyList()
        }

    fun animating(now: Long): Boolean = now < settleAt

    fun itemPose(
        item: Int,
        now: Long,
    ): ItemPose {
        val appear = ratio(now, appearAt[item], timing.appearMs)
        val scale = if (now < appearAt[item]) 0f else easeOutBack(appear)
        val missing = missAt[item] != NEVER && now >= missAt[item] && now < missAt[item] + timing.missMs
        val t = if (missing) ratio(now, missAt[item], timing.missMs) else 1f
        return ItemPose(
            scale = scale,
            wobble = if (missing) wave(t) else 0f,
            ring = if (item == found && now >= foundAt) ratio(now, foundAt, timing.ringMs) else -1f,
            miss = if (missing) 1f - t else -1f,
        )
    }

    fun cardPose(
        witness: Int,
        now: Long,
    ): CardPose {
        val shaking = shakeAt[witness] != NEVER && now >= shakeAt[witness] && now < shakeAt[witness] + timing.shakeMs
        val stamped = stampAt[witness] != NEVER && now >= stampAt[witness]
        return CardPose(
            shake = if (shaking) wave(ratio(now, shakeAt[witness], timing.shakeMs)) else 0f,
            stamp = if (stamped) ratio(now, stampAt[witness], timing.stampMs) else -1f,
        )
    }

    private fun settle(at: Long) {
        if (at > settleAt) settleAt = at
    }

    private fun ratio(
        now: Long,
        start: Long,
        duration: Long,
    ): Float = if (duration <= 0 || start == PAST) 1f else ((now - start).toFloat() / duration).coerceIn(0f, 1f)

    companion object {
        private const val NEVER = Long.MAX_VALUE
        private const val PAST = Long.MIN_VALUE / 4
        private const val BACK = 1.70158f
        private const val WAVES = 3

        /** Va-et-vient qui s'amortit (secousse, « non » de la tête). */
        fun wave(t: Float): Float = sin(t * PI.toFloat() * WAVES) * (1f - t)

        /** Arrivée avec un léger dépassement : le rebond d'apparition. */
        fun easeOutBack(t: Float): Float {
            val u = t - 1f
            return 1f + (BACK + 1f) * u * u * u + BACK * u * u
        }
    }
}

package dev.kevin.kevcloche.scene

import dev.kevin.kevcloche.domain.model.HuntState
import dev.kevin.kevcloche.domain.model.MoveResult
import dev.kevin.kevcloche.domain.model.Village
import kotlin.math.PI
import kotlin.math.sin

/** Durées des animations, en millisecondes. Tout à zéro en mode rapide (parcours automatisés). */
data class Timing(
    val appearMs: Long = 420,
    val staggerMs: Long = 45,
    val ringMs: Long = 320,
    val flyMs: Long = 380,
    val swingMs: Long = 700,
    val missMs: Long = 380,
    /** Grille résolue laissée à l'écran, animations finies, avant la fenêtre de victoire. */
    val solvedHoldMs: Long = 900,
) {
    companion object {
        val INSTANT = Timing(0, 0, 0, 0, 0, 0, 0)
    }
}

/** Où en est un élément de la scène à un instant donné. */
data class PropPose(
    /** Échelle (rebond d'apparition, 0 avant d'apparaître). */
    val scale: Float,
    /** Petit « non » de la tête (-1..1) quand le toucher est une fausse alerte. */
    val wobble: Float,
    /** Cercle d'or autour de l'anomalie trouvée (0..1 pendant qu'il se trace), ou -1. */
    val ring: Float,
    /** Croix d'une fausse alerte (1 puis s'efface), ou -1. */
    val miss: Float,
    /** Cloche qui vole de l'élément vers le compteur (0..1), ou -1. */
    val flight: Float,
)

/** Où en est une cloche du compteur. */
data class BellPose(
    /** La cloche est arrivée : elle est pleine. */
    val lit: Boolean,
    /** Balancement de la cloche qui sonne (-1..1). */
    val swing: Float,
)

enum class CueKind { APPEAR, FOUND, BELL, MISS, LOST }

/** Un son à jouer à l'instant [at]. */
data class Cue(
    val at: Long,
    val kind: CueKind,
)

/**
 * La scène animée, en Kotlin pur : elle transforme les touchers en une chronologie (apparition en
 * rebond, cercle d'or, cloche qui vole jusqu'au compteur et sonne, croix d'une fausse alerte) que
 * l'écran lit à chaque image. Le plateau ne se redessine que tant que [animating] est vrai.
 */
class VillageScene(
    village: Village,
    private val timing: Timing = Timing(),
) {
    private val appearAt = LongArray(village.props.size) { PAST }
    private val foundAt = LongArray(village.props.size) { NEVER }
    private val missAt = LongArray(village.props.size) { NEVER }
    private val landAt = LongArray(village.anomalies.size) { NEVER }
    private val slotOf = IntArray(village.props.size) { -1 }
    private var found = 0

    /** Instant où toutes les animations lancées seront finies. */
    var settleAt: Long = PAST
        private set

    /** Remet la scène dans l'état [state] ; [appearFrom] lance l'apparition en rebond, élément par élément. */
    fun reset(
        state: HuntState,
        appearFrom: Long? = null,
    ) {
        foundAt.fill(NEVER)
        missAt.fill(NEVER)
        landAt.fill(NEVER)
        slotOf.fill(-1)
        settleAt = PAST
        appearAt.indices.forEach { i -> appearAt[i] = if (appearFrom == null) PAST else appearFrom + i * timing.staggerMs }
        if (appearFrom != null) settle(appearFrom + appearAt.size * timing.staggerMs + timing.appearMs)
        found = 0
        state.found.forEach { prop ->
            foundAt[prop] = PAST
            slotOf[prop] = found
            landAt[found++] = PAST
        }
    }

    /** Programme l'animation d'un geste joué à l'instant [now] ; renvoie les sons à jouer. */
    fun apply(
        result: MoveResult,
        now: Long,
    ): List<Cue> =
        when (result) {
            is MoveResult.Found -> ring(result.prop, now)
            is MoveResult.Won -> ring(result.prop, now)
            is MoveResult.Missed -> miss(result.prop, now, CueKind.MISS)
            is MoveResult.Lost -> miss(result.prop, now, CueKind.LOST)
            is MoveResult.Known, MoveResult.Ignored -> emptyList()
        }

    private fun ring(
        prop: Int,
        now: Long,
    ): List<Cue> {
        if (found >= landAt.size || slotOf[prop] >= 0) return emptyList()
        foundAt[prop] = now
        slotOf[prop] = found
        val land = now + timing.ringMs + timing.flyMs
        landAt[found++] = land
        settle(land + timing.swingMs)
        return listOf(Cue(now, CueKind.FOUND), Cue(land, CueKind.BELL))
    }

    private fun miss(
        prop: Int,
        now: Long,
        kind: CueKind,
    ): List<Cue> {
        missAt[prop] = now
        settle(now + timing.missMs)
        return listOf(Cue(now, kind))
    }

    fun animating(now: Long): Boolean = now < settleAt

    /** Cloches pleines au compteur à l'instant [now]. */
    fun bellsLit(now: Long): Int = landAt.count { it != NEVER && now >= it }

    fun propPose(
        prop: Int,
        now: Long,
    ): PropPose {
        val appear = ratio(now, appearAt[prop], timing.appearMs)
        val missing = missAt[prop] != NEVER && now >= missAt[prop] && now < missAt[prop] + timing.missMs
        val t = if (missing) ratio(now, missAt[prop], timing.missMs) else 1f
        val ringing = foundAt[prop] != NEVER && now >= foundAt[prop]
        val flyFrom = if (ringing) foundAt[prop] + timing.ringMs else NEVER
        val flying = ringing && foundAt[prop] != PAST && now >= flyFrom && now < flyFrom + timing.flyMs
        return PropPose(
            scale = if (now < appearAt[prop]) 0f else easeOutBack(appear),
            wobble = if (missing) wave(t) else 0f,
            ring = if (ringing) ratio(now, foundAt[prop], timing.ringMs) else -1f,
            miss = if (missing) 1f - t else -1f,
            flight = if (flying) ratio(now, flyFrom, timing.flyMs) else -1f,
        )
    }

    /** La cloche [slot] du compteur (dans l'ordre des trouvailles). */
    fun bellPose(
        slot: Int,
        now: Long,
    ): BellPose {
        val land = landAt.getOrElse(slot) { NEVER }
        val lit = land != NEVER && now >= land
        val swinging = lit && land != PAST && now < land + timing.swingMs
        return BellPose(lit, if (swinging) wave(ratio(now, land, timing.swingMs)) else 0f)
    }

    /** Case du compteur où vole la cloche de l'élément [prop], ou -1. */
    fun slot(prop: Int): Int = slotOf.getOrElse(prop) { -1 }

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

        /** Va-et-vient qui s'amortit (secousse, balancement de cloche). */
        fun wave(t: Float): Float = sin(t * PI.toFloat() * WAVES) * (1f - t)

        /** Arrivée avec un léger dépassement : le rebond d'apparition. */
        fun easeOutBack(t: Float): Float {
            val u = t - 1f
            return 1f + (BACK + 1f) * u * u * u + BACK * u * u
        }
    }
}

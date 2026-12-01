package dev.kevin.kevcloche.domain.generator

import dev.kevin.kevcloche.domain.model.Band
import dev.kevin.kevcloche.domain.model.Box
import dev.kevin.kevcloche.domain.model.PropKind
import dev.kevin.kevcloche.domain.model.Quarter
import dev.kevin.kevcloche.domain.model.Scene
import dev.kevin.kit.random.Mulberry32

/**
 * Où chaque bande de la scène peut recevoir un élément : le ciel en haut (hors du soleil), le fond
 * posé sur l'horizon, l'eau juste dessous au bord du fleuve, le sol au premier plan.
 */
object Layout {
    /** Haut du sol : au bord du fleuve, l'eau occupe le haut du premier plan. */
    fun groundTop(quarter: Quarter): Float = if (quarter == Quarter.FLEUVE) RIVER_BANK else Scene.GROUND_TOP

    /** Une place tirée au sort pour [kind], dans sa bande (elle peut encore toucher un voisin). */
    fun spot(
        kind: PropKind,
        quarter: Quarter,
        rng: Mulberry32,
    ): Box {
        val x = between(rng, kind.w / 2 + EDGE, Scene.WIDTH - kind.w / 2 - EDGE)
        return when (kind.band) {
            Band.SKY -> Box(x, between(rng, SKY_TOP + kind.h / 2, Scene.SKY_BOTTOM - kind.h / 2), kind.w, kind.h)
            Band.BACK -> Box.standing(x, Scene.HORIZON + between(rng, 0f, BACK_JITTER), kind.w, kind.h)
            Band.RIVER -> Box.standing(x, between(rng, RIVER_LOW, RIVER_HIGH), kind.w, kind.h)
            Band.GROUND -> {
                val top = groundTop(quarter) + kind.h
                Box.standing(x, between(rng, top, Scene.HEIGHT - EDGE), kind.w, kind.h)
            }
        }
    }

    /** Toutes les places possibles de [kind], sur une grille d'une unité : le recours quand le hasard échoue. */
    fun grid(
        kind: PropKind,
        quarter: Quarter,
    ): List<Box> {
        val xs = steps(kind.w / 2 + EDGE, Scene.WIDTH - kind.w / 2 - EDGE)
        val ys: List<Float> =
            when (kind.band) {
                Band.SKY -> steps(SKY_TOP + kind.h / 2, Scene.SKY_BOTTOM - kind.h / 2)
                Band.BACK -> listOf(Scene.HORIZON - kind.h / 2)
                Band.RIVER -> steps(RIVER_LOW, RIVER_HIGH).map { it - kind.h / 2 }
                Band.GROUND -> steps(groundTop(quarter) + kind.h, Scene.HEIGHT - EDGE).map { it - kind.h / 2 }
            }
        return ys.flatMap { y -> xs.map { x -> Box(x, y, kind.w, kind.h) } }
    }

    private fun steps(
        from: Float,
        to: Float,
    ): List<Float> = if (to <= from) listOf(from) else (0..(to - from).toInt()).map { from + it }

    /** La bande respecte-t-elle sa place ? (vérifié sur chaque scène, faite main ou générée) */
    fun fits(
        kind: PropKind,
        box: Box,
        quarter: Quarter,
    ): Boolean =
        box.inside &&
            when (kind.band) {
                Band.SKY -> box.bottom <= Scene.SKY_BOTTOM
                Band.BACK -> box.bottom >= Scene.HORIZON - TOLERANCE && box.bottom <= Scene.HORIZON + BACK_JITTER + TOLERANCE
                Band.RIVER -> quarter == Quarter.FLEUVE && box.bottom in RIVER_LOW - TOLERANCE..RIVER_HIGH + TOLERANCE
                Band.GROUND -> box.top >= groundTop(quarter) - TOLERANCE
            }

    /** Combien d'éléments au plus dans chaque bande (au-delà, ils ne tiendraient pas sans se toucher). */
    fun capacity(band: Band): Int =
        when (band) {
            Band.SKY -> 3
            Band.BACK -> 4
            Band.RIVER -> 2
            Band.GROUND -> 9
        }

    private fun between(
        rng: Mulberry32,
        from: Float,
        to: Float,
    ): Float = if (to <= from) from else from + (rng.next() * (to - from)).toFloat()

    private const val EDGE = 1.5f
    private const val SKY_TOP = 2f
    private const val BACK_JITTER = 1.5f
    private const val RIVER_LOW = 76f
    private const val RIVER_HIGH = 79f

    /** Au bord du fleuve, le sol commence sous l'eau. */
    const val RIVER_BANK = 81f
    private const val TOLERANCE = 0.01f
}

/** Les éléments de chaque coin du village, avec le nombre d'exemplaires permis. */
object Pools {
    fun of(quarter: Quarter): Map<PropKind, Int> = TABLE.getValue(quarter)

    private val TABLE: Map<Quarter, Map<PropKind, Int>> =
        mapOf(
            Quarter.MARCHE to
                mapOf(
                    PropKind.NUAGE to 2,
                    PropKind.OISEAUX to 1,
                    PropKind.MAISON to 2,
                    PropKind.ARBRE to 1,
                    PropKind.HORLOGE to 1,
                    PropKind.LAMPADAIRE to 1,
                    PropKind.VILLAGEOIS to 3,
                    PropKind.CHEVRE to 1,
                    PropKind.POULE to 2,
                    PropKind.MOTO to 1,
                    PropKind.JARRE to 1,
                    PropKind.ETAL to 2,
                ),
            Quarter.COUR to
                mapOf(
                    PropKind.NUAGE to 2,
                    PropKind.OISEAUX to 1,
                    PropKind.MAISON to 2,
                    PropKind.ARBRE to 1,
                    PropKind.PALMIER to 1,
                    PropKind.VILLAGEOIS to 2,
                    PropKind.CHEVRE to 2,
                    PropKind.POULE to 3,
                    PropKind.JARRE to 2,
                    PropKind.BALLON to 1,
                    PropKind.MOTO to 1,
                ),
            Quarter.FLEUVE to
                mapOf(
                    PropKind.NUAGE to 2,
                    PropKind.OISEAUX to 2,
                    PropKind.MAISON to 1,
                    PropKind.PALMIER to 2,
                    PropKind.ARBRE to 1,
                    PropKind.PIROGUE to 2,
                    PropKind.VILLAGEOIS to 2,
                    PropKind.CHEVRE to 1,
                    PropKind.JARRE to 2,
                    PropKind.POULE to 1,
                    PropKind.ETAL to 1,
                ),
            Quarter.ECOLE to
                mapOf(
                    PropKind.NUAGE to 2,
                    PropKind.OISEAUX to 1,
                    PropKind.MAISON to 1,
                    PropKind.ARBRE to 1,
                    PropKind.HORLOGE to 1,
                    PropKind.DRAPEAU to 1,
                    PropKind.LAMPADAIRE to 1,
                    PropKind.VILLAGEOIS to 3,
                    PropKind.BALLON to 2,
                    PropKind.MOTO to 1,
                    PropKind.POULE to 1,
                    PropKind.CHEVRE to 1,
                ),
            Quarter.FETE to
                mapOf(
                    PropKind.NUAGE to 1,
                    PropKind.OISEAUX to 1,
                    PropKind.MAISON to 2,
                    PropKind.PALMIER to 1,
                    PropKind.DRAPEAU to 2,
                    PropKind.LAMPADAIRE to 1,
                    PropKind.VILLAGEOIS to 3,
                    PropKind.ETAL to 1,
                    PropKind.MOTO to 1,
                    PropKind.CHEVRE to 1,
                    PropKind.POULE to 1,
                    PropKind.JARRE to 1,
                    PropKind.BALLON to 1,
                ),
            Quarter.SOIR to
                mapOf(
                    PropKind.NUAGE to 2,
                    PropKind.OISEAUX to 1,
                    PropKind.MAISON to 2,
                    PropKind.ARBRE to 1,
                    PropKind.PALMIER to 1,
                    PropKind.LAMPADAIRE to 2,
                    PropKind.HORLOGE to 1,
                    PropKind.VILLAGEOIS to 2,
                    PropKind.CHEVRE to 1,
                    PropKind.POULE to 1,
                    PropKind.MOTO to 1,
                    PropKind.JARRE to 1,
                    PropKind.ETAL to 1,
                ),
        )
}

/** Mélange de Fisher-Yates, reproductible. */
fun <T> shuffle(
    list: List<T>,
    rng: Mulberry32,
): List<T> {
    val out = list.toMutableList()
    for (i in out.lastIndex downTo 1) {
        val j = rng.nextInt(i + 1)
        val t = out[i]
        out[i] = out[j]
        out[j] = t
    }
    return out
}

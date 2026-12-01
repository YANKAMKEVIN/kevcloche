package dev.kevin.kevcloche.domain.generator

import dev.kevin.kevcloche.domain.check.Checker
import dev.kevin.kevcloche.domain.model.Band
import dev.kevin.kevcloche.domain.model.Box
import dev.kevin.kevcloche.domain.model.Family
import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.Prop
import dev.kevin.kevcloche.domain.model.PropKind
import dev.kevin.kevcloche.domain.model.Quarter
import dev.kevin.kevcloche.domain.model.Quirk
import dev.kevin.kevcloche.domain.model.Scene
import dev.kevin.kevcloche.domain.model.Village
import dev.kevin.kit.random.Mulberry32

/**
 * Réglages d'une scène générée.
 *  - [props] : nombre total d'éléments ; [anomalies] : combien portent une anomalie (1 à 5) ;
 *  - [families] : familles d'anomalies permises ; [must] : famille qui doit apparaître (une nouveauté) ;
 *  - [maxSubtle] : discrétion maximale ; [bias] : penchant pour les anomalies discrètes (0 : aucun) ;
 *  - [quirks] : curiosités possibles posées en fausses pistes ; [alerts] : fausses alertes permises ;
 *  - [avoid] : anomalies à garder pour plus tard si l'on peut.
 */
data class GenParams(
    val quarter: Quarter,
    val props: Int,
    val anomalies: Int = MAX_ANOMALIES,
    val families: Set<Family> = Family.entries.toSet(),
    val must: Family? = null,
    val maxSubtle: Int = 3,
    val bias: Double = 0.0,
    val quirks: Int = 0,
    val alerts: Int = Village.DEFAULT_ALERTS,
    /** Anomalies à éviter si possible (celles de la scène précédente) : pas de redite d'une scène à l'autre. */
    val avoid: Set<Oddity> = emptySet(),
) {
    companion object {
        const val MAX_ANOMALIES = 5
    }
}

/**
 * Le générateur de scènes : il tire les anomalies dans le catalogue, complète le décor avec les
 * éléments du coin, pose des fausses pistes, puis place tout sans chevauchement. Chaque scène est
 * contrôlée par [Checker] avant d'être rendue. Même graine, même scène, sur toutes les plateformes.
 */
object VillageGenerator {
    private const val ATTEMPTS = 300
    private const val TRIES_PER_PROP = 40

    fun generate(
        p: GenParams,
        seed: Long,
    ): Village {
        val rng = Mulberry32(seed)
        repeat(ATTEMPTS) {
            attempt(p, rng)?.let { return it }
        }
        error("Aucune scène valable pour $p (graine $seed)")
    }

    private fun attempt(
        p: GenParams,
        rng: Mulberry32,
    ): Village? {
        val pool = Pools.of(p.quarter)
        val odd = pickOddities(p, pool, rng) ?: return null
        val kinds = odd.map { it.kind }.toMutableList()
        // Les fausses pistes ont besoin d'un support : on le pose avant le reste du décor.
        val quirky = shuffle(pool.keys.filter { it.quirks.isNotEmpty() }.sortedBy { it.ordinal }, rng)
        quirky.take(p.quirks).forEach { add(kinds, it, pool, p.props) }
        fill(kinds, pool, p.props, rng)
        val quirks = pickQuirks(p, kinds, odd.size, rng) ?: return null
        val sunLeft = rng.next() < HALF
        val sun = Village(p.quarter, sunLeft, emptyList()).sun
        val placed = ArrayList<Pair<Int, Box>>()
        // Les plus grands d'abord : ils trouvent leur place tant qu'il y en a.
        val order = kinds.indices.sortedByDescending { kinds[it].w * kinds[it].h }
        for (i in order) {
            val box = place(kinds[i], p.quarter, placed.map { it.second } + sun, rng) ?: return null
            placed += i to box
        }
        val boxes = placed.toMap()
        val props =
            kinds.indices.map { i ->
                Prop(
                    kind = kinds[i],
                    box = boxes.getValue(i),
                    oddity = odd.getOrNull(i),
                    quirk = quirks[i],
                    look = rng.nextInt(LOOKS),
                    facing = if (rng.next() < HALF) -1 else 1,
                )
            }
        val village = Village(p.quarter, sunLeft, sortForDrawing(props), p.alerts)
        return village.takeIf { Checker.valid(it) && it.anomalies.size == p.anomalies }
    }

    /** Les anomalies : distinctes, sur des sortes d'éléments différentes, la nouveauté d'abord. */
    private fun pickOddities(
        p: GenParams,
        pool: Map<PropKind, Int>,
        rng: Mulberry32,
    ): List<Oddity>? {
        val allowed = Oddity.entries.filter { it.family in p.families && it.subtle <= p.maxSubtle && it.kind in pool }
        val ranked =
            allowed
                .map { it to it.subtle * p.bias + rng.next() * SPREAD }
                .sortedByDescending { it.second }
                .map { it.first }
                .sortedBy { it in p.avoid }
        val chosen = ArrayList<Oddity>()
        p.must?.let { family -> chosen += ranked.firstOrNull { it.family == family } ?: return null }
        // D'abord des familles variées, puis ce qui reste.
        for (o in ranked) {
            if (chosen.size < p.anomalies && o !in chosen && chosen.none { it.kind == o.kind || it.family == o.family }) chosen += o
        }
        for (o in ranked) {
            if (chosen.size < p.anomalies && o !in chosen && chosen.none { it.kind == o.kind }) chosen += o
        }
        val bands = chosen.groupingBy { it.kind.band }.eachCount()
        return chosen.takeIf { it.size == p.anomalies && bands.all { (band, n) -> n <= Layout.capacity(band) } }
    }

    /** Complète le décor jusqu'à [total] éléments, dans la limite des exemplaires et des bandes. */
    private fun fill(
        kinds: MutableList<PropKind>,
        pool: Map<PropKind, Int>,
        total: Int,
        rng: Mulberry32,
    ) {
        val candidates = pool.flatMap { (kind, copies) -> List(copies) { kind } }
        for (kind in shuffle(candidates, rng)) add(kinds, kind, pool, total)
    }

    private fun add(
        kinds: MutableList<PropKind>,
        kind: PropKind,
        pool: Map<PropKind, Int>,
        total: Int,
    ) {
        val room = kinds.size < total && kinds.count { it.band == kind.band } < Layout.capacity(kind.band)
        if (room && kinds.count { it == kind } < pool.getValue(kind)) kinds += kind
    }

    /** Les curiosités, posées sur des éléments normaux (jamais sur une anomalie). */
    private fun pickQuirks(
        p: GenParams,
        kinds: List<PropKind>,
        firstNormal: Int,
        rng: Mulberry32,
    ): Map<Int, Quirk>? {
        val out = HashMap<Int, Quirk>()
        val slots = shuffle((firstNormal until kinds.size).filter { kinds[it].quirks.isNotEmpty() }, rng)
        for (i in slots.take(p.quirks)) out[i] = kinds[i].quirks[rng.nextInt(kinds[i].quirks.size)]
        return out.takeIf { it.size == p.quirks }
    }

    private fun place(
        kind: PropKind,
        quarter: Quarter,
        taken: List<Box>,
        rng: Mulberry32,
    ): Box? {
        repeat(TRIES_PER_PROP) {
            val box = Layout.spot(kind, quarter, rng)
            if (taken.none { it.overlaps(box, Scene.GAP) }) return box
        }
        // Le hasard n'a rien trouvé : on balaie la bande et on tire parmi les places libres.
        val free = Layout.grid(kind, quarter).filter { box -> taken.none { it.overlaps(box, Scene.GAP) } }
        return if (free.isEmpty()) null else free[rng.nextInt(free.size)]
    }

    /** Ordre de dessin : le ciel, le fond, l'eau, puis le sol de l'arrière vers l'avant. */
    fun sortForDrawing(props: List<Prop>): List<Prop> = props.sortedWith(compareBy({ BAND_ORDER.indexOf(it.kind.band) }, { it.box.bottom }))

    private val BAND_ORDER = listOf(Band.SKY, Band.BACK, Band.RIVER, Band.GROUND)
    private const val HALF = 0.5
    private const val SPREAD = 4.0
    private const val LOOKS = 4
}

package dev.kevin.kevcloche.domain.model

/** Les six coins du village de la campagne : chacun a son décor et ses éléments. */
enum class Quarter { MARCHE, COUR, FLEUVE, ECOLE, FETE, SOIR }

/**
 * Un élément de la scène. [oddity] : l'anomalie impossible qu'il porte (sinon il est normal) ;
 * [quirk] : une curiosité possible (fausse piste). [look] varie l'apparence (teinte, pagne, sens) sans
 * rien changer aux règles ; [facing] : tourné vers la gauche (-1) ou la droite (1).
 */
data class Prop(
    val kind: PropKind,
    val box: Box,
    val oddity: Oddity? = null,
    val quirk: Quirk? = null,
    val look: Int = 0,
    val facing: Int = 1,
) {
    val odd: Boolean get() = oddity != null

    init {
        require(oddity == null || oddity.kind == kind) { "$oddity ne va pas sur $kind" }
        require(quirk == null || quirk.kind == kind) { "$quirk ne va pas sur $kind" }
        require(oddity == null || quirk == null) { "Un élément ne porte pas à la fois une anomalie et une curiosité" }
    }
}

/**
 * Une scène : le coin du village, le côté du soleil (les ombres partent de l'autre côté) et les
 * éléments. [alerts] : fausses alertes permises avant l'échec (0 : sans limite, pour apprendre).
 * Aucune réponse n'est stockée à part : les anomalies sont les éléments qui en portent une.
 */
data class Village(
    val quarter: Quarter,
    val sunLeft: Boolean,
    val props: List<Prop>,
    val alerts: Int = DEFAULT_ALERTS,
) {
    /** Numéros des éléments qui portent une anomalie, dans l'ordre de la scène. */
    val anomalies: List<Int> get() = props.indices.filter { props[it].odd }

    /** Côté vers lequel partent les ombres normales : -1 à gauche, 1 à droite. */
    val shadowSide: Int get() = if (sunLeft) 1 else -1

    /** Côté réel de l'ombre de l'élément [i] (inversée pour une anomalie d'ombre). */
    fun shadowOf(i: Int): Int = if (props[i].oddity?.family == Family.OMBRE) -shadowSide else shadowSide

    /** La place du soleil, dans un coin du ciel : rien ne s'y pose. */
    val sun: Box get() = Box(if (sunLeft) SUN_X else Scene.WIDTH - SUN_X, SUN_Y, SUN_SIZE, SUN_SIZE)

    companion object {
        const val DEFAULT_ALERTS = 3
        private const val SUN_X = 13f
        private const val SUN_Y = 13f
        private const val SUN_SIZE = 20f
    }
}

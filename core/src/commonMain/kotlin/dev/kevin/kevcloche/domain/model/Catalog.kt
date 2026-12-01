package dev.kevin.kevcloche.domain.model

/** Bande de la scène où se pose un élément. */
enum class Band {
    /** Le ciel : ce qui flotte ou vole. */
    SKY,

    /** Le fond : posé sur la ligne d'horizon (maisons, arbres, poteaux). */
    BACK,

    /** Le sol du premier plan : gens, bêtes, objets. */
    GROUND,

    /** L'eau du fleuve, juste sous l'horizon (seulement au bord du fleuve). */
    RIVER,
}

/**
 * Les sortes d'éléments de décor, avec leur bande et leur taille en unités de scène. Toutes les tailles
 * dépassent [Scene.MIN_TARGET] : chaque élément est une cible franche pour le doigt.
 */
enum class PropKind(
    val band: Band,
    val w: Float,
    val h: Float,
) {
    NUAGE(Band.SKY, 22f, 14f),
    OISEAUX(Band.SKY, 20f, 14f),
    MAISON(Band.BACK, 26f, 26f),
    ARBRE(Band.BACK, 22f, 30f),
    PALMIER(Band.BACK, 17f, 32f),
    HORLOGE(Band.BACK, 15f, 28f),
    LAMPADAIRE(Band.BACK, 14f, 30f),
    DRAPEAU(Band.BACK, 15f, 28f),
    VILLAGEOIS(Band.GROUND, 14f, 26f),
    CHEVRE(Band.GROUND, 20f, 16f),
    POULE(Band.GROUND, 14f, 14f),
    MOTO(Band.GROUND, 24f, 17f),
    JARRE(Band.GROUND, 14f, 17f),
    ETAL(Band.GROUND, 26f, 18f),
    BALLON(Band.GROUND, 14f, 14f),
    PIROGUE(Band.RIVER, 30f, 14f),
    ;

    /** L'élément est posé par terre et porte une ombre (tout sauf le ciel et l'eau). */
    val casts: Boolean get() = band == Band.BACK || band == Band.GROUND

    /** Les bizarreries impossibles que peut porter cette sorte d'élément. */
    val oddities: List<Oddity> get() = Oddity.entries.filter { it.kind == this }

    val quirks: List<Quirk> get() = Quirk.entries.filter { it.kind == this }
}

/**
 * Familles d'anomalies : chacune est une règle du monde que l'anomalie enfreint. Elles s'ouvrent une à
 * une dans la campagne, et l'indice dit laquelle chercher.
 */
enum class Family {
    /** Une chose à une place où elle ne peut pas être (un poisson dans l'arbre). */
    PLACE,

    /** Une forme impossible (des roues carrées). */
    FORME,

    /** La pesanteur à l'envers (de l'eau qui coule vers le haut). */
    PESANTEUR,

    /** Un compte qui ne tombe pas juste (une horloge à 13 heures, une poule à 4 pattes). */
    NOMBRE,

    /** Une ombre tournée vers le soleil. */
    OMBRE,
}

/**
 * Le catalogue typé des anomalies : chacune appartient à une sorte d'élément, à une famille, et a une
 * discrétion de 1 (saute aux yeux) à 3 (il faut bien regarder).
 */
enum class Oddity(
    val kind: PropKind,
    val family: Family,
    val subtle: Int,
) {
    NUAGE_CARRE(PropKind.NUAGE, Family.FORME, 1),
    NUAGE_PLUIE_MONTANTE(PropKind.NUAGE, Family.PESANTEUR, 2),
    OISEAUX_POISSONS(PropKind.OISEAUX, Family.PLACE, 1),
    OISEAUX_TROIS_AILES(PropKind.OISEAUX, Family.NOMBRE, 3),
    MAISON_PORTE_AU_TOIT(PropKind.MAISON, Family.PLACE, 2),
    MAISON_TOIT_RENVERSE(PropKind.MAISON, Family.PESANTEUR, 1),
    ARBRE_POISSON(PropKind.ARBRE, Family.PLACE, 1),
    ARBRE_RENVERSE(PropKind.ARBRE, Family.PESANTEUR, 1),
    ARBRE_MANGUES_CARREES(PropKind.ARBRE, Family.FORME, 3),
    PALMIER_COCOS_CARRES(PropKind.PALMIER, Family.FORME, 2),
    PALMIER_OMBRE(PropKind.PALMIER, Family.OMBRE, 3),
    HORLOGE_TREIZE(PropKind.HORLOGE, Family.NOMBRE, 3),
    HORLOGE_MOLLE(PropKind.HORLOGE, Family.FORME, 2),
    LAMPADAIRE_AMPOULE_EN_BAS(PropKind.LAMPADAIRE, Family.PLACE, 2),
    LAMPADAIRE_OMBRE(PropKind.LAMPADAIRE, Family.OMBRE, 3),
    DRAPEAU_MAT_FLOTTANT(PropKind.DRAPEAU, Family.PESANTEUR, 2),
    DRAPEAU_OMBRE(PropKind.DRAPEAU, Family.OMBRE, 3),
    VILLAGEOIS_TROIS_BRAS(PropKind.VILLAGEOIS, Family.NOMBRE, 2),
    VILLAGEOIS_OMBRE(PropKind.VILLAGEOIS, Family.OMBRE, 3),
    CHEVRE_CINQ_PATTES(PropKind.CHEVRE, Family.NOMBRE, 3),
    CHEVRE_OMBRE(PropKind.CHEVRE, Family.OMBRE, 3),
    POULE_QUATRE_PATTES(PropKind.POULE, Family.NOMBRE, 3),
    POULE_OEUF_CARRE(PropKind.POULE, Family.FORME, 2),
    MOTO_ROUES_CARREES(PropKind.MOTO, Family.FORME, 1),
    MOTO_OMBRE(PropKind.MOTO, Family.OMBRE, 3),
    JARRE_EAU_MONTANTE(PropKind.JARRE, Family.PESANTEUR, 2),
    ETAL_PYRAMIDE_SUR_POINTE(PropKind.ETAL, Family.PESANTEUR, 2),
    ETAL_TOMATES_CARREES(PropKind.ETAL, Family.FORME, 3),
    BALLON_CARRE(PropKind.BALLON, Family.FORME, 1),
    PIROGUE_VOLANTE(PropKind.PIROGUE, Family.PESANTEUR, 2),
    PIROGUE_PAGAIE_FOURCHETTE(PropKind.PIROGUE, Family.FORME, 2),
}

/**
 * Les curiosités : bizarres, mais tout à fait possibles. Ce sont les fausses pistes ; les toucher
 * compte comme une fausse alerte, et le perroquet explique pourquoi c'est vrai.
 */
enum class Quirk(
    val kind: PropKind,
) {
    MAISON_CHEVRE_SUR_LE_TOIT(PropKind.MAISON),
    VILLAGEOIS_PILE_SUR_LA_TETE(PropKind.VILLAGEOIS),
    MOTO_CHARGEMENT_GEANT(PropKind.MOTO),
    POULE_SUR_LA_JARRE(PropKind.JARRE),
}

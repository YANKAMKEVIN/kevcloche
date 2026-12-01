package dev.kevin.kevcloche.domain.text

import dev.kevin.kevcloche.domain.model.Family
import dev.kevin.kevcloche.domain.model.Oddity

/**
 * Le cabinet des bizarreries : chaque anomalie déjà trouvée y entre sous un petit nom, rangée par
 * famille. Le joueur voit ce qu'il a déjà débusqué et devine combien il en reste.
 */
object Cabinet {
    /** Le petit nom d'une anomalie, pour son étiquette dans le cabinet. */
    fun title(oddity: Oddity): String = TITLES.getValue(oddity)

    /** Une étagère par famille : les anomalies vues (dans l'ordre du catalogue) et le total. */
    fun shelves(seen: Set<Oddity>): List<Shelf> =
        Family.entries.map { family ->
            val all = Oddity.entries.filter { it.family == family }
            Shelf(family, all.filter { it in seen }, all.size)
        }

    data class Shelf(
        val family: Family,
        val seen: List<Oddity>,
        val total: Int,
    )

    private val TITLES: Map<Oddity, String> =
        mapOf(
            Oddity.NUAGE_CARRE to "Le nuage carré",
            Oddity.NUAGE_PLUIE_MONTANTE to "La pluie qui remonte",
            Oddity.OISEAUX_POISSONS to "Les poissons volants",
            Oddity.OISEAUX_TROIS_AILES to "L’oiseau à trois ailes",
            Oddity.MAISON_PORTE_AU_TOIT to "La porte sur le toit",
            Oddity.MAISON_TOIT_RENVERSE to "Le toit à l’envers",
            Oddity.ARBRE_POISSON to "Le poisson dans l’arbre",
            Oddity.ARBRE_RENVERSE to "L’arbre la tête en bas",
            Oddity.ARBRE_MANGUES_CARREES to "Les mangues carrées",
            Oddity.PALMIER_COCOS_CARRES to "Les cocos carrés",
            Oddity.PALMIER_OMBRE to "L’ombre du palmier",
            Oddity.HORLOGE_TREIZE to "L’horloge à treize heures",
            Oddity.HORLOGE_MOLLE to "L’horloge molle",
            Oddity.LAMPADAIRE_AMPOULE_EN_BAS to "L’ampoule au pied",
            Oddity.LAMPADAIRE_OMBRE to "L’ombre du lampadaire",
            Oddity.DRAPEAU_MAT_FLOTTANT to "Le mât qui flotte",
            Oddity.DRAPEAU_OMBRE to "L’ombre du drapeau",
            Oddity.VILLAGEOIS_TROIS_BRAS to "Le salut à trois bras",
            Oddity.VILLAGEOIS_OMBRE to "L’ombre du passant",
            Oddity.CHEVRE_CINQ_PATTES to "La chèvre à cinq pattes",
            Oddity.CHEVRE_OMBRE to "L’ombre de la chèvre",
            Oddity.POULE_QUATRE_PATTES to "La poule à quatre pattes",
            Oddity.POULE_OEUF_CARRE to "L’œuf carré",
            Oddity.MOTO_ROUES_CARREES to "Les roues carrées",
            Oddity.MOTO_OMBRE to "L’ombre de la moto",
            Oddity.JARRE_EAU_MONTANTE to "L’eau qui monte",
            Oddity.ETAL_PYRAMIDE_SUR_POINTE to "La pyramide sur la pointe",
            Oddity.ETAL_TOMATES_CARREES to "Les tomates carrées",
            Oddity.BALLON_CARRE to "Le ballon carré",
            Oddity.PIROGUE_VOLANTE to "La pirogue volante",
            Oddity.PIROGUE_PAGAIE_FOURCHETTE to "La pagaie fourchette",
        )
}

package dev.kevin.kevcloche.domain.campaign

import dev.kevin.kevcloche.domain.generator.VillageGenerator
import dev.kevin.kevcloche.domain.model.Box
import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.Prop
import dev.kevin.kevcloche.domain.model.PropKind
import dev.kevin.kevcloche.domain.model.Quarter
import dev.kevin.kevcloche.domain.model.Scene
import dev.kevin.kevcloche.domain.model.Village

/**
 * Les quatre premières scènes, faites main : une règle à la fois, apprise en jouant.
 *  1. Une seule anomalie, énorme, montrée du doigt : un toucher et c'est gagné.
 *  2. Deux anomalies : le compteur de cloches dit combien il en reste.
 *  3. Trois anomalies et les fausses alertes : toucher un élément normal est expliqué, et compté.
 *  4. Quatre anomalies, dont deux discrètes : l'indice et sa loupe apprennent à chercher.
 */
internal object Tutorial {
    private fun sky(
        kind: PropKind,
        x: Float,
        y: Float,
        oddity: Oddity? = null,
    ) = Prop(kind, Box(x, y, kind.w, kind.h), oddity)

    private fun back(
        kind: PropKind,
        x: Float,
        oddity: Oddity? = null,
        look: Int = 0,
    ) = Prop(kind, Box.standing(x, Scene.HORIZON, kind.w, kind.h), oddity, look = look)

    private fun ground(
        kind: PropKind,
        x: Float,
        bottom: Float,
        oddity: Oddity? = null,
        look: Int = 0,
        facing: Int = 1,
    ) = Prop(kind, Box.standing(x, bottom, kind.w, kind.h), oddity, look = look, facing = facing)

    val SCENES: List<Village> =
        listOf(
            Village(
                Quarter.MARCHE,
                sunLeft = true,
                props =
                    listOf(
                        sky(PropKind.NUAGE, 60f, 13f),
                        back(PropKind.MAISON, 22f),
                        back(PropKind.ARBRE, 66f, Oddity.ARBRE_POISSON),
                        ground(PropKind.POULE, 30f, 98f),
                        ground(PropKind.VILLAGEOIS, 76f, 108f, look = 1, facing = -1),
                    ),
                alerts = 0,
            ),
            Village(
                Quarter.MARCHE,
                sunLeft = false,
                props =
                    listOf(
                        sky(PropKind.NUAGE, 40f, 14f, Oddity.NUAGE_CARRE),
                        sky(PropKind.NUAGE, 64f, 18f),
                        back(PropKind.MAISON, 20f, look = 2),
                        back(PropKind.ARBRE, 50f),
                        ground(PropKind.POULE, 88f, 92f, facing = -1),
                        ground(PropKind.MOTO, 30f, 100f, Oddity.MOTO_ROUES_CARREES),
                        ground(PropKind.VILLAGEOIS, 70f, 104f, look = 2),
                    ),
                alerts = 0,
            ),
            Village(
                Quarter.MARCHE,
                sunLeft = true,
                props =
                    listOf(
                        sky(PropKind.OISEAUX, 55f, 14f, Oddity.OISEAUX_POISSONS),
                        sky(PropKind.NUAGE, 82f, 16f),
                        back(PropKind.ARBRE, 18f),
                        back(PropKind.LAMPADAIRE, 45f),
                        back(PropKind.MAISON, 76f, Oddity.MAISON_PORTE_AU_TOIT, look = 1),
                        ground(PropKind.ETAL, 24f, 88f),
                        ground(PropKind.POULE, 80f, 90f, Oddity.POULE_OEUF_CARRE, facing = -1),
                        ground(PropKind.VILLAGEOIS, 52f, 96f, look = 3),
                        ground(PropKind.JARRE, 30f, 116f),
                        ground(PropKind.VILLAGEOIS, 76f, 120f, look = 0, facing = -1),
                    ),
            ),
            Village(
                Quarter.MARCHE,
                sunLeft = false,
                props =
                    listOf(
                        sky(PropKind.NUAGE, 30f, 12f),
                        sky(PropKind.OISEAUX, 58f, 20f),
                        back(PropKind.ARBRE, 15f, Oddity.ARBRE_MANGUES_CARREES),
                        back(PropKind.HORLOGE, 36f, Oddity.HORLOGE_MOLLE),
                        back(PropKind.MAISON, 60f, look = 3),
                        back(PropKind.LAMPADAIRE, 86f, Oddity.LAMPADAIRE_AMPOULE_EN_BAS),
                        ground(PropKind.CHEVRE, 84f, 86f, facing = -1),
                        ground(PropKind.ETAL, 22f, 90f, Oddity.ETAL_TOMATES_CARREES),
                        ground(PropKind.VILLAGEOIS, 48f, 100f, look = 1),
                        ground(PropKind.ETAL, 70f, 112f, look = 1),
                        ground(PropKind.POULE, 20f, 118f),
                    ),
            ),
        ).map { it.copy(props = VillageGenerator.sortForDrawing(it.props)) }
}

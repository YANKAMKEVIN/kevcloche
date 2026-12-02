package dev.kevin.kevcloche.ui.text

import dev.kevin.kevcloche.domain.campaign.Feature
import dev.kevin.kevcloche.domain.campaign.Lesson
import dev.kevin.kevcloche.domain.model.Family
import dev.kevin.kevcloche.domain.model.PropKind
import dev.kevin.kevcloche.resources.Res
import dev.kevin.kevcloche.resources.family_forme
import dev.kevin.kevcloche.resources.family_nombre
import dev.kevin.kevcloche.resources.family_ombre
import dev.kevin.kevcloche.resources.family_pesanteur
import dev.kevin.kevcloche.resources.family_place
import dev.kevin.kevcloche.resources.feature_curiosites
import dev.kevin.kevcloche.resources.feature_nombre
import dev.kevin.kevcloche.resources.feature_ombre
import dev.kevin.kevcloche.resources.feature_pesanteur
import dev.kevin.kevcloche.resources.lesson_alerts
import dev.kevin.kevcloche.resources.lesson_hint
import dev.kevin.kevcloche.resources.lesson_several
import dev.kevin.kevcloche.resources.lesson_tap
import dev.kevin.kevcloche.resources.prop_arbre
import dev.kevin.kevcloche.resources.prop_ballon
import dev.kevin.kevcloche.resources.prop_chevre
import dev.kevin.kevcloche.resources.prop_drapeau
import dev.kevin.kevcloche.resources.prop_etal
import dev.kevin.kevcloche.resources.prop_horloge
import dev.kevin.kevcloche.resources.prop_jarre
import dev.kevin.kevcloche.resources.prop_lampadaire
import dev.kevin.kevcloche.resources.prop_maison
import dev.kevin.kevcloche.resources.prop_moto
import dev.kevin.kevcloche.resources.prop_nuage
import dev.kevin.kevcloche.resources.prop_oiseaux
import dev.kevin.kevcloche.resources.prop_palmier
import dev.kevin.kevcloche.resources.prop_pirogue
import dev.kevin.kevcloche.resources.prop_poule
import dev.kevin.kevcloche.resources.prop_villageois
import dev.kevin.kevcloche.resources.stage_0
import dev.kevin.kevcloche.resources.stage_1
import dev.kevin.kevcloche.resources.stage_2
import dev.kevin.kevcloche.resources.stage_3
import dev.kevin.kevcloche.resources.stage_4
import dev.kevin.kevcloche.resources.stage_5
import dev.kevin.kevcloche.resources.win_title_0
import dev.kevin.kevcloche.resources.win_title_1
import dev.kevin.kevcloche.resources.win_title_2
import dev.kevin.kevcloche.resources.win_title_3
import dev.kevin.kevcloche.resources.win_title_4
import dev.kevin.kevcloche.resources.win_title_5
import dev.kevin.kevcloche.resources.win_title_6
import dev.kevin.kevcloche.resources.win_title_7
import dev.kevin.kevcloche.resources.zone_forme
import dev.kevin.kevcloche.resources.zone_nombre
import dev.kevin.kevcloche.resources.zone_ombre
import dev.kevin.kevcloche.resources.zone_pesanteur
import dev.kevin.kevcloche.resources.zone_place
import org.jetbrains.compose.resources.StringResource

/** Nom d'un coin du village (une étape de la campagne). */
fun stageName(stage: Int): StringResource =
    when (stage) {
        0 -> Res.string.stage_0
        1 -> Res.string.stage_1
        2 -> Res.string.stage_2
        3 -> Res.string.stage_3
        4 -> Res.string.stage_4
        else -> Res.string.stage_5
    }

/** Nom d'une nouveauté de la campagne, annoncée à l'avance. */
val Feature.label: StringResource
    get() =
        when (this) {
            Feature.PESANTEUR -> Res.string.feature_pesanteur
            Feature.NOMBRE -> Res.string.feature_nombre
            Feature.OMBRE -> Res.string.feature_ombre
            Feature.CURIOSITES -> Res.string.feature_curiosites
        }

/** La règle qu'apprend chacune des quatre premières scènes. */
val Lesson.text: StringResource
    get() =
        when (this) {
            Lesson.TAP -> Res.string.lesson_tap
            Lesson.SEVERAL -> Res.string.lesson_several
            Lesson.ALERTS -> Res.string.lesson_alerts
            Lesson.HINT -> Res.string.lesson_hint
        }

/** Nom d'une famille d'anomalies (étagère du cabinet). */
val Family.label: StringResource
    get() =
        when (this) {
            Family.PLACE -> Res.string.family_place
            Family.FORME -> Res.string.family_forme
            Family.PESANTEUR -> Res.string.family_pesanteur
            Family.NOMBRE -> Res.string.family_nombre
            Family.OMBRE -> Res.string.family_ombre
        }

/** Première marche de l'indice : la règle enfreinte dans la grande loupe. */
val Family.zone: StringResource
    get() =
        when (this) {
            Family.PLACE -> Res.string.zone_place
            Family.FORME -> Res.string.zone_forme
            Family.PESANTEUR -> Res.string.zone_pesanteur
            Family.NOMBRE -> Res.string.zone_nombre
            Family.OMBRE -> Res.string.zone_ombre
        }

/** Nom d'un élément de la scène, pour les lecteurs d'écran. */
val PropKind.label: StringResource
    get() =
        when (this) {
            PropKind.NUAGE -> Res.string.prop_nuage
            PropKind.OISEAUX -> Res.string.prop_oiseaux
            PropKind.MAISON -> Res.string.prop_maison
            PropKind.ARBRE -> Res.string.prop_arbre
            PropKind.PALMIER -> Res.string.prop_palmier
            PropKind.HORLOGE -> Res.string.prop_horloge
            PropKind.LAMPADAIRE -> Res.string.prop_lampadaire
            PropKind.DRAPEAU -> Res.string.prop_drapeau
            PropKind.VILLAGEOIS -> Res.string.prop_villageois
            PropKind.CHEVRE -> Res.string.prop_chevre
            PropKind.POULE -> Res.string.prop_poule
            PropKind.MOTO -> Res.string.prop_moto
            PropKind.JARRE -> Res.string.prop_jarre
            PropKind.ETAL -> Res.string.prop_etal
            PropKind.BALLON -> Res.string.prop_ballon
            PropKind.PIROGUE -> Res.string.prop_pirogue
        }

/** Titres de victoire : ils tournent d'une scène à l'autre. */
fun victoryTitle(index: Int): StringResource =
    when (index) {
        0 -> Res.string.win_title_0
        1 -> Res.string.win_title_1
        2 -> Res.string.win_title_2
        3 -> Res.string.win_title_3
        4 -> Res.string.win_title_4
        5 -> Res.string.win_title_5
        6 -> Res.string.win_title_6
        else -> Res.string.win_title_7
    }

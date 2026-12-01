package dev.kevin.kevcloche.ui.text

import dev.kevin.kevcloche.domain.campaign.Feature
import dev.kevin.kevcloche.domain.campaign.Lesson
import dev.kevin.kevcloche.domain.model.Balloons
import dev.kevin.kevcloche.domain.model.Cage
import dev.kevin.kevcloche.domain.model.Clock
import dev.kevin.kevcloche.domain.model.FishBasin
import dev.kevin.kevcloche.domain.model.Goat
import dev.kevin.kevcloche.domain.model.Item
import dev.kevin.kevcloche.domain.model.Lamp
import dev.kevin.kevcloche.domain.model.Moto
import dev.kevin.kevcloche.domain.model.Person
import dev.kevin.kevcloche.domain.model.Shop
import dev.kevin.kevcloche.domain.model.Sky
import dev.kevin.kevcloche.domain.model.TeaTray
import dev.kevin.kevcloche.domain.model.Window
import dev.kevin.kevcloche.resources.Res
import dev.kevin.kevcloche.resources.feature_counting
import dev.kevin.kevcloche.resources.feature_hearsay
import dev.kevin.kevcloche.resources.feature_passerby
import dev.kevin.kevcloche.resources.feature_people
import dev.kevin.kevcloche.resources.item_balloons
import dev.kevin.kevcloche.resources.item_cage
import dev.kevin.kevcloche.resources.item_clock
import dev.kevin.kevcloche.resources.item_fish
import dev.kevin.kevcloche.resources.item_goat
import dev.kevin.kevcloche.resources.item_lamp
import dev.kevin.kevcloche.resources.item_moto
import dev.kevin.kevcloche.resources.item_passerby
import dev.kevin.kevcloche.resources.item_shop
import dev.kevin.kevcloche.resources.item_sky
import dev.kevin.kevcloche.resources.item_tea
import dev.kevin.kevcloche.resources.item_window
import dev.kevin.kevcloche.resources.lesson_accuse
import dev.kevin.kevcloche.resources.lesson_find
import dev.kevin.kevcloche.resources.lesson_hint
import dev.kevin.kevcloche.resources.lesson_tap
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
import org.jetbrains.compose.resources.StringResource

/** Nom d'un quartier de la campagne. */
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
            Feature.COUNTING -> Res.string.feature_counting
            Feature.PEOPLE -> Res.string.feature_people
            Feature.HEARSAY -> Res.string.feature_hearsay
            Feature.PASSERBY -> Res.string.feature_passerby
        }

/** La règle qu'apprend chacune des quatre premières affaires. */
val Lesson.text: StringResource
    get() =
        when (this) {
            Lesson.TAP_DETAIL -> Res.string.lesson_tap
            Lesson.ACCUSE -> Res.string.lesson_accuse
            Lesson.FIND_THEN_ACCUSE -> Res.string.lesson_find
            Lesson.HINT -> Res.string.lesson_hint
        }

/** Nom d'un élément de la photo pour les lecteurs d'écran ; `null` pour un témoin (on dit son prénom). */
val Item.label: StringResource?
    get() =
        when (this) {
            is Sky -> Res.string.item_sky
            is Clock -> Res.string.item_clock
            is Shop -> Res.string.item_shop
            is Window -> Res.string.item_window
            is Lamp -> Res.string.item_lamp
            is Balloons -> Res.string.item_balloons
            is TeaTray -> Res.string.item_tea
            is Cage -> Res.string.item_cage
            is FishBasin -> Res.string.item_fish
            is Moto -> Res.string.item_moto
            is Goat -> Res.string.item_goat
            is Person -> if (witness < 0) Res.string.item_passerby else null
        }

/** Titres de victoire : ils tournent d'une affaire à l'autre. */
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

package dev.kevin.kevcloche

import dev.kevin.kevcloche.domain.model.Box
import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.Progress
import dev.kevin.kevcloche.domain.model.Prop
import dev.kevin.kevcloche.domain.model.PropKind
import dev.kevin.kevcloche.domain.model.Quarter
import dev.kevin.kevcloche.domain.model.Quirk
import dev.kevin.kevcloche.domain.model.Scene
import dev.kevin.kevcloche.domain.model.Village
import dev.kevin.kevcloche.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Progression en mémoire pour les tests ; [fail] simule un stockage plein. */
class FakeProgressRepository(
    start: Progress = Progress(),
    var fail: Boolean = false,
) : ProgressRepository {
    private val state = MutableStateFlow(start)
    override val progress: StateFlow<Progress> = state

    override fun update(transform: (Progress) -> Progress): Boolean {
        state.value = transform(state.value).let { it.copy(writes = it.writes + 1) }
        return !fail
    }

    override fun reset() {
        state.value = Progress()
    }
}

/**
 * Scène d'école : 0 nuage normal, 1 maison avec une chèvre sur le toit (curiosité), 2 manguier au
 * poisson (anomalie), 3 poule à l'œuf carré (anomalie), 4 villageois normal. Deux fausses alertes permises.
 */
val SAMPLE =
    Village(
        Quarter.MARCHE,
        sunLeft = true,
        props =
            listOf(
                Prop(PropKind.NUAGE, Box(60f, 13f, 22f, 14f)),
                Prop(PropKind.MAISON, Box.standing(22f, Scene.HORIZON, 26f, 26f), quirk = Quirk.MAISON_CHEVRE_SUR_LE_TOIT),
                Prop(PropKind.ARBRE, Box.standing(66f, Scene.HORIZON, 22f, 30f), Oddity.ARBRE_POISSON),
                Prop(PropKind.POULE, Box.standing(30f, 98f, 14f, 14f), Oddity.POULE_OEUF_CARRE, look = 1),
                Prop(PropKind.VILLAGEOIS, Box.standing(76f, 108f, 14f, 26f)),
            ),
        alerts = 2,
    )

const val CLOUD = 0
const val HOUSE = 1
const val TREE = 2
const val HEN = 3
const val VILLAGER = 4

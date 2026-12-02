package dev.kevin.kevcloche.game

import dev.kevin.kevcloche.domain.campaign.Feature
import dev.kevin.kevcloche.domain.campaign.Lesson
import dev.kevin.kevcloche.domain.model.HuntState
import dev.kevin.kevcloche.domain.session.Hint
import dev.kevin.kevcloche.domain.text.Line

/** Ce qu'on joue : une scène de la campagne, ou la scène du jour. */
sealed interface GameMode {
    data class Route(
        val number: Int,
    ) : GameMode

    data class Daily(
        val day: Long,
    ) : GameMode
}

/** Fenêtre affichée par-dessus la scène (la scène ne bouge jamais). */
sealed interface Overlay {
    data object None : Overlay

    data object Pause : Overlay

    data class Won(
        val stars: Int,
        /** Numéro du titre de victoire (ils changent à chaque fois). */
        val title: Int,
        /** La phrase qui nomme la performance. */
        val verdict: Line.Verdict,
        /** Scènes restantes avant le prochain coffre (campagne seulement). */
        val toChest: Int,
        /** Coin du village dont le coffre vient de s'ouvrir, ou -1. */
        val chest: Int,
        /** Nouveauté qui arrive à la scène suivante. */
        val unlocks: Feature?,
        /** Série de jours après la scène du jour, ou 0 en campagne. */
        val streak: Int,
        /** Graine de la scène du jour (affichée : la scène se rejoue à l'identique), ou -1. */
        val seed: Long = -1,
    ) : Overlay

    /** Trop de fausses alertes : [reason] rappelle la règle. */
    data class Lost(
        val reason: Line,
    ) : Overlay
}

/** Ton du bandeau : une info, une trouvaille, une fausse alerte (toujours avec son symbole). */
enum class Tone { INFO, GOOD, WARN }

/** Une réplique de Jaco dans le bandeau ; [stamp] change à chaque fois pour rejouer l'effet. */
data class Note(
    val line: Line,
    val tone: Tone,
    val stamp: Int,
)

data class GameUiState(
    val mode: GameMode,
    val game: HuntState,
    val note: Note? = null,
    val hint: Hint? = null,
    val lesson: Lesson? = null,
    /** Élément montré par la main du tutoriel. */
    val pointAt: Int? = null,
    val overlay: Overlay = Overlay.None,
    /** Prochaine nouveauté de la campagne, annoncée sous la scène. */
    val upcoming: Feature? = null,
    val canRestart: Boolean = false,
    /** Étoiles encore possibles si la scène se gagne maintenant. */
    val stars: Int = 3,
)

sealed interface GameEvent {
    /** Toucher un élément de la scène. */
    data class PropTapped(
        val prop: Int,
    ) : GameEvent

    data object HintClicked : GameEvent

    /** Reprendre après la fausse alerte de trop. */
    data object RetryClicked : GameEvent

    data object RestartClicked : GameEvent

    data object PauseClicked : GameEvent

    data object ResumeClicked : GameEvent

    data object HintDismissed : GameEvent

    /** Gérés par l'écran (navigation) : scène suivante et retour à l'accueil. */
    data object NextClicked : GameEvent

    data object HomeClicked : GameEvent
}

/** Sons et vibrations de la partie (fournis par l'appli, muets en test). */
interface HuntFeedback {
    fun appear()

    fun found()

    fun bell()

    fun miss()

    fun known()

    fun retry()

    fun hint()

    fun win()

    fun lose()

    object Silent : HuntFeedback {
        override fun appear() = Unit

        override fun found() = Unit

        override fun bell() = Unit

        override fun miss() = Unit

        override fun known() = Unit

        override fun retry() = Unit

        override fun hint() = Unit

        override fun win() = Unit

        override fun lose() = Unit
    }
}

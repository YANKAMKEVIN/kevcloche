package dev.kevin.kevcloche.game

import dev.kevin.kevcloche.domain.campaign.Feature
import dev.kevin.kevcloche.domain.campaign.Lesson
import dev.kevin.kevcloche.domain.model.CaseState
import dev.kevin.kevcloche.domain.session.Hint

/** Ce qu'on joue : une affaire de la campagne, ou l'affaire du jour. */
sealed interface GameMode {
    data class Route(
        val number: Int,
    ) : GameMode

    data class Daily(
        val day: Long,
    ) : GameMode
}

/** Fenêtre affichée par-dessus la photo (la photo ne bouge jamais). */
sealed interface Overlay {
    data object None : Overlay

    data object Pause : Overlay

    data class Won(
        val stars: Int,
        /** Numéro du titre de victoire (ils changent à chaque fois). */
        val title: Int,
        /** Le menteur et la preuve, en une phrase. */
        val verdict: String,
        /** Affaires restantes avant le prochain coffre (campagne seulement). */
        val toChest: Int,
        /** Quartier dont le coffre vient de s'ouvrir, ou -1. */
        val chest: Int,
        /** Nouveauté qui arrive à l'affaire suivante. */
        val unlocks: Feature?,
        /** Série de jours après l'affaire du jour, ou 0 en campagne. */
        val streak: Int,
    ) : Overlay

    /** Fausse accusation : [reason] explique pourquoi ce témoin disait vrai. */
    data class Lost(
        val reason: String,
    ) : Overlay
}

/** Ton du bandeau : une info, une bonne piste, ou un avertissement (toujours avec son symbole). */
enum class Tone { INFO, GOOD, WARN }

/** Une phrase de l'inspectrice dans le bandeau ; [stamp] change à chaque fois pour rejouer l'effet. */
data class Note(
    val text: String,
    val tone: Tone,
    val stamp: Int,
)

/** La carte d'un témoin : son nom, son initiale (sur son badge) et sa phrase. */
data class WitnessCard(
    val name: String,
    val initial: Char,
    val claim: String,
)

data class GameUiState(
    val mode: GameMode,
    val game: CaseState,
    val witnesses: List<WitnessCard>,
    val note: Note? = null,
    val hint: Hint? = null,
    val lesson: Lesson? = null,
    /** Élément montré par la main du tutoriel. */
    val pointAt: Int? = null,
    /** Témoin démasqué (tampon sur sa carte). */
    val liar: Int? = null,
    val overlay: Overlay = Overlay.None,
    /** Prochaine nouveauté de la campagne, annoncée sous la photo. */
    val upcoming: Feature? = null,
    val canRetry: Boolean = false,
    val canRestart: Boolean = false,
    /** Étoiles encore possibles si l'enquête se résout maintenant. */
    val stars: Int = 3,
)

sealed interface GameEvent {
    /** Toucher un élément de la photo. */
    data class ItemTapped(
        val item: Int,
    ) : GameEvent

    /** Désigner un témoin comme menteur. */
    data class WitnessTapped(
        val witness: Int,
    ) : GameEvent

    data object HintClicked : GameEvent

    /** Reprendre juste avant une fausse accusation. */
    data object RetryClicked : GameEvent

    data object RestartClicked : GameEvent

    data object PauseClicked : GameEvent

    data object ResumeClicked : GameEvent

    data object HintDismissed : GameEvent

    /** Gérés par l'écran (navigation) : affaire suivante et retour à l'accueil. */
    data object NextClicked : GameEvent

    data object HomeClicked : GameEvent
}

/** Sons et vibrations de l'enquête (fournis par l'appli, muets en test). */
interface CaseFeedback {
    fun appear()

    fun found()

    fun miss()

    fun stamp()

    fun wrong()

    fun needDetail()

    fun retry()

    fun hint()

    fun win()

    fun lose()

    object Silent : CaseFeedback {
        override fun appear() = Unit

        override fun found() = Unit

        override fun miss() = Unit

        override fun stamp() = Unit

        override fun wrong() = Unit

        override fun needDetail() = Unit

        override fun retry() = Unit

        override fun hint() = Unit

        override fun win() = Unit

        override fun lose() = Unit
    }
}

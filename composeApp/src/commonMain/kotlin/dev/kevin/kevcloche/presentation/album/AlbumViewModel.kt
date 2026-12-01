package dev.kevin.kevcloche.presentation.album

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.domain.model.Progress
import dev.kevin.kevcloche.domain.text.Cabinet
import dev.kevin.kevcloche.domain.usecase.ObserveProgressUseCase
import dev.kevin.kevcloche.presentation.navigation.AppNavigator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Un coin du village dans le carnet de tournée. */
data class StageCard(
    val index: Int,
    /** Scènes gagnées dans ce coin du village (0..10). */
    val won: Int,
    val stars: Int,
    /** Tampon obtenu : les dix scènes sont gagnées. */
    val stamped: Boolean,
    /** Coin du village en cours. */
    val current: Boolean,
)

data class AlbumUiState(
    val stages: List<StageCard> = emptyList(),
    val stars: Int = 0,
    val bestStreak: Int = 0,
    /** Scènes gagnées au-delà de la campagne. */
    val beyond: Int = 0,
    /** Le cabinet des bizarreries : les anomalies déjà trouvées, par famille. */
    val cabinet: List<Cabinet.Shelf> = Cabinet.shelves(emptySet()),
)

class AlbumViewModel(
    observeProgress: ObserveProgressUseCase,
    private val navigator: AppNavigator,
) : ViewModel() {
    private val progress = observeProgress()

    val state: StateFlow<AlbumUiState> =
        progress
            .map(::toUiState)
            .stateIn(viewModelScope, SharingStarted.Eagerly, toUiState(progress.value))

    fun onBack() = navigator.back()

    private fun toUiState(p: Progress): AlbumUiState {
        val stages =
            (0 until Campaign.STAGES).map { i ->
                val from = i * Campaign.STAGE
                val won = (p.won - from).coerceIn(0, Campaign.STAGE)
                StageCard(
                    index = i,
                    won = won,
                    stars =
                        p.stars
                            .drop(from)
                            .take(Campaign.STAGE)
                            .sum(),
                    stamped = won == Campaign.STAGE,
                    current = Campaign.stage(p.level) == i && p.level <= Campaign.LEVELS,
                )
            }
        return AlbumUiState(stages, p.totalStars, p.daily.bestStreak, (p.won - Campaign.LEVELS).coerceAtLeast(0), Cabinet.shelves(p.seen))
    }
}

package com.example.flashcards.ui.community_decks.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcards.domain.models.SharedDeck
import com.example.flashcards.domain.use_cases.FetchSharedDecksUseCase
import com.example.flashcards.domain.use_cases.ImportDeckResult
import com.example.flashcards.domain.use_cases.ImportSharedDeckUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Coordinates loading community decks from Firestore and importing them locally.
 *
 * Follows the same MVVM pattern as QuestionCreationViewModel: a StateFlow for
 * UI state and a buffered Channel for one-shot effects.
 */
@HiltViewModel
class CommunityDecksViewModel @Inject constructor(
    private val fetchSharedDecksUseCase: FetchSharedDecksUseCase,
    private val importSharedDeckUseCase: ImportSharedDeckUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CommunityDecksState())
    val uiState: StateFlow<CommunityDecksState> = _uiState.asStateFlow()

    private val _effects = Channel<CommunityDecksEffect>(Channel.BUFFERED)
    val effects: Flow<CommunityDecksEffect> = _effects.receiveAsFlow()

    init {
        loadDecks()
    }

    /**
     * Dispatches a UI [event] to update state or trigger an action.
     */
    fun onEvent(event: CommunityDecksEvent) {
        when (event) {
            CommunityDecksEvent.LoadDecks -> loadDecks()
            is CommunityDecksEvent.ImportDeck -> importDeck(event.deck)
        }
    }

    private fun loadDecks() {
        if (_uiState.value.isLoading) return

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val decks = fetchSharedDecksUseCase()
                _uiState.update { it.copy(decks = decks, isLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Failed to load shared decks"
                    )
                }
            }
        }
    }

    private fun importDeck(deck: SharedDeck) {
        if (_uiState.value.isImporting) return

        _uiState.update { it.copy(isImporting = true) }
        viewModelScope.launch {
            try {
                when (val result = importSharedDeckUseCase(deck)) {
                    is ImportDeckResult.Imported ->
                        _effects.send(CommunityDecksEffect.DeckImported(result.subject.name))
                    is ImportDeckResult.AlreadyImported ->
                        _effects.send(
                            CommunityDecksEffect.DeckAlreadyImported(result.subject.name)
                        )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _effects.send(
                    CommunityDecksEffect.Error(e.message ?: "Failed to import deck")
                )
            } finally {
                _uiState.update { it.copy(isImporting = false) }
            }
        }
    }
}

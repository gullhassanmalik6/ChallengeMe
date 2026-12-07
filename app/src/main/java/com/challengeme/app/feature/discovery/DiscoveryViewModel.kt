package com.challengeme.app.feature.discovery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.challengeme.app.core.common.Result
import com.challengeme.app.core.ui.UiEvent
import com.challengeme.app.domain.model.Category
import com.challengeme.app.domain.model.Challenge
import com.challengeme.app.domain.repository.AuthRepository
import com.challengeme.app.domain.repository.ChallengeFilters
import com.challengeme.app.domain.repository.ChallengeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DiscoveryUiState(
    val categories: List<Category> = emptyList(),
    val challenges: List<Challenge> = emptyList(),
    val selectedCategoryId: String? = null,
    val maxMinutes: Int? = null,
    val query: String = "",
    val isBusy: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DiscoveryViewModel @Inject constructor(
    private val challengeRepository: ChallengeRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val filters = MutableStateFlow(ChallengeFilters())

    private val _uiState = MutableStateFlow(DiscoveryUiState())
    val uiState: StateFlow<DiscoveryUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            combine(
                challengeRepository.observeCategories(),
                filters.flatMapLatest { challengeRepository.observeDiscoverableChallenges(it) },
                filters,
            ) { categories, challenges, currentFilters ->
                DiscoveryUiState(
                    categories = categories,
                    challenges = challenges,
                    selectedCategoryId = currentFilters.categoryId,
                    maxMinutes = currentFilters.maxMinutes,
                    query = currentFilters.query.orEmpty(),
                )
            }.collect { state -> _uiState.value = state }
        }
    }

    fun onQueryChanged(query: String) {
        filters.update { it.copy(query = query) }
    }

    fun onCategorySelected(categoryId: String?) {
        filters.update { it.copy(categoryId = categoryId) }
    }

    fun onMaxMinutesSelected(minutes: Int?) {
        filters.update { it.copy(maxMinutes = minutes) }
    }

    fun onChallengeClicked(challengeId: String) {
        viewModelScope.launch {
            val session = authRepository.session.first() ?: return@launch
            _uiState.update { it.copy(isBusy = true) }
            when (val result = challengeRepository.assignFromDiscovery(session.userId, challengeId)) {
                is Result.Success -> _events.emit(UiEvent.NavigateToChallengeDetail(result.data.id))
                is Result.Error -> _events.emit(UiEvent.Message(com.challengeme.app.R.string.error_generic))
            }
            _uiState.update { it.copy(isBusy = false) }
        }
    }
}

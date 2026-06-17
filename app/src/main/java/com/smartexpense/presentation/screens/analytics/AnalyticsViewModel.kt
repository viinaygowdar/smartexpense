package com.smartexpense.presentation.screens.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartexpense.domain.model.AnalyticsSummary
import com.smartexpense.domain.usecase.GetAnalyticsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AnalyticsUiState(
    val isLoading: Boolean = true,
    val summary: AnalyticsSummary = AnalyticsSummary(),
    val error: String? = null
)

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    getAnalytics: GetAnalyticsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AnalyticsUiState())
    val state: StateFlow<AnalyticsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            getAnalytics()
                .catch { e ->
                    _state.value = AnalyticsUiState(isLoading = false, error = e.message)
                }
                .collect { summary ->
                    _state.value = AnalyticsUiState(isLoading = false, summary = summary)
                }
        }
    }
}

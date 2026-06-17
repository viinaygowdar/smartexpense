package com.smartexpense.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartexpense.domain.model.AnalyticsSummary
import com.smartexpense.domain.model.Expense
import com.smartexpense.domain.usecase.GetAnalyticsUseCase
import com.smartexpense.domain.usecase.GetExpensesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val summary: AnalyticsSummary = AnalyticsSummary(),
    val recentExpenses: List<Expense> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    getExpenses: GetExpensesUseCase,
    getAnalytics: GetAnalyticsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(getExpenses(), getAnalytics()) { expenses, summary ->
                HomeUiState(
                    isLoading = false,
                    summary = summary,
                    recentExpenses = expenses.take(5),
                    error = null
                )
            }.catch { e ->
                _state.value = HomeUiState(isLoading = false, error = e.message ?: "Unknown error")
            }.collect { _state.value = it }
        }
    }
}

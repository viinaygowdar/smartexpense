package com.smartexpense.presentation.screens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartexpense.domain.model.Expense
import com.smartexpense.domain.model.ExpenseCategory
import com.smartexpense.domain.usecase.DeleteExpenseUseCase
import com.smartexpense.domain.usecase.SearchExpensesUseCase
import com.smartexpense.presentation.state.ExpenseListState
import com.smartexpense.presentation.state.SortOrder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class ExpenseListViewModel @Inject constructor(
    private val searchExpenses: SearchExpensesUseCase,
    private val deleteExpense: DeleteExpenseUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ExpenseListState())
    val state: StateFlow<ExpenseListState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state
                .map { Triple(it.query, it.selectedCategory, it.sortOrder) }
                .distinctUntilChanged()
                .debounce { (query, _, _) -> if (query.isBlank()) 0L else 250L }
                .flatMapLatest { (query, category, sort) ->
                    searchExpenses(query)
                        .map { list -> applyFilters(list, category, sort) }
                }
                .onEach { result ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isRefreshing = false,
                        expenses = result,
                        error = null
                    )
                }
                .catch { e ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = e.message ?: "Failed to load expenses"
                    )
                }
                .collect()
        }
    }

    fun onQueryChange(query: String) {
        _state.value = _state.value.copy(query = query)
    }

    fun onCategorySelected(category: ExpenseCategory?) {
        _state.value = _state.value.copy(selectedCategory = category)
    }

    fun onSortChange(order: SortOrder) {
        _state.value = _state.value.copy(sortOrder = order)
    }

    fun onRefresh() {
        _state.value = _state.value.copy(isRefreshing = true)
        // Re-emit current filters to trigger reload.
        _state.value = _state.value.copy(query = _state.value.query)
    }

    fun delete(expense: Expense) {
        viewModelScope.launch { deleteExpense(expense) }
    }

    private fun applyFilters(
        list: List<Expense>,
        category: ExpenseCategory?,
        sort: SortOrder
    ): List<Expense> {
        val filtered = if (category == null) list else list.filter { it.category == category }
        return when (sort) {
            SortOrder.DATE_DESC -> filtered.sortedByDescending { it.date }
            SortOrder.DATE_ASC -> filtered.sortedBy { it.date }
            SortOrder.AMOUNT_DESC -> filtered.sortedByDescending { it.amount }
            SortOrder.AMOUNT_ASC -> filtered.sortedBy { it.amount }
        }
    }
}

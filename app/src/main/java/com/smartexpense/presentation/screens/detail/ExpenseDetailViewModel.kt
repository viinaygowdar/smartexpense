package com.smartexpense.presentation.screens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartexpense.domain.model.Expense
import com.smartexpense.domain.usecase.DeleteExpenseUseCase
import com.smartexpense.domain.usecase.GetExpenseByIdUseCase
import com.smartexpense.presentation.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExpenseDetailState(
    val isLoading: Boolean = true,
    val expense: Expense? = null,
    val deleted: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ExpenseDetailViewModel @Inject constructor(
    private val getExpenseById: GetExpenseByIdUseCase,
    private val deleteExpense: DeleteExpenseUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val expenseId: Long = savedStateHandle.get<Long>(Screen.ExpenseDetail.ARG_ID) ?: 0L

    private val _state = MutableStateFlow(ExpenseDetailState())
    val state: StateFlow<ExpenseDetailState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            val expense = getExpenseById(expenseId)
            _state.value = if (expense != null) {
                ExpenseDetailState(isLoading = false, expense = expense)
            } else {
                ExpenseDetailState(isLoading = false, error = "Expense not found")
            }
        }
    }

    fun delete() {
        val expense = _state.value.expense ?: return
        viewModelScope.launch {
            deleteExpense(expense).fold(
                onSuccess = { _state.value = _state.value.copy(deleted = true) },
                onFailure = { _state.value = _state.value.copy(error = it.message) }
            )
        }
    }
}

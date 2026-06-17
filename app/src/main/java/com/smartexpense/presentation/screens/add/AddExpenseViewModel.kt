package com.smartexpense.presentation.screens.add

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartexpense.domain.model.Expense
import com.smartexpense.domain.model.ExpenseCategory
import com.smartexpense.domain.usecase.AddExpenseUseCase
import com.smartexpense.domain.usecase.GetExpenseByIdUseCase
import com.smartexpense.domain.usecase.UpdateExpenseUseCase
import com.smartexpense.presentation.navigation.Screen
import com.smartexpense.presentation.state.AddExpenseFormState
import com.smartexpense.utils.CategoryClassifier
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddExpenseViewModel @Inject constructor(
    private val addExpense: AddExpenseUseCase,
    private val updateExpense: UpdateExpenseUseCase,
    private val getExpenseById: GetExpenseByIdUseCase,
    private val classifier: CategoryClassifier,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(AddExpenseFormState())
    val state: StateFlow<AddExpenseFormState> = _state.asStateFlow()

    init {
        val id = savedStateHandle.get<Long>(Screen.AddExpense.ARG_ID) ?: 0L
        val merchant = savedStateHandle.get<String>(Screen.AddExpense.ARG_MERCHANT).orEmpty()
        val amount = savedStateHandle.get<Float>(Screen.AddExpense.ARG_AMOUNT) ?: 0f
        val date = savedStateHandle.get<Long>(Screen.AddExpense.ARG_DATE) ?: 0L

        when {
            id > 0L -> loadExpense(id)
            merchant.isNotEmpty() || amount > 0f -> prefillFromScan(merchant, amount.toDouble(), date)
        }
    }

    private fun loadExpense(id: Long) {
        viewModelScope.launch {
            getExpenseById(id)?.let { e ->
                _state.value = AddExpenseFormState(
                    id = e.id,
                    title = e.title,
                    amount = e.amount.toString(),
                    category = e.category,
                    merchant = e.merchant,
                    date = e.date,
                    note = e.note,
                    isEditMode = true
                )
            }
        }
    }

    private fun prefillFromScan(merchant: String, amount: Double, date: Long) {
        _state.value = _state.value.copy(
            title = merchant.ifBlank { "Scanned expense" },
            merchant = merchant,
            amount = if (amount > 0) amount.toString() else "",
            category = classifier.classify(merchant),
            date = if (date > 0) date else System.currentTimeMillis()
        )
    }

    fun onTitleChange(value: String) {
        _state.value = _state.value.copy(title = value, titleError = null)
    }

    fun onAmountChange(value: String) {
        if (value.isEmpty() || value.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
            _state.value = _state.value.copy(amount = value, amountError = null)
        }
    }

    fun onCategoryChange(category: ExpenseCategory) {
        _state.value = _state.value.copy(category = category)
    }

    fun onMerchantChange(value: String) {
        _state.value = _state.value.copy(
            merchant = value,
            category = if (value.isNotBlank()) classifier.classify(value) else _state.value.category
        )
    }

    fun onDateChange(millis: Long) {
        _state.value = _state.value.copy(date = millis)
    }

    fun onNoteChange(value: String) {
        _state.value = _state.value.copy(note = value)
    }

    fun save() {
        val current = _state.value
        val amountValue = current.amount.toDoubleOrNull()

        val titleError = if (current.title.isBlank()) "Title is required" else null
        val amountError = when {
            amountValue == null -> "Enter a valid amount"
            amountValue <= 0.0 -> "Amount must be greater than zero"
            else -> null
        }

        if (titleError != null || amountError != null) {
            _state.value = current.copy(titleError = titleError, amountError = amountError)
            return
        }

        val expense = Expense(
            id = current.id,
            title = current.title.trim(),
            amount = amountValue!!,
            category = current.category,
            merchant = current.merchant.trim(),
            date = current.date,
            note = current.note.trim(),
            createdAt = if (current.isEditMode) System.currentTimeMillis() else System.currentTimeMillis()
        )

        viewModelScope.launch {
            _state.value = current.copy(isSaving = true)
            val result = if (current.isEditMode) updateExpense(expense).map { }
            else addExpense(expense).map { }

            _state.value = result.fold(
                onSuccess = { _state.value.copy(isSaving = false, saved = true) },
                onFailure = { _state.value.copy(isSaving = false, error = it.message) }
            )
        }
    }
}

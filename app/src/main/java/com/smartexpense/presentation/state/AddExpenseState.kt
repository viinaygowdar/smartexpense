package com.smartexpense.presentation.state

import com.smartexpense.domain.model.ExpenseCategory

data class AddExpenseFormState(
    val id: Long = 0L,
    val title: String = "",
    val amount: String = "",
    val category: ExpenseCategory = ExpenseCategory.OTHER,
    val merchant: String = "",
    val date: Long = System.currentTimeMillis(),
    val note: String = "",
    val titleError: String? = null,
    val amountError: String? = null,
    val isSaving: Boolean = false,
    val isEditMode: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null
)

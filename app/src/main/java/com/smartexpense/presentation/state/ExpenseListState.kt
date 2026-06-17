package com.smartexpense.presentation.state

import com.smartexpense.domain.model.Expense
import com.smartexpense.domain.model.ExpenseCategory

enum class SortOrder { DATE_DESC, DATE_ASC, AMOUNT_DESC, AMOUNT_ASC }

data class ExpenseListState(
    val isLoading: Boolean = true,
    val expenses: List<Expense> = emptyList(),
    val query: String = "",
    val selectedCategory: ExpenseCategory? = null,
    val sortOrder: SortOrder = SortOrder.DATE_DESC,
    val isRefreshing: Boolean = false,
    val error: String? = null
) {
    val isEmpty: Boolean get() = !isLoading && expenses.isEmpty()
}

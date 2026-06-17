package com.smartexpense.domain.usecase

import com.smartexpense.domain.model.Expense
import com.smartexpense.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Returns expenses matching [query]; a blank query returns everything.
 */
class SearchExpensesUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    operator fun invoke(query: String): Flow<List<Expense>> =
        if (query.isBlank()) repository.getAllExpenses()
        else repository.searchExpenses(query.trim())
}

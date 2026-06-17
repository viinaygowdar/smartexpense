package com.smartexpense.domain.repository

import com.smartexpense.domain.model.Expense
import com.smartexpense.domain.model.ExpenseCategory
import kotlinx.coroutines.flow.Flow

/**
 * Abstraction over expense persistence. The presentation/domain layers
 * depend only on this interface, never on Room.
 */
interface ExpenseRepository {
    fun getAllExpenses(): Flow<List<Expense>>
    fun searchExpenses(query: String): Flow<List<Expense>>
    fun getExpensesByCategory(category: ExpenseCategory): Flow<List<Expense>>
    fun getMonthlyExpenses(startOfMonth: Long, endOfMonth: Long): Flow<List<Expense>>
    suspend fun getExpenseById(id: Long): Expense?
    suspend fun insertExpense(expense: Expense): Long
    suspend fun updateExpense(expense: Expense)
    suspend fun deleteExpense(expense: Expense)
}

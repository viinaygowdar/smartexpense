package com.smartexpense.data.repository

import com.smartexpense.data.local.ExpenseDao
import com.smartexpense.data.mapper.toDomain
import com.smartexpense.data.mapper.toDomainList
import com.smartexpense.data.mapper.toEntity
import com.smartexpense.domain.model.Expense
import com.smartexpense.domain.model.ExpenseCategory
import com.smartexpense.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepositoryImpl @Inject constructor(
    private val dao: ExpenseDao
) : ExpenseRepository {

    override fun getAllExpenses(): Flow<List<Expense>> =
        dao.getAllExpenses().map { it.toDomainList() }

    override fun searchExpenses(query: String): Flow<List<Expense>> =
        dao.searchExpenses(query).map { it.toDomainList() }

    override fun getExpensesByCategory(category: ExpenseCategory): Flow<List<Expense>> =
        dao.getExpensesByCategory(category.label).map { it.toDomainList() }

    override fun getMonthlyExpenses(startOfMonth: Long, endOfMonth: Long): Flow<List<Expense>> =
        dao.getMonthlyExpenses(startOfMonth, endOfMonth).map { it.toDomainList() }

    override suspend fun getExpenseById(id: Long): Expense? =
        dao.getExpenseById(id)?.toDomain()

    override suspend fun insertExpense(expense: Expense): Long =
        dao.insert(expense.toEntity())

    override suspend fun updateExpense(expense: Expense) =
        dao.update(expense.toEntity())

    override suspend fun deleteExpense(expense: Expense) =
        dao.delete(expense.toEntity())
}

package com.smartexpense.domain.usecase

import com.smartexpense.domain.model.Expense
import com.smartexpense.domain.model.ExpenseCategory
import com.smartexpense.domain.repository.ExpenseRepository
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetAnalyticsUseCaseTest {

    private lateinit var useCase: GetAnalyticsUseCase

    @Before
    fun setUp() {
        useCase = GetAnalyticsUseCase(mockk<ExpenseRepository>())
    }

    private fun expense(amount: Double, category: ExpenseCategory) = Expense(
        title = "x",
        amount = amount,
        category = category,
        merchant = "m",
        date = System.currentTimeMillis()
    )

    @Test
    fun `summary totals reflect current-month expenses`() {
        val expenses = listOf(
            expense(100.0, ExpenseCategory.FOOD),
            expense(200.0, ExpenseCategory.FOOD),
            expense(50.0, ExpenseCategory.TRANSPORT)
        )
        val summary = useCase.buildSummary(expenses)

        assertEquals(350.0, summary.totalThisMonth, 0.001)
        assertEquals(3, summary.transactionCount)
        assertEquals(ExpenseCategory.FOOD, summary.topCategory)
    }

    @Test
    fun `average transaction is computed correctly`() {
        val expenses = listOf(
            expense(100.0, ExpenseCategory.FOOD),
            expense(300.0, ExpenseCategory.SHOPPING)
        )
        val summary = useCase.buildSummary(expenses)
        assertEquals(200.0, summary.averageTransaction, 0.001)
    }

    @Test
    fun `empty list yields zeroed summary`() {
        val summary = useCase.buildSummary(emptyList())
        assertEquals(0.0, summary.totalThisMonth, 0.001)
        assertEquals(0, summary.transactionCount)
        assertEquals(null, summary.topCategory)
    }

    @Test
    fun `category breakdown percentages sum to 100`() {
        val expenses = listOf(
            expense(250.0, ExpenseCategory.FOOD),
            expense(250.0, ExpenseCategory.TRANSPORT)
        )
        val summary = useCase.buildSummary(expenses)
        val totalPct = summary.categoryBreakdown.sumOf { it.percentage.toDouble() }
        assertTrue(totalPct in 99.0..101.0)
    }

    @Test
    fun `trend always contains six months`() {
        val summary = useCase.buildSummary(listOf(expense(10.0, ExpenseCategory.FOOD)))
        assertEquals(6, summary.monthlyTrend.size)
    }
}

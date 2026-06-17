package com.smartexpense.presentation

import app.cash.turbine.test
import com.smartexpense.domain.model.AnalyticsSummary
import com.smartexpense.domain.model.Expense
import com.smartexpense.domain.model.ExpenseCategory
import com.smartexpense.domain.usecase.GetAnalyticsUseCase
import com.smartexpense.domain.usecase.GetExpensesUseCase
import com.smartexpense.presentation.screens.home.HomeViewModel
import com.smartexpense.util.MainDispatcherRule
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getExpenses: GetExpensesUseCase = mockk()
    private val getAnalytics: GetAnalyticsUseCase = mockk()

    private fun expense(id: Long) = Expense(
        id = id, title = "Item $id", amount = 10.0 * id,
        category = ExpenseCategory.FOOD, merchant = "m", date = 0
    )

    @Test
    fun `state exposes recent five expenses and summary`() = runTest {
        val expenses = (1L..7L).map { expense(it) }
        every { getExpenses() } returns flowOf(expenses)
        every { getAnalytics() } returns flowOf(
            AnalyticsSummary(totalThisMonth = 280.0, transactionCount = 7, topCategory = ExpenseCategory.FOOD)
        )

        val viewModel = HomeViewModel(getExpenses, getAnalytics)

        viewModel.state.test {
            // Skip initial loading emission, await the populated state.
            var current = awaitItem()
            while (current.isLoading) current = awaitItem()

            assertFalse(current.isLoading)
            assertEquals(5, current.recentExpenses.size)
            assertEquals(280.0, current.summary.totalThisMonth, 0.001)
            assertEquals(ExpenseCategory.FOOD, current.summary.topCategory)
            cancelAndIgnoreRemainingEvents()
        }
    }
}

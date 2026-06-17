package com.smartexpense.presentation

import app.cash.turbine.test
import com.smartexpense.domain.model.Expense
import com.smartexpense.domain.model.ExpenseCategory
import com.smartexpense.domain.usecase.DeleteExpenseUseCase
import com.smartexpense.domain.usecase.SearchExpensesUseCase
import com.smartexpense.presentation.screens.list.ExpenseListViewModel
import com.smartexpense.presentation.state.SortOrder
import com.smartexpense.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ExpenseListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val searchExpenses: SearchExpensesUseCase = mockk()
    private val deleteExpense: DeleteExpenseUseCase = mockk()

    private val data = listOf(
        Expense(id = 1, title = "Coffee", amount = 50.0, category = ExpenseCategory.FOOD, merchant = "Cafe", date = 100),
        Expense(id = 2, title = "Cab", amount = 200.0, category = ExpenseCategory.TRANSPORT, merchant = "Uber", date = 200)
    )

    @Test
    fun `expenses load and sort by amount descending`() = runTest {
        every { searchExpenses(any()) } returns flowOf(data)
        val vm = ExpenseListViewModel(searchExpenses, deleteExpense)
        vm.onSortChange(SortOrder.AMOUNT_DESC)
        advanceUntilIdle()

        vm.state.test {
            var state = awaitItem()
            while (state.isLoading || state.expenses.isEmpty()) state = awaitItem()
            assertEquals(200.0, state.expenses.first().amount, 0.001)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `category filter narrows the list`() = runTest {
        every { searchExpenses(any()) } returns flowOf(data)
        val vm = ExpenseListViewModel(searchExpenses, deleteExpense)
        vm.onCategorySelected(ExpenseCategory.TRANSPORT)
        advanceUntilIdle()

        vm.state.test {
            var state = awaitItem()
            while (state.expenses.size != 1) state = awaitItem()
            assertEquals(ExpenseCategory.TRANSPORT, state.expenses.first().category)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `delete delegates to use case`() = runTest {
        every { searchExpenses(any()) } returns flowOf(data)
        coEvery { deleteExpense(any()) } returns Result.success(Unit)

        val vm = ExpenseListViewModel(searchExpenses, deleteExpense)
        vm.delete(data.first())
        advanceUntilIdle()

        coVerify { deleteExpense(data.first()) }
    }
}

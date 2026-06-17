package com.smartexpense.domain.usecase

import app.cash.turbine.test
import com.smartexpense.domain.model.Expense
import com.smartexpense.domain.model.ExpenseCategory
import com.smartexpense.domain.repository.ExpenseRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class SearchExpensesUseCaseTest {

    private lateinit var repository: ExpenseRepository
    private lateinit var useCase: SearchExpensesUseCase

    private val all = listOf(
        Expense(id = 1, title = "Coffee", amount = 50.0, category = ExpenseCategory.FOOD, merchant = "Cafe", date = 0),
        Expense(id = 2, title = "Cab", amount = 200.0, category = ExpenseCategory.TRANSPORT, merchant = "Uber", date = 0)
    )

    @Before
    fun setUp() {
        repository = mockk()
        useCase = SearchExpensesUseCase(repository)
    }

    @Test
    fun `blank query returns all expenses`() = runTest {
        every { repository.getAllExpenses() } returns flowOf(all)
        useCase("").test {
            assertEquals(2, awaitItem().size)
            awaitComplete()
        }
        verify { repository.getAllExpenses() }
    }

    @Test
    fun `non-blank query delegates to search`() = runTest {
        every { repository.searchExpenses("uber") } returns flowOf(listOf(all[1]))
        useCase("uber").test {
            val result = awaitItem()
            assertEquals(1, result.size)
            assertEquals("Cab", result.first().title)
            awaitComplete()
        }
        verify { repository.searchExpenses("uber") }
    }
}

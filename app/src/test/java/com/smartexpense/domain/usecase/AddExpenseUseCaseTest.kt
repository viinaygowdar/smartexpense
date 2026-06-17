package com.smartexpense.domain.usecase

import com.smartexpense.domain.model.Expense
import com.smartexpense.domain.model.ExpenseCategory
import com.smartexpense.domain.repository.ExpenseRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AddExpenseUseCaseTest {

    private lateinit var repository: ExpenseRepository
    private lateinit var useCase: AddExpenseUseCase

    private fun expense(title: String = "Lunch", amount: Double = 100.0) = Expense(
        title = title,
        amount = amount,
        category = ExpenseCategory.FOOD,
        merchant = "Swiggy",
        date = 0L
    )

    @Before
    fun setUp() {
        repository = mockk()
        useCase = AddExpenseUseCase(repository)
    }

    @Test
    fun `valid expense is inserted and returns id`() = runTest {
        coEvery { repository.insertExpense(any()) } returns 42L
        val result = useCase(expense())
        assertTrue(result.isSuccess)
        assertEquals(42L, result.getOrNull())
        coVerify(exactly = 1) { repository.insertExpense(any()) }
    }

    @Test
    fun `blank title fails validation`() = runTest {
        val result = useCase(expense(title = ""))
        assertTrue(result.isFailure)
        coVerify(exactly = 0) { repository.insertExpense(any()) }
    }

    @Test
    fun `zero amount fails validation`() = runTest {
        val result = useCase(expense(amount = 0.0))
        assertTrue(result.isFailure)
        coVerify(exactly = 0) { repository.insertExpense(any()) }
    }

    @Test
    fun `negative amount fails validation`() = runTest {
        val result = useCase(expense(amount = -5.0))
        assertTrue(result.isFailure)
    }
}

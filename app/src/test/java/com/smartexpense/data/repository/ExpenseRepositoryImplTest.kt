package com.smartexpense.data.repository

import app.cash.turbine.test
import com.smartexpense.data.local.ExpenseDao
import com.smartexpense.data.local.ExpenseEntity
import com.smartexpense.domain.model.Expense
import com.smartexpense.domain.model.ExpenseCategory
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ExpenseRepositoryImplTest {

    private lateinit var dao: ExpenseDao
    private lateinit var repository: ExpenseRepositoryImpl

    @Before
    fun setUp() {
        dao = mockk(relaxed = true)
        repository = ExpenseRepositoryImpl(dao)
    }

    @Test
    fun `getAllExpenses maps entities to domain`() = runTest {
        val entity = ExpenseEntity(
            id = 1, title = "Lunch", amount = 100.0, category = "Food",
            merchant = "Swiggy", date = 0, note = "", createdAt = 0
        )
        every { dao.getAllExpenses() } returns flowOf(listOf(entity))

        repository.getAllExpenses().test {
            val list = awaitItem()
            assertEquals(1, list.size)
            assertEquals(ExpenseCategory.FOOD, list.first().category)
            assertEquals("Lunch", list.first().title)
            awaitComplete()
        }
    }

    @Test
    fun `insertExpense forwards mapped entity to dao`() = runTest {
        val captured = slot<ExpenseEntity>()
        coEvery { dao.insert(capture(captured)) } returns 7L

        val id = repository.insertExpense(
            Expense(
                title = "Cab", amount = 200.0, category = ExpenseCategory.TRANSPORT,
                merchant = "Uber", date = 0
            )
        )

        assertEquals(7L, id)
        assertEquals("Transport", captured.captured.category)
        assertEquals("Cab", captured.captured.title)
    }

    @Test
    fun `getExpenseById returns null when missing`() = runTest {
        coEvery { dao.getExpenseById(99) } returns null
        assertEquals(null, repository.getExpenseById(99))
    }

    @Test
    fun `deleteExpense delegates to dao`() = runTest {
        repository.deleteExpense(
            Expense(id = 3, title = "x", amount = 1.0, category = ExpenseCategory.OTHER, merchant = "", date = 0)
        )
        coVerify { dao.delete(any()) }
    }
}

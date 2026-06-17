package com.smartexpense.presentation

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.smartexpense.domain.usecase.AddExpenseUseCase
import com.smartexpense.domain.usecase.GetExpenseByIdUseCase
import com.smartexpense.domain.usecase.UpdateExpenseUseCase
import com.smartexpense.presentation.screens.add.AddExpenseViewModel
import com.smartexpense.util.MainDispatcherRule
import com.smartexpense.utils.CategoryClassifier
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AddExpenseViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val addExpense: AddExpenseUseCase = mockk()
    private val updateExpense: UpdateExpenseUseCase = mockk()
    private val getExpenseById: GetExpenseByIdUseCase = mockk()
    private val classifier = CategoryClassifier()

    private fun viewModel(): AddExpenseViewModel = AddExpenseViewModel(
        addExpense, updateExpense, getExpenseById, classifier, SavedStateHandle()
    )

    @Test
    fun `empty title produces validation error`() = runTest {
        val vm = viewModel()
        vm.onAmountChange("100")
        vm.save()
        advanceUntilIdle()

        vm.state.test {
            val state = awaitItem()
            assertNotNull(state.titleError)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `valid form triggers add and marks saved`() = runTest {
        coEvery { addExpense(any()) } returns Result.success(1L)

        val vm = viewModel()
        vm.onTitleChange("Lunch")
        vm.onAmountChange("150")
        vm.save()
        advanceUntilIdle()

        vm.state.test {
            val state = awaitItem()
            assertTrue(state.saved)
            cancelAndIgnoreRemainingEvents()
        }
        coVerify { addExpense(any()) }
    }

    @Test
    fun `merchant change auto-selects category`() = runTest {
        val vm = viewModel()
        vm.onMerchantChange("Uber")

        vm.state.test {
            val state = awaitItem()
            assertEquals("Transport", state.category.label)
            cancelAndIgnoreRemainingEvents()
        }
    }
}

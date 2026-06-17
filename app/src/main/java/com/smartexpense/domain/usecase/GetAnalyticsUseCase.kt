package com.smartexpense.domain.usecase

import com.smartexpense.domain.model.AnalyticsSummary
import com.smartexpense.domain.model.CategorySpend
import com.smartexpense.domain.model.Expense
import com.smartexpense.domain.model.ExpenseTrend
import com.smartexpense.domain.repository.ExpenseRepository
import com.smartexpense.utils.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import javax.inject.Inject

/**
 * Derives an [AnalyticsSummary] (totals, top category, breakdown and trend)
 * from the full expense list.
 */
class GetAnalyticsUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    operator fun invoke(): Flow<AnalyticsSummary> =
        repository.getAllExpenses().map { expenses -> buildSummary(expenses) }

    fun buildSummary(expenses: List<Expense>): AnalyticsSummary {
        val (monthStart, monthEnd) = DateUtils.currentMonthRange()
        val thisMonth = expenses.filter { it.date in monthStart..monthEnd }

        val total = thisMonth.sumOf { it.amount }
        val count = thisMonth.size
        val average = if (count > 0) total / count else 0.0

        val byCategory = thisMonth.groupBy { it.category }
            .map { (category, items) -> category to items.sumOf { it.amount } }
            .sortedByDescending { it.second }

        val breakdown = byCategory.map { (category, sum) ->
            CategorySpend(
                category = category,
                total = sum,
                percentage = if (total > 0) (sum / total * 100).toFloat() else 0f
            )
        }

        return AnalyticsSummary(
            totalThisMonth = total,
            transactionCount = count,
            topCategory = byCategory.firstOrNull()?.first,
            averageTransaction = average,
            categoryBreakdown = breakdown,
            monthlyTrend = buildTrend(expenses)
        )
    }

    private fun buildTrend(expenses: List<Expense>): List<ExpenseTrend> {
        val months = 6
        val calendar = Calendar.getInstance()
        val result = mutableListOf<ExpenseTrend>()
        for (offset in (months - 1) downTo 0) {
            val cal = (calendar.clone() as Calendar).apply {
                add(Calendar.MONTH, -offset)
                set(Calendar.DAY_OF_MONTH, 1)
            }
            val (start, end) = DateUtils.monthRange(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH))
            val sum = expenses.filter { it.date in start..end }.sumOf { it.amount }
            result.add(
                ExpenseTrend(
                    monthLabel = DateUtils.shortMonthLabel(cal.get(Calendar.MONTH)),
                    year = cal.get(Calendar.YEAR),
                    month = cal.get(Calendar.MONTH),
                    total = sum
                )
            )
        }
        return result
    }
}

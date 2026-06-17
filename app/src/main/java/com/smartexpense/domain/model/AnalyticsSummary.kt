package com.smartexpense.domain.model

/**
 * Aggregated spending information used by the Home and Analytics screens.
 */
data class AnalyticsSummary(
    val totalThisMonth: Double = 0.0,
    val transactionCount: Int = 0,
    val topCategory: ExpenseCategory? = null,
    val averageTransaction: Double = 0.0,
    val categoryBreakdown: List<CategorySpend> = emptyList(),
    val monthlyTrend: List<ExpenseTrend> = emptyList()
)

/**
 * Total spend for a single category, with its share of overall spending.
 */
data class CategorySpend(
    val category: ExpenseCategory,
    val total: Double,
    val percentage: Float
)

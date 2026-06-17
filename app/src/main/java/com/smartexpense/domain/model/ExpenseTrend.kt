package com.smartexpense.domain.model

/**
 * One data point on the spending-over-time trend chart.
 * [monthLabel] is a short label such as "Jun" and [total] is the spend for that month.
 */
data class ExpenseTrend(
    val monthLabel: String,
    val year: Int,
    val month: Int,
    val total: Double
)

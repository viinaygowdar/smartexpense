package com.smartexpense.domain.model

/**
 * Core domain representation of a single expense.
 * Independent of any persistence framework.
 */
data class Expense(
    val id: Long = 0L,
    val title: String,
    val amount: Double,
    val category: ExpenseCategory,
    val merchant: String,
    val date: Long,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

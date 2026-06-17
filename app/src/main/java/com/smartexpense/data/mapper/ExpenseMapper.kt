package com.smartexpense.data.mapper

import com.smartexpense.data.local.ExpenseEntity
import com.smartexpense.domain.model.Expense
import com.smartexpense.domain.model.ExpenseCategory

/** Maps between the Room entity and the domain model. */

fun ExpenseEntity.toDomain(): Expense = Expense(
    id = id,
    title = title,
    amount = amount,
    category = ExpenseCategory.fromLabel(category),
    merchant = merchant,
    date = date,
    note = note,
    createdAt = createdAt
)

fun Expense.toEntity(): ExpenseEntity = ExpenseEntity(
    id = id,
    title = title,
    amount = amount,
    category = category.label,
    merchant = merchant,
    date = date,
    note = note,
    createdAt = createdAt
)

fun List<ExpenseEntity>.toDomainList(): List<Expense> = map { it.toDomain() }

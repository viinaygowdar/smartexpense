package com.smartexpense.presentation.navigation

/**
 * Type-safe route definitions for the navigation graph.
 */
sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Home : Screen("home")
    data object Expenses : Screen("expenses")
    data object Analytics : Screen("analytics")
    data object Settings : Screen("settings")
    data object Scanner : Screen("scanner")

    data object AddExpense : Screen("add_expense?id={id}&merchant={merchant}&amount={amount}&date={date}") {
        const val ARG_ID = "id"
        const val ARG_MERCHANT = "merchant"
        const val ARG_AMOUNT = "amount"
        const val ARG_DATE = "date"

        fun create(
            id: Long = 0L,
            merchant: String = "",
            amount: Double = 0.0,
            date: Long = 0L
        ): String = "add_expense?id=$id&merchant=$merchant&amount=$amount&date=$date"
    }

    data object ExpenseDetail : Screen("expense_detail/{id}") {
        const val ARG_ID = "id"
        fun create(id: Long): String = "expense_detail/$id"
    }
}

package com.smartexpense.presentation.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.smartexpense.presentation.screens.add.AddExpenseScreen
import com.smartexpense.presentation.screens.analytics.AnalyticsScreen
import com.smartexpense.presentation.screens.detail.ExpenseDetailScreen
import com.smartexpense.presentation.screens.home.HomeScreen
import com.smartexpense.presentation.screens.list.ExpenseListScreen
import com.smartexpense.presentation.screens.scanner.ReceiptScannerScreen
import com.smartexpense.presentation.screens.settings.SettingsScreen
import com.smartexpense.presentation.screens.splash.SplashScreen

@androidx.compose.runtime.Composable
fun SmartExpenseNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onTimeout = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                contentPadding = contentPadding,
                onAddExpense = { navController.navigate(Screen.AddExpense.create()) },
                onScanReceipt = { navController.navigate(Screen.Scanner.route) },
                onViewAll = { navController.navigate(Screen.Expenses.route) },
                onExpenseClick = { id -> navController.navigate(Screen.ExpenseDetail.create(id)) }
            )
        }

        composable(Screen.Expenses.route) {
            ExpenseListScreen(
                contentPadding = contentPadding,
                onAddExpense = { navController.navigate(Screen.AddExpense.create()) },
                onExpenseClick = { id -> navController.navigate(Screen.ExpenseDetail.create(id)) }
            )
        }

        composable(Screen.Analytics.route) {
            AnalyticsScreen(contentPadding = contentPadding)
        }

        composable(Screen.Settings.route) {
            SettingsScreen(contentPadding = contentPadding)
        }

        composable(Screen.Scanner.route) {
            ReceiptScannerScreen(
                onBack = { navController.popBackStack() },
                onReceiptParsed = { merchant, amount, date ->
                    navController.navigate(
                        Screen.AddExpense.create(merchant = merchant, amount = amount, date = date)
                    ) {
                        popUpTo(Screen.Scanner.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.AddExpense.route,
            arguments = listOf(
                navArgument(Screen.AddExpense.ARG_ID) {
                    type = NavType.LongType; defaultValue = 0L
                },
                navArgument(Screen.AddExpense.ARG_MERCHANT) {
                    type = NavType.StringType; defaultValue = ""
                },
                navArgument(Screen.AddExpense.ARG_AMOUNT) {
                    type = NavType.FloatType; defaultValue = 0f
                },
                navArgument(Screen.AddExpense.ARG_DATE) {
                    type = NavType.LongType; defaultValue = 0L
                }
            )
        ) {
            AddExpenseScreen(onBack = { navController.popBackStack() })
        }

        composable(
            route = Screen.ExpenseDetail.route,
            arguments = listOf(
                navArgument(Screen.ExpenseDetail.ARG_ID) { type = NavType.LongType }
            )
        ) {
            ExpenseDetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { id ->
                    navController.navigate(Screen.AddExpense.create(id = id))
                }
            )
        }
    }
}

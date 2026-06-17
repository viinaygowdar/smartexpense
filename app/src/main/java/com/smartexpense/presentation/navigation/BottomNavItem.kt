package com.smartexpense.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
) {
    HOME(Screen.Home, "Home", Icons.Filled.Home),
    EXPENSES(Screen.Expenses, "Expenses", Icons.Filled.ReceiptLong),
    ANALYTICS(Screen.Analytics, "Analytics", Icons.Filled.BarChart),
    SETTINGS(Screen.Settings, "Settings", Icons.Filled.Settings)
}

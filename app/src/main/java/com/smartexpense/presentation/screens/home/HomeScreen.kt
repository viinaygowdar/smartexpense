package com.smartexpense.presentation.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartexpense.presentation.components.ExpenseListItem
import com.smartexpense.presentation.components.LoadingView
import com.smartexpense.presentation.components.MonthlyTrendChart
import com.smartexpense.presentation.components.SectionHeader
import com.smartexpense.presentation.components.SummaryCard
import com.smartexpense.utils.CurrencyUtils

@Composable
fun HomeScreen(
    contentPadding: PaddingValues,
    onAddExpense: () -> Unit,
    onScanReceipt: () -> Unit,
    onViewAll: () -> Unit,
    onExpenseClick: (Long) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    if (state.isLoading) {
        LoadingView()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Hello 👋",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Here's your spending this month",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryCard(
                title = "This Month",
                value = CurrencyUtils.format(state.summary.totalThisMonth),
                icon = Icons.Filled.TrendingUp,
                modifier = Modifier.weight(1f)
            )
            SummaryCard(
                title = "Transactions",
                value = state.summary.transactionCount.toString(),
                icon = Icons.Filled.ReceiptLong,
                modifier = Modifier.weight(1f)
            )
        }

        SummaryCard(
            title = "Top Category",
            value = state.summary.topCategory?.label ?: "—",
            icon = Icons.Filled.Category,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ElevatedButton(onClick = onAddExpense, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text("Add", modifier = Modifier.padding(start = 8.dp))
            }
            OutlinedButton(onClick = onScanReceipt, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.CameraAlt, contentDescription = null)
                Text("Scan", modifier = Modifier.padding(start = 8.dp))
            }
        }

        if (state.summary.monthlyTrend.any { it.total > 0 }) {
            SectionHeader(title = "Monthly Trend")
            Card(shape = MaterialTheme.shapes.large) {
                MonthlyTrendChart(
                    trend = state.summary.monthlyTrend,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SectionHeader(title = "Recent", modifier = Modifier.weight(1f))
            OutlinedButton(onClick = onViewAll) { Text("View all") }
        }

        if (state.recentExpenses.isEmpty()) {
            Text(
                text = "No expenses yet. Add your first one!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            state.recentExpenses.forEach { expense ->
                ExpenseListItem(
                    expense = expense,
                    onClick = { onExpenseClick(expense.id) }
                )
            }
        }
    }
}

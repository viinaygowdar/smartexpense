package com.smartexpense.presentation.screens.analytics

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
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartexpense.presentation.components.CategoryBreakdownChart
import com.smartexpense.presentation.components.EmptyState
import com.smartexpense.presentation.components.ErrorState
import com.smartexpense.presentation.components.LoadingView
import com.smartexpense.presentation.components.MonthlyTrendChart
import com.smartexpense.presentation.components.SectionHeader
import com.smartexpense.presentation.components.SummaryCard
import com.smartexpense.utils.CurrencyUtils

@Composable
fun AnalyticsScreen(
    contentPadding: PaddingValues,
    viewModel: AnalyticsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    when {
        state.isLoading -> LoadingView(Modifier.padding(contentPadding))
        state.error != null -> ErrorState(message = state.error!!, modifier = Modifier.padding(contentPadding))
        state.summary.transactionCount == 0 -> EmptyState(
            icon = Icons.Filled.PieChart,
            title = "No data yet",
            subtitle = "Add some expenses to see your spending analytics.",
            modifier = Modifier.padding(contentPadding)
        )
        else -> {
            val summary = state.summary
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(contentPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Analytics",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryCard(
                        title = "Total This Month",
                        value = CurrencyUtils.format(summary.totalThisMonth),
                        icon = Icons.Filled.Payments,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        title = "Avg / Txn",
                        value = CurrencyUtils.format(summary.averageTransaction),
                        icon = Icons.Filled.Category,
                        modifier = Modifier.weight(1f)
                    )
                }

                SummaryCard(
                    title = "Top Category",
                    value = summary.topCategory?.label ?: "—",
                    icon = Icons.Filled.PieChart,
                    modifier = Modifier.fillMaxWidth()
                )

                SectionHeader(title = "Spending by Category")
                Card(shape = MaterialTheme.shapes.large) {
                    CategoryBreakdownChart(
                        breakdown = summary.categoryBreakdown,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                SectionHeader(title = "Monthly Trend")
                Card(shape = MaterialTheme.shapes.large) {
                    MonthlyTrendChart(
                        trend = summary.monthlyTrend,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

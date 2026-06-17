package com.smartexpense.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.smartexpense.domain.model.ExpenseCategory

@Composable
fun CategoryFilterRow(
    selected: ExpenseCategory?,
    onSelected: (ExpenseCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = remember { listOf<ExpenseCategory?>(null) + ExpenseCategory.entries }
    LazyRow(modifier = modifier) {
        items(categories) { category ->
            FilterChip(
                selected = selected == category,
                onClick = { onSelected(category) },
                label = { Text(category?.label ?: "All") },
                modifier = Modifier.padding(end = 8.dp),
                colors = FilterChipDefaults.filterChipColors()
            )
        }
    }
}

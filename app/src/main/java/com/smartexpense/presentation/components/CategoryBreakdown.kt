package com.smartexpense.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.smartexpense.domain.model.CategorySpend
import com.smartexpense.presentation.theme.CategoryColors
import com.smartexpense.utils.CurrencyUtils

/**
 * A donut/pie chart with a legend describing spend per category.
 */
@Composable
fun CategoryBreakdownChart(
    breakdown: List<CategorySpend>,
    modifier: Modifier = Modifier
) {
    if (breakdown.isEmpty()) return

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .size(180.dp)
                .align(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(180.dp)) {
                var startAngle = -90f
                breakdown.forEachIndexed { index, slice ->
                    val sweep = slice.percentage / 100f * 360f
                    drawArc(
                        color = CategoryColors[index % CategoryColors.size],
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 60f),
                        size = Size(size.width, size.height)
                    )
                    startAngle += sweep
                }
            }
            Text(
                text = "${breakdown.size}\ncategories",
                style = MaterialTheme.typography.labelLarge
            )
        }

        Column(
            modifier = Modifier.padding(top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            breakdown.forEachIndexed { index, slice ->
                LegendRow(
                    color = CategoryColors[index % CategoryColors.size],
                    label = "${slice.category.emoji} ${slice.category.label}",
                    value = "${CurrencyUtils.format(slice.total)} (${slice.percentage.toInt()}%)"
                )
            }
        }
    }
}

@Composable
private fun LegendRow(color: Color, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp)
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

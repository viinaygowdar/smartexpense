package com.smartexpense.domain.usecase

import android.net.Uri
import com.smartexpense.domain.repository.ExpenseRepository
import com.smartexpense.utils.CsvExporter
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Writes all expenses to a CSV file and returns its shareable [Uri].
 */
class ExportCsvUseCase @Inject constructor(
    private val repository: ExpenseRepository,
    private val csvExporter: CsvExporter
) {
    suspend operator fun invoke(): Result<Uri> = runCatching {
        val expenses = repository.getAllExpenses().first()
        csvExporter.export(expenses)
    }
}

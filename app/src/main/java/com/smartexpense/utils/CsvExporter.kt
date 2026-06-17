package com.smartexpense.utils

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.smartexpense.domain.model.Expense
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Serializes expenses to a CSV file in the app's cache and exposes it through
 * a [FileProvider] so it can be shared via an Android share intent.
 */
@Singleton
class CsvExporter @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun export(expenses: List<Expense>): Uri {
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(dir, "smartexpense_export.csv")

        file.bufferedWriter().use { writer ->
            writer.appendLine("Title,Amount,Category,Merchant,Date,Notes")
            expenses.forEach { e ->
                writer.appendLine(
                    listOf(
                        e.title.csv(),
                        e.amount.toString(),
                        e.category.label.csv(),
                        e.merchant.csv(),
                        DateUtils.formatCsvDate(e.date),
                        e.note.csv()
                    ).joinToString(",")
                )
            }
        }

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    /** Escapes a field for CSV (quotes when it contains a comma, quote or newline). */
    private fun String.csv(): String {
        val needsQuote = contains(",") || contains("\"") || contains("\n")
        val escaped = replace("\"", "\"\"")
        return if (needsQuote) "\"$escaped\"" else escaped
    }
}

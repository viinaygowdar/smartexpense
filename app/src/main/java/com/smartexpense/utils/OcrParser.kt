package com.smartexpense.utils

import com.smartexpense.domain.model.ReceiptData
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Extracts merchant, amount and date from raw OCR text using regex heuristics.
 * Designed to be unit-testable in isolation from ML Kit.
 */
@Singleton
class OcrParser @Inject constructor() {

    // Matches "Total: 1,234.56", "Amount 199", "Grand Total ₹450.00"
    private val amountKeywordRegex = Regex(
        "(?:grand\\s*total|total|amount|amt|balance due)\\s*[:\\-]?\\s*[₹$rs.]*\\s*([0-9]+(?:[.,][0-9]{1,2})?)",
        RegexOption.IGNORE_CASE
    )
    private val genericAmountRegex = Regex("([0-9]+\\.[0-9]{2})")

    private val dateFormats = listOf(
        "dd/MM/yyyy", "dd-MM-yyyy", "yyyy-MM-dd", "dd.MM.yyyy", "MM/dd/yyyy", "dd MMM yyyy"
    )
    private val dateRegex = Regex(
        "(\\d{1,2}[\\-/.\\s][A-Za-z0-9]{1,4}[\\-/.\\s]\\d{2,4})"
    )

    fun parse(rawText: String): ReceiptData {
        if (rawText.isBlank()) return ReceiptData(rawText = rawText)
        return ReceiptData(
            merchant = extractMerchant(rawText),
            amount = extractAmount(rawText),
            date = extractDate(rawText),
            rawText = rawText
        )
    }

    private fun extractMerchant(text: String): String? {
        // The merchant name is usually one of the first non-empty, mostly-alphabetic lines.
        return text.lines()
            .map { it.trim() }
            .firstOrNull { line ->
                line.length in 3..30 &&
                    line.count { it.isLetter() } >= line.length / 2 &&
                    !line.contains(Regex("[0-9]{3,}"))
            }
    }

    private fun extractAmount(text: String): Double? {
        val keyed = amountKeywordRegex.findAll(text)
            .mapNotNull { it.groupValues[1].normalizeNumber() }
            .toList()
        if (keyed.isNotEmpty()) return keyed.max()

        val generic = genericAmountRegex.findAll(text)
            .mapNotNull { it.groupValues[1].normalizeNumber() }
            .toList()
        return generic.maxOrNull()
    }

    private fun extractDate(text: String): Long? {
        val match = dateRegex.find(text)?.value?.trim() ?: return null
        for (pattern in dateFormats) {
            runCatching {
                val sdf = SimpleDateFormat(pattern, Locale.getDefault())
                sdf.isLenient = false
                return sdf.parse(match)?.time
            }
        }
        return null
    }

    private fun String.normalizeNumber(): Double? =
        replace(",", "").toDoubleOrNull()
}

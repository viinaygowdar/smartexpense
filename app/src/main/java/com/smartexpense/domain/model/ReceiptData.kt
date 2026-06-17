package com.smartexpense.domain.model

/**
 * The structured data extracted from a scanned receipt via OCR.
 * Any field may be null when it could not be confidently parsed.
 */
data class ReceiptData(
    val merchant: String? = null,
    val amount: Double? = null,
    val date: Long? = null,
    val rawText: String = ""
)

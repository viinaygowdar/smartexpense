package com.smartexpense.domain.repository

import android.net.Uri
import com.smartexpense.domain.model.ReceiptData

/**
 * Runs OCR over a captured receipt image and returns the structured result.
 */
interface ReceiptScanner {
    suspend fun scan(imageUri: Uri): ReceiptData
}

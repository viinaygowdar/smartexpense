package com.smartexpense.domain.usecase

import android.net.Uri
import com.smartexpense.domain.model.ReceiptData
import com.smartexpense.domain.repository.ReceiptScanner
import javax.inject.Inject

/**
 * Runs OCR on a captured receipt image and returns the parsed [ReceiptData].
 */
class ScanReceiptUseCase @Inject constructor(
    private val scanner: ReceiptScanner
) {
    suspend operator fun invoke(imageUri: Uri): Result<ReceiptData> =
        runCatching { scanner.scan(imageUri) }
}

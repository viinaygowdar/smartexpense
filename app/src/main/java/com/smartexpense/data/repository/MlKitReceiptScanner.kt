package com.smartexpense.data.repository

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.smartexpense.domain.model.ReceiptData
import com.smartexpense.domain.repository.ReceiptScanner
import com.smartexpense.utils.OcrParser
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * [ReceiptScanner] backed by ML Kit on-device text recognition. The raw text
 * is handed to [OcrParser] to produce structured [ReceiptData].
 */
@Singleton
class MlKitReceiptScanner @Inject constructor(
    @ApplicationContext private val context: Context,
    private val ocrParser: OcrParser
) : ReceiptScanner {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    override suspend fun scan(imageUri: Uri): ReceiptData =
        suspendCancellableCoroutine { continuation ->
            val image = InputImage.fromFilePath(context, imageUri)
            recognizer.process(image)
                .addOnSuccessListener { result ->
                    continuation.resume(ocrParser.parse(result.text))
                }
                .addOnFailureListener { error ->
                    continuation.resumeWithException(error)
                }
        }
}

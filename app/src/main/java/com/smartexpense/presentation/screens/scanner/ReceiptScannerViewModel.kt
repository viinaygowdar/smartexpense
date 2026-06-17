package com.smartexpense.presentation.screens.scanner

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartexpense.domain.model.ReceiptData
import com.smartexpense.domain.usecase.ScanReceiptUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ScannerUiState(
    val isScanning: Boolean = false,
    val result: ReceiptData? = null,
    val error: String? = null
)

@HiltViewModel
class ReceiptScannerViewModel @Inject constructor(
    private val scanReceipt: ScanReceiptUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ScannerUiState())
    val state: StateFlow<ScannerUiState> = _state.asStateFlow()

    fun onImageCaptured(uri: Uri) {
        viewModelScope.launch {
            _state.value = ScannerUiState(isScanning = true)
            scanReceipt(uri).fold(
                onSuccess = { data ->
                    _state.value = ScannerUiState(isScanning = false, result = data)
                },
                onFailure = { e ->
                    _state.value = ScannerUiState(
                        isScanning = false,
                        error = e.message ?: "Could not read the receipt"
                    )
                }
            )
        }
    }

    fun reset() {
        _state.value = ScannerUiState()
    }
}

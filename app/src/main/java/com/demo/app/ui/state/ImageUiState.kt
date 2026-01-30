package com.demo.app.ui.state

import androidx.compose.ui.graphics.ImageBitmap

/**
 * UI state for the Base64 image loading screen.
 */
sealed class ImageUiState {
    /**
     * Initial state — no input or no load attempted yet.
     */
    data object Idle : ImageUiState()

    /**
     * Decoding is in progress.
     */
    data object Loading : ImageUiState()

    /**
     * Image decoded and ready to display.
     */
    data class Success(val imageBitmap: ImageBitmap) : ImageUiState()

    /**
     * Decoding failed or invalid input.
     */
    data class Error(val message: String) : ImageUiState()
}

package com.demo.app.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.demo.app.data.decoder.Base64ImageDecoder
import com.demo.app.data.sample.SampleBase64
import com.demo.app.ui.state.ImageUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ViewModel for the Base64 image loading screen (MVVM).
 * Decodes Base64 input on background, exposes [ImageUiState] for the UI.
 */
class ImageViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<ImageUiState>(ImageUiState.Idle)
    val uiState: StateFlow<ImageUiState> = _uiState.asStateFlow()

    /**
     * Loads a sample image by type. PNG is read from res/raw/sample_png_base64.txt;
     * JPG, JPEG, SVG use inline samples.
     */
    fun loadSample(type: SampleBase64.Type, context: Context) {
        val base64 = SampleBase64.getBase64ForType(context, type)
        loadImage(base64)
    }

    /**
     * Loads an image from the given Base64 string: detects type, decodes, and
     * updates [uiState] to Loading → Success(ImageBitmap) or Error.
     */
    fun loadImage(base64: String) {
        val input = base64.trim()
        if (input.isEmpty()) {
            _uiState.update { ImageUiState.Error("Please enter a Base64 string") }
            return
        }

        viewModelScope.launch {
            _uiState.update { ImageUiState.Loading }
            runCatching {
                withContext(Dispatchers.Default) {
                    Base64ImageDecoder.decodeToImageBitmap(input)
                }
            }.fold(
                onSuccess = { bitmap ->
                    _uiState.update { ImageUiState.Success(bitmap) }
                },
                onFailure = { e ->
                    _uiState.update {
                        ImageUiState.Error(e.message ?: "Failed to decode image")
                    }
                }
            )
        }
    }

    /**
     * Resets UI state to Idle (e.g. to clear image or error).
     */
    fun reset() {
        _uiState.update { ImageUiState.Idle }
    }
}

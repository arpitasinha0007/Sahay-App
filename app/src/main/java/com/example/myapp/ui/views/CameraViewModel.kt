package com.example.myapp.ui.views

import androidx.camera.core.ImageProxy
import androidx.camera.view.PreviewView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.ui.Controller.CameraController
import com.example.myapp.ui.Controller.CameraUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch











@HiltViewModel
class CameraViewModel @Inject constructor(
  // ✅ ADD THIS,
    private val cameraController: CameraController
) : ViewModel() {

    private val _uiState = MutableStateFlow<CameraUiState>(CameraUiState.Idle)
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private var initialized = false

    fun processImageFrame(
        imageProxy: ImageProxy,
        isFrontCamera: Boolean
    ) {
        try {

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            imageProxy.close()
        }
    }
    fun initializeCamera() {
        if (initialized) return
        initialized = true

        viewModelScope.launch {
            _uiState.value = CameraUiState.Initializing

            try {
                cameraController.initialize()
                _uiState.value = CameraUiState.Ready
            } catch (e: Exception) {
                _uiState.value = CameraUiState.Error(
                    e.message ?: "Camera initialization failed"
                )
            }
        }
    }
    // ✅ THIS is what you're missing
    fun bindPreview(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView
    ) {
        cameraController.bindPreview(lifecycleOwner, previewView)
    }


    override fun onCleared() {
        super.onCleared()
        cameraController.shutdown()  // was: cameraController.unbind()
    }
}
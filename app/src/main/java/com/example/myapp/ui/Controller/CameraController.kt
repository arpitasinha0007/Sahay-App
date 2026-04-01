package com.example.myapp.ui.Controller

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import androidx.lifecycle.LifecycleOwner



sealed class CameraUiState {
    object Idle : CameraUiState()
    object Initializing : CameraUiState()
    object Ready : CameraUiState()
    data class Error(val message: String) : CameraUiState()
}

@Singleton
class CameraController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun shutdown() {
        cameraProvider?.unbindAll()
        cameraProvider = null
    }
    private var cameraProvider: ProcessCameraProvider? = null

    suspend fun initialize(): ProcessCameraProvider {
        return suspendCancellableCoroutine { continuation ->
            val future = ProcessCameraProvider.getInstance(context)
            future.addListener({
                try {
                    cameraProvider = future.get()
                    continuation.resume(cameraProvider!!)
                } catch (e: Exception) {
                    continuation.resumeWithException(e)
                }
            }, ContextCompat.getMainExecutor(context))
        }
    }

    fun bindPreview(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView
    ) {
        val provider = cameraProvider ?: return

        val preview = Preview.Builder().build().also {
            it.setSurfaceProvider(previewView.surfaceProvider)
        }

        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

        provider.unbindAll()
        provider.bindToLifecycle(
            lifecycleOwner,
            cameraSelector,
            preview
        )
    }

    fun unbind() {
        cameraProvider?.unbindAll()


    }
}
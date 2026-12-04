package com.example.miprimeraaplicacion.camera

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.miprimeraaplicacion.util.createProductPhotoFile
import com.example.miprimeraaplicacion.util.deletePhotoFile
import java.io.File

@Composable
fun ProductCameraPanel(
    onPhotoCaptured: (String) -> Unit
) {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val previewView = remember(context) {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    var isReady by remember { mutableStateOf(false) }
    var isInit by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Iniciando cámara...") }

    // La cámara se enlaza al ciclo de vida y se libera al salir de la pantalla
    DisposableEffect(context, lifecycleOwner, previewView, imageCapture) {

        var disposed = false
        var cameraProvider: ProcessCameraProvider? = null

        val providerFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)

        providerFuture.addListener({

            if (!disposed) {
                try {
                    val provider = providerFuture.get()

                    if (!disposed) {

                        cameraProvider = provider

                        val preview = Preview.Builder().build()
                        preview.setSurfaceProvider(previewView.surfaceProvider)

                        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                        if (provider.hasCamera(cameraSelector)) {

                            provider.unbindAll()
                            provider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview,
                                imageCapture
                            )

                            message = "Apunta al producto y toma la foto"
                            isReady = true

                        } else {
                            message = "No hay cámara trasera disponible en este dispositivo"
                            isReady = false
                        }
                    }

                } catch (exception: Exception) {
                    message = "Error al iniciar la cámara: " +
                            (exception.message ?: "Error desconocido")
                    isReady = false
                }

                isInit = false
            }

        }, executor)

        onDispose {
            disposed = true
            cameraProvider?.unbindAll()
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        if (!isReady && isInit) {
            CircularProgressIndicator()
        }

        AndroidView(
            factory = { previewView },
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .clip(RoundedCornerShape(20.dp))
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium
        )

        Button(
            onClick = {
                if (isSaving) return@Button

                isSaving = true
                message = "Guardando fotografía..."

                capturePhoto(
                    context = context,
                    imageCapture = imageCapture,
                    onSaved = { file ->
                        isSaving = false
                        onPhotoCaptured(file.absolutePath)
                    },
                    onFailure = { error ->
                        isSaving = false
                        message = error
                    }
                )
            },
            enabled = isReady && !isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(if (isSaving) "Guardando..." else "📸 Tomar foto")
        }
    }
}

private fun capturePhoto(
    context: Context,
    imageCapture: ImageCapture,
    onSaved: (File) -> Unit,
    onFailure: (String) -> Unit
) {
    val photoFile = try {
        createProductPhotoFile(context)
    } catch (exception: Exception) {
        onFailure(
            "No se pudo preparar el archivo: " +
                    (exception.message ?: "Error desconocido")
        )
        return
    }

    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    imageCapture.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {

            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                onSaved(photoFile)
            }

            override fun onError(exception: ImageCaptureException) {
                deletePhotoFile(photoFile.absolutePath)

                onFailure(
                    "Error al capturar la foto: " +
                            (exception.message ?: "Error desconocido")
                )
            }
        }
    )
}

package com.example.travelbuddies.screens

import android.content.ContentValues
import android.content.Context
import android.provider.MediaStore
import android.util.Log
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner

private const val TAG = "CameraHandler"

@Composable
fun CameraPreviewScreen(
    onImageCaptured: (uri: android.net.Uri) -> Unit,    // these two params (onImageCaptured and onClose) are function callbacks and are being passed from the MainActivity.kt file
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val previewView = remember { PreviewView(context) } // needed for later to show camera preview
    val preview = remember { Preview.Builder().build() }    // from docs: "provides a camera preview stream for displaying on-screen"

    val imageCapture = remember { ImageCapture.Builder().build() }  // object needed to shot the picture
    val lensFacing = CameraSelector.LENS_FACING_FRONT    // to select front camera, not back camera
    val cameraSelector = CameraSelector.Builder().requireLensFacing(lensFacing).build() // to select lens choice of previous line

    // using remember to avoid creating a new instance at each recomposition.
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    DisposableEffect(cameraProviderFuture) {    // to manage the camera lifecycle. from docs:"It's a side effect of composition that must run for any new unique value of key1 and must be reversed or cleaned up if key1 changes or if the DisposableEffect (ndr CameraPreviewScreen) leaves the composition"
        val listener = Runnable {
            try {
                val cameraProvider = cameraProviderFuture.get()
                cameraProvider.unbindAll()  // clear all connections before reconnecting
                cameraProvider.bindToLifecycle( //binds our camera with these params. needed to attach it to various objects
                    lifecycleOwner, // when you bind CameraX use cases (like preview or image capture) to a LifecycleOwner,CameraX automatically starts the camera when the lifecycle is in the foreground (so resumed) and stops it when paused (for example during rotation or backgrounding), eliminating the need to manually open or close the camera
                    cameraSelector,
                    preview,
                    imageCapture
                )
                preview.surfaceProvider = previewView.surfaceProvider   // tells CameraX:“Send the camera's continuous stream of frames to this view" from docs: "This will be called by CameraX when it needs a Surface for Preview. Surface is a buffer where frames are "drawn" before being composed on screen"
            } catch (exc: Exception) {
                Log.e(TAG, "Camera binding failed", exc)
            }
        }

        cameraProviderFuture.addListener(listener, ContextCompat.getMainExecutor(context))

        onDispose { // when the composable is removed, it frees up camera resources
            runCatching {
                val cameraProvider = cameraProviderFuture.get()
                cameraProvider.unbindAll()  // to stop using camera
            }.onFailure {
                Log.e(TAG, "Error closing camera", it)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        AndroidView({ previewView }, modifier = Modifier.fillMaxSize())     // since previewView is not a Composable, AndroidView allows to embed it in Compose
        Row(
            modifier = Modifier
                .padding(bottom = 64.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = {
                // captureImage is a function defined below
                captureImage(imageCapture, context) { uriParamThatWeWillUseSoon ->
                    onImageCaptured(uriParamThatWeWillUseSoon)    //we passed this function from MainActivity.kt
                }
            }) {
                Text("Capture")
            }
            Button(onClick = onClose) {
                Text("Close")
            }
        }
    }
}

private fun captureImage(
    imageCapture: ImageCapture,
    context: Context,
    onImageCaptured: (android.net.Uri) -> Unit  //callback that takes as input an Uri object. we passed this function from MainActivity.kt
) {

    val name = "CameraXImage_${System.currentTimeMillis()}.jpg"
    // set metadata for the image to be saved
    val contentValues = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, name)
        put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
        put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/CameraX-Image")
    }

    val outputOptions = ImageCapture.OutputFileOptions.Builder(
        context.contentResolver,    // interface for accessing and storing media in the device
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,   // external storage
        contentValues   //metadata that we set earlier
    ).build()

    imageCapture.takePicture(   // we use imageCapture object (that we've created and passed here, needed to shot the photo) and invoke takePicture function which captures a new image and saves to a file along with application specified metadata.
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {    // this is an anonymous object(it's useful to create singleton) implementing the ImageCapture.OnImageSavedCallback interface.
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) { // when picture is saved
                val savedUri = outputFileResults.savedUri
                if (savedUri != null) {
                    Log.d(TAG, "Image captured successfully: $savedUri")
                    onImageCaptured(savedUri)   // we finally execute this function that we passed from MainActivity.kt, then passed to CameraPreviewScreen() and then passed to captureImage()

                }
            }

            override fun onError(exception: ImageCaptureException) {
                Log.e(TAG, "Image capture failed: $exception")

            }
        }
    )
}
package org.app.create_meme.meme_gallery.presentation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import org.app.create_meme.meme_editor.data.LocalImageStore
import org.koin.compose.koinInject
import java.io.File

@Composable
actual fun rememberCameraImagePicker(onResult: (String?) -> Unit): () -> Unit {
    val context = LocalContext.current
    val localImageStore: LocalImageStore = koinInject()
    val onResultState = rememberUpdatedState(onResult)
    val pendingCapturePath = remember { mutableStateOf<String?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val path = pendingCapturePath.value
        pendingCapturePath.value = null
        onResultState.value(if (success && path != null) path else null)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (!granted) {
            onResultState.value(null)
            return@rememberLauncherForActivityResult
        }
        launchCameraCapture(
            context = context,
            localImageStore = localImageStore,
            pendingCapturePath = pendingCapturePath,
            takePictureLauncher = takePictureLauncher,
        )
    }

    return {
        when (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)) {
            PackageManager.PERMISSION_GRANTED -> launchCameraCapture(
                context = context,
                localImageStore = localImageStore,
                pendingCapturePath = pendingCapturePath,
                takePictureLauncher = takePictureLauncher,
            )
            else -> cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }
}

/** Writes camera output into app cache via FileProvider URI. */
private fun launchCameraCapture(
    context: Context,
    localImageStore: LocalImageStore,
    pendingCapturePath: MutableState<String?>,
    takePictureLauncher: ActivityResultLauncher<Uri>,
) {
    val capturePath = localImageStore.newTempImagePath()
    pendingCapturePath.value = capturePath
    val captureUri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        File(capturePath),
    )
    takePictureLauncher.launch(captureUri)
}

package org.app.create_meme.meme_gallery.presentation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import org.app.create_meme.meme_editor.data.LocalImageStore
import org.koin.compose.koinInject
import java.io.File

@Composable
actual fun rememberGalleryImagePicker(onResult: (String?) -> Unit): () -> Unit {
    val context = LocalContext.current
    val localImageStore: LocalImageStore = koinInject()
    val onResultState = rememberUpdatedState(onResult)

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri == null) {
            onResultState.value(null)
            return@rememberLauncherForActivityResult
        }
        // Copy into app cache so navigation, Coil, and cleanup use a stable local path.
        val destination = File(localImageStore.newTempImagePath())
        context.contentResolver.openInputStream(uri)?.use { input ->
            destination.outputStream().use { output -> input.copyTo(output) }
        } ?: run {
            onResultState.value(null)
            return@rememberLauncherForActivityResult
        }
        onResultState.value(destination.absolutePath)
    }

    return {
        launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
}

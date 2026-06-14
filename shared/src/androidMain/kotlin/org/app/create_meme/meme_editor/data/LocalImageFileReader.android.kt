package org.app.create_meme.meme_editor.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

actual class LocalImageFileReader(
    private val context: Context,
) {

    actual suspend fun readBytes(path: String): ByteArray = withContext(Dispatchers.IO) {
        if (path.startsWith("content://")) {
            context.contentResolver.openInputStream(Uri.parse(path))?.use { it.readBytes() }
                ?: error("Cannot read image at $path")
        } else {
            File(path).readBytes()
        }
    }
}

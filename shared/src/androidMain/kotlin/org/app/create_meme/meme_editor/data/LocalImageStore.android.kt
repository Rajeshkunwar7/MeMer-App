package org.app.create_meme.meme_editor.data

import android.content.Context
import java.io.File
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
actual class LocalImageStore(
    private val context: Context,
) {

    actual fun newTempImagePath(): String {
        return File(context.cacheDir, "picked_${Uuid.random()}.jpg").absolutePath
    }

    actual fun deleteIfOwned(path: String) {
        val file = File(path)
        val cacheDir = context.cacheDir
        if (file.exists() && file.canonicalPath.startsWith(cacheDir.canonicalPath)) {
            file.delete()
        }
    }
}

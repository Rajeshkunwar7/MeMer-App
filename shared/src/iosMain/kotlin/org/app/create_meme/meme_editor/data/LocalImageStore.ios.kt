package org.app.create_meme.meme_editor.data

import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
actual class LocalImageStore {

    private val cacheDirectory: String
        get() = NSSearchPathForDirectoriesInDomains(
            NSCachesDirectory,
            NSUserDomainMask,
            true,
        ).firstOrNull() as? String ?: error("Could not find cache directory")

    actual fun newTempImagePath(): String {
        return "$cacheDirectory/picked_${Uuid.random()}.jpg"
    }

    actual fun deleteIfOwned(path: String) {
        if (path.startsWith(cacheDirectory)) {
            NSFileManager.defaultManager.removeItemAtPath(path, error = null)
        }
    }
}

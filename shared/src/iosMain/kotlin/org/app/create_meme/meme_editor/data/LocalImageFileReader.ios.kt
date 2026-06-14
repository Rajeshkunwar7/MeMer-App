package org.app.create_meme.meme_editor.data

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import platform.Foundation.NSData
import platform.Foundation.dataWithContentsOfFile
import platform.posix.memcpy

@OptIn(ExperimentalForeignApi::class)
actual class LocalImageFileReader {

    actual suspend fun readBytes(path: String): ByteArray = withContext(Dispatchers.IO) {
        val data = NSData.dataWithContentsOfFile(path) ?: error("Cannot read image at $path")
        data.toByteArray()
    }

    private fun NSData.toByteArray(): ByteArray {
        val length = this.length.toInt()
        return ByteArray(length).also { bytes ->
            if (length > 0) {
                bytes.usePinned { pinned ->
                    memcpy(pinned.addressOf(0), this.bytes, this.length)
                }
            }
        }
    }
}

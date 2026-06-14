package org.app.create_meme.meme_editor.data

/**
 * Platform file reader used by [MemeImageResolver] at save/share time.
 */
expect class LocalImageFileReader {

    /** Reads bytes from a local file path or content URI. */
    suspend fun readBytes(path: String): ByteArray
}

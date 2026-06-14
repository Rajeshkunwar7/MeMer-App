package org.app.create_meme.meme_editor.data

/**
 * Manages temporary image files created when picking from gallery or camera.
 * Only files under the app cache should be deleted on editor exit.
 */
expect class LocalImageStore {

    /** Absolute path for a new temp image file in app cache. */
    fun newTempImagePath(): String

    /** Deletes a cache file if it belongs to this app; no-op for external URIs. */
    fun deleteIfOwned(path: String)
}

package org.app.create_meme.meme_editor.domain

interface SaveToStorageStrategy {
    fun getFilePath(fileName: String): String
}
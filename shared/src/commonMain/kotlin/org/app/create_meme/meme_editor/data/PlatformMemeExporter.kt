package org.app.create_meme.meme_editor.data

import androidx.compose.ui.unit.IntSize
import org.app.create_meme.meme_editor.domain.MemeExporter
import org.app.create_meme.meme_editor.domain.SaveToStorageStrategy
import org.app.create_meme.meme_editor.presentation.MemeText

expect class PlatformMemeExporter : MemeExporter {
    override suspend fun exportMeme(
        backgroundImageBytes: ByteArray,
        memeTexts: List<MemeText>,
        templateSize: IntSize,
        saveToStorageStrategy: SaveToStorageStrategy,
        fileName: String,
        isSaveToDevice: Boolean,
    ): Result<String>
}
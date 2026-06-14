package org.app.create_meme.meme_editor.domain

import androidx.compose.ui.unit.IntSize
import org.app.create_meme.meme_editor.presentation.MemeText
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface MemeExporter {

    suspend fun exportMeme(
        backgroundImageBytes: ByteArray,
        memeTexts: List<MemeText>,
        templateSize: IntSize,
        saveToStorageStrategy: SaveToStorageStrategy,
        fileName: String = "meme_${Uuid.random()}.jpg",
        isSaveToDevice: Boolean = false,
    ): Result<String>

}
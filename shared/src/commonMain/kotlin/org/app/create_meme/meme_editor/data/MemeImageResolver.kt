package org.app.create_meme.meme_editor.data

import org.app.create_meme.core.presentation.MemeImageSource
import org.jetbrains.compose.resources.getDrawableResourceBytes
import org.jetbrains.compose.resources.getSystemResourceEnvironment

/**
 * Resolves any [MemeImageSource] to raw bytes — called only when saving or sharing,
 * not during pick/navigation/display.
 */
class MemeImageResolver(
    private val localImageFileReader: LocalImageFileReader,
) {

    suspend fun resolveToBytes(source: MemeImageSource): ByteArray = when (source) {
        is MemeImageSource.Drawable -> getDrawableResourceBytes(
            environment = getSystemResourceEnvironment(),
            resource = source.resource,
        )
        is MemeImageSource.Gallery -> localImageFileReader.readBytes(source.localPath)
        is MemeImageSource.Camera -> localImageFileReader.readBytes(source.localPath)
    }
}

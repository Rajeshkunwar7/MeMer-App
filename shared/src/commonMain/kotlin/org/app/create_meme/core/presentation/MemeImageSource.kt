package org.app.create_meme.core.presentation

import org.jetbrains.compose.resources.DrawableResource

/**
 * Describes where a meme background image comes from.
 * Display and export branch on this type; bytes are resolved only at save/share time.
 */
sealed interface MemeImageSource {

    /** Built-in meme template from compose drawable resources. */
    data class Drawable(val resource: DrawableResource) : MemeImageSource

    /** Image picked from the device photo gallery (app-cache file path). */
    data class Gallery(val localPath: String) : MemeImageSource

    /** Image captured from the device camera (app-cache file path). */
    data class Camera(val localPath: String) : MemeImageSource
}

/** String constants used in navigation routes — [DrawableResource] is not serializable. */
object MemeImageSourceKind {
    const val DRAWABLE = "drawable"
    const val GALLERY = "gallery"
    const val CAMERA = "camera"
}

/** Local file path when the source stores an on-device image; null for drawables. */
fun MemeImageSource.localPathOrNull(): String? = when (this) {
    is MemeImageSource.Gallery -> localPath
    is MemeImageSource.Camera -> localPath
    else -> null
}

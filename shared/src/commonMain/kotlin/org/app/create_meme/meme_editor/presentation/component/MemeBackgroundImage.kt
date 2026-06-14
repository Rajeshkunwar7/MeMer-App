package org.app.create_meme.meme_editor.presentation.component

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import coil3.compose.AsyncImage
import org.app.create_meme.core.presentation.MemeImageSource
import org.jetbrains.compose.resources.painterResource

/**
 * Renders the meme background for any [MemeImageSource] type.
 * Shared layout modifiers (size, contentScale, onSizeChanged) stay identical so text
 * positioning works the same for templates, gallery, and camera images.
 */
@Composable
fun MemeBackgroundImage(
    imageSource: MemeImageSource,
    modifier: Modifier,
    contentScale: ContentScale,
    onSizeChanged: (IntSize) -> Unit,
) {
    val sizedModifier = modifier.onSizeChanged { onSizeChanged(it) }

    when (imageSource) {
        is MemeImageSource.Drawable -> Image(
            painter = painterResource(imageSource.resource),
            contentDescription = null,
            modifier = sizedModifier,
            contentScale = contentScale,
        )
        is MemeImageSource.Gallery -> AsyncImage(
            model = imageSource.localPath,
            contentDescription = null,
            modifier = sizedModifier,
            contentScale = contentScale,
        )
        is MemeImageSource.Camera -> AsyncImage(
            model = imageSource.localPath,
            contentDescription = null,
            modifier = sizedModifier,
            contentScale = contentScale,
        )
    }
}

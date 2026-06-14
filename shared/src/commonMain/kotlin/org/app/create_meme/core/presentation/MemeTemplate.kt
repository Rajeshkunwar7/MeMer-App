package org.app.create_meme.core.presentation

import creatememe.shared.generated.resources.Res
import creatememe.shared.generated.resources.allDrawableResources
import org.jetbrains.compose.resources.DrawableResource

/**
 * A meme editing session: an id plus any supported background [MemeImageSource].
 * Passed from gallery → navigation → editor → save/share.
 */
data class MemeTemplate(
    val id: String,
    val imageSource: MemeImageSource,
)

/** Preloaded bundled meme templates shown in the gallery grid. */
val memeTemplates: List<MemeTemplate> = Res.allDrawableResources
    .filterKeys { key -> key.startsWith("meme_template") }
    .map { (key, drawable) ->
        MemeTemplate(id = key, imageSource = MemeImageSource.Drawable(drawable))
    }
    .sortedBy { it.id }

/** Drawable resource for grid thumbnails — only valid for bundled templates. */
fun MemeTemplate.drawableOrNull(): DrawableResource? =
    (imageSource as? MemeImageSource.Drawable)?.resource

/** Converts an in-memory template to serializable navigation arguments. */
fun MemeTemplate.toEditorRoute(): Routes.MemeEditor = when (val source = imageSource) {
    is MemeImageSource.Drawable -> Routes.MemeEditor(
        id = id,
        sourceKind = MemeImageSourceKind.DRAWABLE,
        sourceRef = id,
    )
    is MemeImageSource.Gallery -> Routes.MemeEditor(
        id = id,
        sourceKind = MemeImageSourceKind.GALLERY,
        sourceRef = source.localPath,
    )
    is MemeImageSource.Camera -> Routes.MemeEditor(
        id = id,
        sourceKind = MemeImageSourceKind.CAMERA,
        sourceRef = source.localPath,
    )
}

/** Rebuilds [MemeTemplate] from navigation args when the editor screen opens. */
fun Routes.MemeEditor.toMemeTemplate(): MemeTemplate {
    val imageSource = when (sourceKind) {
        MemeImageSourceKind.DRAWABLE -> {
            val template = memeTemplates.firstOrNull { it.id == sourceRef }
                ?: error("Unknown drawable template: $sourceRef")
            template.imageSource
        }
        MemeImageSourceKind.GALLERY -> MemeImageSource.Gallery(sourceRef)
        MemeImageSourceKind.CAMERA -> MemeImageSource.Camera(sourceRef)
        else -> error("Unknown image source kind: $sourceKind")
    }
    return MemeTemplate(id = id, imageSource = imageSource)
}

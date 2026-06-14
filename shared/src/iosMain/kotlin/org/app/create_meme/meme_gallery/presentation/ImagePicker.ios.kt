@file:OptIn(ExperimentalForeignApi::class)

package org.app.create_meme.meme_gallery.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.uikit.LocalUIViewController
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCSignatureOverride
import org.app.create_meme.meme_editor.data.LocalImageStore
import platform.Foundation.NSItemProvider
import platform.PhotosUI.PHPickerConfiguration
import platform.PhotosUI.PHPickerFilter
import platform.PhotosUI.PHPickerResult
import platform.PhotosUI.PHPickerViewController
import platform.PhotosUI.PHPickerViewControllerDelegateProtocol
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIViewController
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

@Composable
actual fun rememberGalleryImagePicker(onResult: (String?) -> Unit): () -> Unit {
    val parentController = LocalUIViewController.current
    val onResultState = rememberUpdatedState(onResult)
    val localImageStore = remember { LocalImageStore() }

    return remember(parentController) {
        {
            GalleryPickerPresenter.show(
                parent = parentController,
                localImageStore = localImageStore,
                onResult = { onResultState.value(it) },
            )
        }
    }
}

/** Presents PHPicker and writes the chosen image to app cache. */
private object GalleryPickerPresenter {

    fun show(
        parent: UIViewController,
        localImageStore: LocalImageStore,
        onResult: (String?) -> Unit,
    ) {
        val configuration = PHPickerConfiguration().apply {
            filter = PHPickerFilter.imagesFilter
            selectionLimit = 1
        }
        val picker = PHPickerViewController(configuration)
        val delegate = PickerDelegate(localImageStore, onResult)
        picker.delegate = delegate
        // Retain delegate until picker finishes.
        delegate.retainPicker(picker)
        parent.presentViewController(picker, animated = true, completion = null)
    }
}

private class PickerDelegate(
    private val localImageStore: LocalImageStore,
    private val onResult: (String?) -> Unit,
) : NSObject(), PHPickerViewControllerDelegateProtocol {

    private var retainedPicker: PHPickerViewController? = null

    fun retainPicker(picker: PHPickerViewController) {
        retainedPicker = picker
    }

    @ObjCSignatureOverride
    override fun picker(
        picker: PHPickerViewController,
        didFinishPicking: List<*>,
    ) {
        picker.dismissViewControllerAnimated(true, completion = null)
        retainedPicker = null

        val result = didFinishPicking.firstOrNull() as? PHPickerResult
        val provider = result?.itemProvider as? NSItemProvider
        if (provider == null) {
            onResult(null)
            return
        }

        provider.loadObjectOfClass(UIImage) { image, _ ->
            dispatch_async(dispatch_get_main_queue()) {
                val uiImage = image as? UIImage
                if (uiImage == null) {
                    onResult(null)
                    return@dispatch_async
                }
                val jpegData = UIImageJPEGRepresentation(uiImage, 0.9)
                if (jpegData == null) {
                    onResult(null)
                    return@dispatch_async
                }
                val path = localImageStore.newTempImagePath()
                val saved = jpegData.writeToFile(path, atomically = true)
                onResult(if (saved) path else null)
            }
        }
    }
}

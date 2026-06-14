@file:OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)

package org.app.create_meme.meme_gallery.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.uikit.LocalUIViewController
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCSignatureOverride
import org.app.create_meme.meme_editor.data.LocalImageStore
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UIKit.UIViewController
import platform.darwin.NSObject

@Composable
actual fun rememberCameraImagePicker(onResult: (String?) -> Unit): () -> Unit {
    val parentController = LocalUIViewController.current
    val onResultState = rememberUpdatedState(onResult)
    val localImageStore = remember { LocalImageStore() }

    return remember(parentController) {
        {
            if (!UIImagePickerController.isSourceTypeAvailable(
                    UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
                )
            ) {
                onResultState.value(null)
                return@remember
            }

            CameraPickerPresenter.show(
                parent = parentController,
                localImageStore = localImageStore,
                onResult = { onResultState.value(it) },
            )
        }
    }
}

/** Presents UIImagePickerController in camera mode and saves capture to app cache. */
private object CameraPickerPresenter {

    fun show(
        parent: UIViewController,
        localImageStore: LocalImageStore,
        onResult: (String?) -> Unit,
    ) {
        val picker = UIImagePickerController().apply {
            sourceType = UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
            allowsEditing = false
        }
        val delegate = CameraPickerDelegate(localImageStore, onResult)
        picker.delegate = delegate
        delegate.retainPicker(picker)
        parent.presentViewController(picker, animated = true, completion = null)
    }
}

private class CameraPickerDelegate(
    private val localImageStore: LocalImageStore,
    private val onResult: (String?) -> Unit,
) : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {

    private var retainedPicker: UIImagePickerController? = null

    fun retainPicker(picker: UIImagePickerController) {
        retainedPicker = picker
    }

    @ObjCSignatureOverride
    override fun imagePickerController(
        picker: UIImagePickerController,
        didFinishPickingMediaWithInfo: Map<Any?, *>,
    ) {
        picker.dismissViewControllerAnimated(true, completion = null)
        retainedPicker = null

        val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage
        if (image == null) {
            onResult(null)
            return
        }
        val jpegData = UIImageJPEGRepresentation(image, 0.9) ?: run {
            onResult(null)
            return
        }
        val path = localImageStore.newTempImagePath()
        val saved = jpegData.writeToFile(path, atomically = true)
        onResult(if (saved) path else null)
    }

    @ObjCSignatureOverride
    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
        picker.dismissViewControllerAnimated(true, completion = null)
        retainedPicker = null
        onResult(null)
    }
}

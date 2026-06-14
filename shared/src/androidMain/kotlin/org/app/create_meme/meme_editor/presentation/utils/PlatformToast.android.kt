package org.app.create_meme.meme_editor.presentation.utils

import android.content.Context
import android.widget.Toast

actual class PlatformToast(
    private val context: Context,
) {
    actual fun showShortMessage(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}

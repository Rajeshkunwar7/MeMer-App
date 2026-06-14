package org.app.create_meme.meme_editor.presentation.utils

import androidx.compose.ui.unit.TextUnit

actual fun TextUnit.toPx(): Float {
    return this.value * UIScreen.mainScreen.scale.toFloat()
}
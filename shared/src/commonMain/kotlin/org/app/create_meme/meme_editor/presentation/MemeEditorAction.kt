package org.app.create_meme.meme_editor.presentation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize

sealed interface MemeEditorAction {
    data object OnGoBackClick : MemeEditorAction
    data object OnConfirmLeaveWithOutSaving : MemeEditorAction
    data object OnDismissLeaveWithOutSaving : MemeEditorAction

    /** ViewModel already holds [MemeTemplate]; no need to pass it from the UI layer. */
    data class OnSaveMemeClick(
        val isSaveToDevice: Boolean = false,
    ) : MemeEditorAction

    data object OnTapOutsideSelectedText : MemeEditorAction
    data object OnAddTextClick : MemeEditorAction
    data class OnSelectedMemeText(val id: String) : MemeEditorAction
    data class OnEditMemeText(val id: String) : MemeEditorAction
    data class OnMemeTextChange(val id: String, val text: String) : MemeEditorAction
    data class OnMemeTextColorChange(val id: String, val color: MemeTextColor) : MemeEditorAction
    data class OnMemeTextFontStyleToggle(val id: String, val toggle: MemeFontStyleToggle) : MemeEditorAction
    data class OnDeleteMemeTextClick(val id: String) : MemeEditorAction

    data class OnMemeTextTransformChange(
        val id: String,
        val offset: Offset,
        val rotation: Float,
        val scale: Float,
    ) : MemeEditorAction

    data class OnContainerSizeChange(val size: IntSize) : MemeEditorAction
}

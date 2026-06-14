package org.app.create_meme.meme_editor.presentation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.util.fastMap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.app.create_meme.core.presentation.MemeTemplate
import org.app.create_meme.meme_editor.data.MemeImageResolver
import org.app.create_meme.meme_editor.domain.MemeExporter
import org.app.create_meme.meme_editor.domain.SaveToStorageStrategy
import org.app.create_meme.meme_editor.presentation.utils.PlatformShareSheet
import org.app.create_meme.meme_editor.presentation.utils.PlatformToast
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class MemeEditorViewModel(
    private val memeTemplate: MemeTemplate,
    private val memeExporter: MemeExporter,
    private val memeImageResolver: MemeImageResolver,
    private val storageStrategy: SaveToStorageStrategy,
    private val shareSheet: PlatformShareSheet,
    private val platformToast: PlatformToast,
) : ViewModel() {

    companion object {
        private const val LEAVE_DIALOG_DISMISS_DELAY_MS = 300L
    }

    private val _state = MutableStateFlow(MemeEditorState())

    private var lastSavedMemeTexts: List<MemeText> = emptyList()
    private var isConfirmingLeave = false

    val state = _state
        .onStart {}
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = MemeEditorState()
        )

    fun onAction(action: MemeEditorAction) {
        when (action) {
            MemeEditorAction.OnAddTextClick -> addText()
            MemeEditorAction.OnConfirmLeaveWithOutSaving -> confirmLeave()
            is MemeEditorAction.OnContainerSizeChange -> updateContainerSize(action.size)
            is MemeEditorAction.OnDeleteMemeTextClick -> deleteMemeText(action.id)
            MemeEditorAction.OnDismissLeaveWithOutSaving -> dismissConfirmLeaveDialog()
            is MemeEditorAction.OnEditMemeText -> editMemeText(action.id)
            MemeEditorAction.OnGoBackClick -> attemptToGoBack()
            is MemeEditorAction.OnMemeTextChange -> updateMemeText(action.id, action.text)
            is MemeEditorAction.OnMemeTextColorChange -> updateMemeTextColor(action.id, action.color)
            is MemeEditorAction.OnMemeTextFontStyleToggle -> toggleMemeTextFontStyle(action.id, action.toggle)
            is MemeEditorAction.OnMemeTextTransformChange -> transformMemeText(
                id = action.id,
                offset = action.offset,
                rotation = action.rotation,
                scale = action.scale
            )
            is MemeEditorAction.OnSaveMemeClick -> saveMeme(isSaveToDevice = action.isSaveToDevice)
            is MemeEditorAction.OnSelectedMemeText -> selectMemeText(action.id)
            MemeEditorAction.OnTapOutsideSelectedText -> unSelectMemeText()
        }
    }

    private fun saveMeme(isSaveToDevice: Boolean) {
        viewModelScope.launch {
            // Resolve bytes only at save/share — not during pick or navigation.
            val backgroundBytes = runCatching {
                memeImageResolver.resolveToBytes(memeTemplate.imageSource)
            }.getOrElse { error ->
                if (isSaveToDevice) showMemeSaveFailedMessage() else error.printStackTrace()
                return@launch
            }

            memeExporter.exportMeme(
                backgroundImageBytes = backgroundBytes,
                memeTexts = state.value.memeTexts,
                templateSize = state.value.templateSize,
                saveToStorageStrategy = storageStrategy,
                isSaveToDevice = isSaveToDevice,
            ).onSuccess { savedPath ->
                if (isSaveToDevice) {
                    lastSavedMemeTexts = state.value.memeTexts
                    showMemeSavedToGalleryMessage()
                } else {
                    shareSheet.shareFile(savedPath)
                }
            }.onFailure {
                if (isSaveToDevice) {
                    showMemeSaveFailedMessage()
                } else {
                    it.printStackTrace()
                }
            }
        }
    }

    private fun showMemeSavedToGalleryMessage() {
        platformToast.showShortMessage("Meme saved to gallery")
    }

    private fun showMemeSaveFailedMessage() {
        platformToast.showShortMessage("Failed to save meme")
    }

    private fun dismissConfirmLeaveDialog() {
        _state.update {
            it.copy(
                isLeavingWithoutSaving = false
            )
        }
    }

    private fun confirmLeave() {
        isConfirmingLeave = true
        viewModelScope.launch {
            _state.update { it.copy(isLeavingWithoutSaving = false) }
            delay(LEAVE_DIALOG_DISMISS_DELAY_MS)
            _state.update { it.copy(hasLeftEditor = true) }
        }
    }

    private fun attemptToGoBack() {
        if (isConfirmingLeave) return

        if (state.value.memeTexts == lastSavedMemeTexts) {
            _state.update {
                it.copy(hasLeftEditor = true)
            }
        } else {
            _state.update {
                it.copy(isLeavingWithoutSaving = true)
            }
        }
    }

    private fun transformMemeText(
        id: String,
        offset: Offset,
        rotation: Float,
        scale: Float,
    ) {
        _state.update {
            val (width, height) = it.templateSize
            it.copy(
                memeTexts = it.memeTexts.fastMap { memeText ->
                    if (memeText.id == id) {
                        memeText.copy(
                            offsetRatioX = offset.x / width,
                            offsetRatioY = offset.y / height,
                            scale = scale,
                            rotation = rotation
                        )
                    } else memeText
                }
            )
        }
    }

    private fun unSelectMemeText() {
        _state.update {
            it.copy(textBoxInteractionState = TextBoxInteractionState.None)
        }
    }

    private fun addText() {
        val newId = Uuid.random().toString()

        val memeText = MemeText(
            id = newId,
            text = "TAP TO EDIT",
            offsetRatioX = 0.25f,
            offsetRatioY = 0.25f,
        )
        _state.update {
            it.copy(
                memeTexts = it.memeTexts + memeText,
                textBoxInteractionState = TextBoxInteractionState.Selected(newId)
            )
        }
    }

    private fun deleteMemeText(id: String) {
        _state.update {
            it.copy(
                memeTexts = it.memeTexts.filter { memeText ->
                    memeText.id != id
                }
            )
        }
    }

    private fun selectMemeText(id: String) {
        _state.update { it.copy(textBoxInteractionState = TextBoxInteractionState.Editing(id)) }
    }

    private fun updateMemeText(id: String, text: String) {
        _state.update {
            it.copy(
                memeTexts = it.memeTexts.map { memeText ->
                    if (memeText.id == id) {
                        memeText.copy(text = text)
                    } else memeText
                }
            )
        }
    }

    private fun updateMemeTextColor(id: String, color: MemeTextColor) {
        _state.update {
            it.copy(
                memeTexts = it.memeTexts.map { memeText ->
                    if (memeText.id == id) {
                        memeText.copy(textColor = color)
                    } else memeText
                }
            )
        }
    }

    private fun toggleMemeTextFontStyle(id: String, toggle: MemeFontStyleToggle) {
        _state.update {
            it.copy(
                memeTexts = it.memeTexts.map { memeText ->
                    if (memeText.id != id) return@map memeText

                    when (toggle) {
                        MemeFontStyleToggle.Bold -> {
                            val newBold = !memeText.isBold
                            memeText.copy(
                                isBold = newBold,
                                // Bold and Thin cannot both be active.
                                isThin = if (newBold) false else memeText.isThin,
                            )
                        }
                        MemeFontStyleToggle.Italic -> {
                            memeText.copy(isItalic = !memeText.isItalic)
                        }
                        MemeFontStyleToggle.Thin -> {
                            val newThin = !memeText.isThin
                            memeText.copy(
                                isThin = newThin,
                                isBold = if (newThin) false else memeText.isBold,
                            )
                        }
                    }
                }
            )
        }
    }

    private fun editMemeText(id: String) {
        _state.update { it.copy(textBoxInteractionState = TextBoxInteractionState.Editing(id)) }
    }

    private fun updateContainerSize(size: IntSize) {
        _state.update { it.copy(templateSize = size) }
    }
}

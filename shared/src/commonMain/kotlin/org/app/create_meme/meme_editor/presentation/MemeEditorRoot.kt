package org.app.create_meme.meme_editor.presentation

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.adaptive.currentWindowSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import creatememe.shared.generated.resources.Res
import creatememe.shared.generated.resources.cancel
import creatememe.shared.generated.resources.leave
import creatememe.shared.generated.resources.leave_editor_message
import creatememe.shared.generated.resources.leave_editor_title
import org.app.create_meme.core.presentation.MemeImageSource
import org.app.create_meme.core.presentation.MemeTemplate
import org.app.create_meme.core.presentation.localPathOrNull
import org.app.create_meme.meme_editor.data.LocalImageStore
import org.app.create_meme.meme_editor.presentation.component.EditorBottomBar
import org.app.create_meme.meme_editor.presentation.component.ConfirmationDialog
import org.app.create_meme.meme_editor.presentation.component.ConfirmationDialogConfig
import org.app.create_meme.meme_editor.presentation.component.DraggableContainer
import org.app.create_meme.meme_editor.presentation.component.MemeBackgroundImage
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun MemeEditorRoot(
    memeTemplate: MemeTemplate,
    onBackClick: () -> Unit,
    viewModel: MemeEditorViewModel = koinViewModel { parametersOf(memeTemplate) },
    localImageStore: LocalImageStore = koinInject(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.hasLeftEditor) {
        if (state.hasLeftEditor) {
            // Remove temp gallery/camera files from app cache when leaving the editor.
            memeTemplate.imageSource.localPathOrNull()?.let { path ->
                if (memeTemplate.imageSource is MemeImageSource.Gallery ||
                    memeTemplate.imageSource is MemeImageSource.Camera
                ) {
                    localImageStore.deleteIfOwned(path)
                }
            }
            onBackClick()
        }
    }

    MemeEditorScreen(
        memeTemplate = memeTemplate,
        state = state,
        onAction = viewModel::onAction,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MemeEditorScreen(
    memeTemplate: MemeTemplate,
    state: MemeEditorState,
    onAction: (MemeEditorAction) -> Unit,
) {
    BackHandler(enabled = !state.isLeavingWithoutSaving) {
        onAction(MemeEditorAction.OnGoBackClick)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().pointerInput(Unit) {
            detectTapGestures {
                onAction(MemeEditorAction.OnTapOutsideSelectedText)
            }
        },
        bottomBar = {
            val selectedTextId = when (val interaction = state.textBoxInteractionState) {
                is TextBoxInteractionState.Selected -> interaction.textBoxId
                is TextBoxInteractionState.Editing -> interaction.textBoxId
                TextBoxInteractionState.None -> null
            }
            val selectedMemeText = selectedTextId?.let { id ->
                state.memeTexts.find { it.id == id }
            }
            EditorBottomBar(
                selectedMemeText = selectedMemeText,
                onColorSelected = { color ->
                    selectedTextId?.let {
                        onAction(MemeEditorAction.OnMemeTextColorChange(it, color))
                    }
                },
                onFontStyleToggle = { toggle ->
                    selectedTextId?.let {
                        onAction(MemeEditorAction.OnMemeTextFontStyleToggle(it, toggle))
                    }
                },
                onSaveBtnClick = {
                    onAction(MemeEditorAction.OnSaveMemeClick(isSaveToDevice = true))
                },
                onAddTextBtnClick = {
                    onAction(MemeEditorAction.OnAddTextClick)
                },
                onShareBtnClick = {
                    onAction(MemeEditorAction.OnSaveMemeClick())
                },
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val windowSize = currentWindowSize()
            Box {
                // Same layout rules for drawable, gallery, camera, and URL backgrounds.
                MemeBackgroundImage(
                    imageSource = memeTemplate.imageSource,
                    modifier = Modifier.then(
                        if (windowSize.width > windowSize.height) {
                            Modifier.fillMaxHeight()
                        } else {
                            Modifier.fillMaxWidth()
                        }
                    ).fillMaxWidth(),
                    contentScale = if (windowSize.width > windowSize.height) {
                        ContentScale.FillHeight
                    } else {
                        ContentScale.FillWidth
                    },
                    onSizeChanged = { onAction(MemeEditorAction.OnContainerSizeChange(it)) },
                )
                DraggableContainer(
                    children = state.memeTexts,
                    textBoxInteractionState = state.textBoxInteractionState,
                    onChildTransformChanged = { id, offset, rotation, scale ->
                        onAction(
                            MemeEditorAction.OnMemeTextTransformChange(
                                id = id,
                                offset = offset,
                                rotation = rotation,
                                scale = scale
                            )
                        )
                    },
                    onChildClick = {
                        onAction(MemeEditorAction.OnSelectedMemeText(it))
                    },
                    onChildDoubleClick = {
                        onAction(MemeEditorAction.OnEditMemeText(it))
                    },
                    onChildTextChange = { id, text ->
                        onAction(MemeEditorAction.OnMemeTextChange(id, text))
                    },
                    onChildDeleteClick = {
                        onAction(MemeEditorAction.OnDeleteMemeTextClick(it))
                    },
                    modifier = Modifier.matchParentSize()
                )
            }

            IconButton(
                onClick = { onAction(MemeEditorAction.OnGoBackClick) },
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null
                )
            }
        }
    }

    if (state.isLeavingWithoutSaving) {
        ConfirmationDialog(
            confirmationDialogConfig = ConfirmationDialogConfig(
                title = stringResource(Res.string.leave_editor_title),
                message = stringResource(Res.string.leave_editor_message),
                confirmBtnText = stringResource(Res.string.leave),
                cancelBtnText = stringResource(Res.string.cancel),
            ),
            onConfirm = {
                onAction(MemeEditorAction.OnConfirmLeaveWithOutSaving)
            },
            onCancel = {
                onAction(MemeEditorAction.OnDismissLeaveWithOutSaving)
            },
        )
    }
}

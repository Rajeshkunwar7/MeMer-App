package org.app.create_meme.meme_editor.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.app.create_meme.meme_editor.presentation.MemeText
import org.app.create_meme.meme_editor.presentation.TextBoxInteractionState
import org.app.create_meme.core.theme.Fonts
import org.app.create_meme.meme_editor.presentation.resolveFontStyle
import org.app.create_meme.meme_editor.presentation.resolveFontWeight
import org.app.create_meme.meme_editor.presentation.resolveStrokeWidthDp
import org.app.create_meme.meme_editor.presentation.utils.rememberFillTextStyle
import org.app.create_meme.meme_editor.presentation.utils.rememberStrokeTextStyle


@Composable
fun MemeTextBox(
    memeText: MemeText,
    textBoxInteractionState: TextBoxInteractionState,
    maxWidth: Dp,
    maxHeight: Dp,
    onClick: () -> Unit,
    onDoubleClick: () -> Unit,
    onTextChange: (String) -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val memeTextFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(textBoxInteractionState) {
        if (textBoxInteractionState is TextBoxInteractionState.Editing) {
            memeTextFocusRequester.requestFocus()
            delay(100)
            keyboardController?.show()
        }
    }

    LaunchedEffect(textBoxInteractionState, memeText.id) {
        if (textBoxInteractionState !is TextBoxInteractionState.Selected) {
            focusManager.clearFocus()
        }
    }

    Box(modifier) {
        val isMemeTextSelected = (textBoxInteractionState is TextBoxInteractionState.Selected &&
                textBoxInteractionState.textBoxId == memeText.id) ||
                (textBoxInteractionState is TextBoxInteractionState.Editing &&
                        textBoxInteractionState.textBoxId == memeText.id)
        Box(modifier = Modifier.wrapContentSize()) {
            Box(
                modifier = Modifier
                    .sizeIn(maxWidth = maxWidth, maxHeight = maxHeight)
                    .border(
                        width = 2.dp,
                        color = if (isMemeTextSelected) {
                            Color.White
                        } else Color.Transparent,
                        shape = RoundedCornerShape(4.dp)
                    )
                    .background(
                        color = if (textBoxInteractionState is TextBoxInteractionState.Editing &&
                            textBoxInteractionState.textBoxId == memeText.id
                        ) {
                            Color.Black.copy(alpha = 0.15f)
                        } else Color.Transparent,
                        shape = RoundedCornerShape(4.dp)
                    )
                    .combinedClickable(
                        onClick = onClick,
                        onDoubleClick = onDoubleClick
                    )
            ) {
                // Thin uses sans-serif; default/bold stay on Impact (heavy by nature).
                val textFontFamily = if (memeText.isThin) {
                    FontFamily.SansSerif
                } else {
                    Fonts.Impact
                }
                // Stroke and fill share weight/style so the outline tracks the glyphs.
                val strokeTextStyle = rememberStrokeTextStyle(
                    strokeColor = memeText.textColor.toStrokeComposeColor(),
                    fontFamily = textFontFamily,
                    fontWeight = memeText.resolveFontWeight(),
                    fontStyle = memeText.resolveFontStyle(),
                    strokeWidth = memeText.resolveStrokeWidthDp(),
                )
                val fillTextStyle = rememberFillTextStyle(
                    fillColor = memeText.textColor.toComposeColor(),
                    fontFamily = textFontFamily,
                    fontWeight = memeText.resolveFontWeight(),
                    fontStyle = memeText.resolveFontStyle(),
                )
                val textPadding = 8.dp
                if (textBoxInteractionState is TextBoxInteractionState.Editing &&
                    textBoxInteractionState.textBoxId == memeText.id
                ) {
                    OutlinedImpactTextField(
                        text = memeText.text,
                        onTextChange = onTextChange,
                        strokeTextStyle = strokeTextStyle,
                        filledTextStyle = fillTextStyle,
                        maxWidth = maxWidth - (textPadding * 2),
                        maxHeight = maxHeight - (textPadding * 2),
                        modifier = Modifier
                            .focusRequester(memeTextFocusRequester)
                            .padding(textPadding)
                    )
                } else {
                    OutlinedImpactText(
                        text = memeText.text,
                        strokeTextStyle = strokeTextStyle,
                        fillTextStyle = fillTextStyle,
                        modifier = Modifier
                            .padding(textPadding)
                    )
                }
            }
            if (isMemeTextSelected) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 8.dp, y = (-8).dp)
                        .clip(CircleShape)
                        .background(Color(0xFFB3261E))
                        .clickable { onDeleteClick() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

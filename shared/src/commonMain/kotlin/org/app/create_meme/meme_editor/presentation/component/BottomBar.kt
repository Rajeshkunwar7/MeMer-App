package org.app.create_meme.meme_editor.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.app.create_meme.meme_editor.presentation.MemeFontStyleToggle
import org.app.create_meme.meme_editor.presentation.MemeText
import org.app.create_meme.meme_editor.presentation.MemeTextColor

@Composable
fun EditorBottomBar(
    selectedMemeText: MemeText?,
    onColorSelected: (MemeTextColor) -> Unit,
    onFontStyleToggle: (MemeFontStyleToggle) -> Unit,
    onSaveBtnClick: () -> Unit,
    onAddTextBtnClick: () -> Unit,
    onShareBtnClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (selectedMemeText != null) {
            TextFontStyleBar(
                isBold = selectedMemeText.isBold,
                isItalic = selectedMemeText.isItalic,
                isThin = selectedMemeText.isThin,
                onToggle = onFontStyleToggle,
            )
            TextColorPickerBar(
                selectedColor = selectedMemeText.textColor,
                onColorSelected = onColorSelected,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onSaveBtnClick,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    contentColor = Color.White,
                ),
            ) {
                Text(
                    text = "SAVE",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            OutlinedButton(
                onClick = onAddTextBtnClick,
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = "ADD TEXT",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Button(
                onClick = onShareBtnClick,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    contentColor = Color.Black,
                    containerColor = Color.White,
                ),
            ) {
                Text(
                    text = "SHARE",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

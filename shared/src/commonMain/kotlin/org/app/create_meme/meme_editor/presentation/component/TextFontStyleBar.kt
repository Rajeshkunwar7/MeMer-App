package org.app.create_meme.meme_editor.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.app.create_meme.meme_editor.presentation.MemeFontStyleToggle

/**
 * Font-style toggles shown above the color picker when a text box is selected.
 * Full labels (Bold / Italic / Thin) keep options clear for users.
 */
@Composable
fun TextFontStyleBar(
    isBold: Boolean,
    isItalic: Boolean,
    isThin: Boolean,
    onToggle: (MemeFontStyleToggle) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
    ) {
        FontStyleToggleChip(label = "Bold", isSelected = isBold) {
            onToggle(MemeFontStyleToggle.Bold)
        }
        FontStyleToggleChip(label = "Italic", isSelected = isItalic) {
            onToggle(MemeFontStyleToggle.Italic)
        }
        FontStyleToggleChip(label = "Thin", isSelected = isThin) {
            onToggle(MemeFontStyleToggle.Thin)
        }
    }
}

@Composable
private fun FontStyleToggleChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    OutlinedButton(
        onClick = onClick,
        colors = if (isSelected) {
            // primaryContainer is very bright in our dark theme — use primary/onPrimary instead.
            ButtonDefaults.outlinedButtonColors(
                containerColor = colorScheme.primary,
                contentColor = colorScheme.onPrimary,
            )
        } else {
            ButtonDefaults.outlinedButtonColors(
                containerColor = Color.Transparent,
                contentColor = colorScheme.onSurface,
            )
        },
    ) {
        Text(text = label)
    }
}

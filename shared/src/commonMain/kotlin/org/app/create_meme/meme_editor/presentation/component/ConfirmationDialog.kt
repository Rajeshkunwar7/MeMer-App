package org.app.create_meme.meme_editor.presentation.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color


data class ConfirmationDialogConfig(
    val title: String,
    val message: String,
    val confirmBtnText: String,
    val cancelBtnText: String,
    val confirmBtnColor: Color? = null,
)

@Composable
fun ConfirmationDialog(
    modifier: Modifier = Modifier,
    confirmationDialogConfig: ConfirmationDialogConfig,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmationDialogConfig.confirmBtnText,
                    color = confirmationDialogConfig.confirmBtnColor
                        ?: MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text(
                    text = confirmationDialogConfig.cancelBtnText,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        },
        text = {
            Text(
                text = confirmationDialogConfig.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface

            )
        },
        title = {
            Text(
                text = confirmationDialogConfig.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface

            )
        },
        modifier = modifier
    )

}
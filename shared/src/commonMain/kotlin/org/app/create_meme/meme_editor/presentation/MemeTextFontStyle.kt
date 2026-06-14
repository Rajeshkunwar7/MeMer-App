package org.app.create_meme.meme_editor.presentation

import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Identifies which font-style toggle the user tapped in the bottom toolbar. */
enum class MemeFontStyleToggle {
    Bold,
    Italic,
    Thin,
}

/**
 * Maps persisted [MemeText] flags to Compose [FontWeight].
 * Thin and Bold are mutually exclusive at the ViewModel layer.
 */
fun MemeText.resolveFontWeight(): FontWeight = when {
    isThin -> FontWeight.Light
    isBold -> FontWeight.Bold
    else -> FontWeight.Normal
}

/** Maps persisted italic flag to Compose [FontStyle]. */
fun MemeText.resolveFontStyle(): FontStyle =
    if (isItalic) FontStyle.Italic else FontStyle.Normal

/** Thinner outline for Thin; slightly heavier for Bold on top of Impact. */
fun MemeText.resolveStrokeWidthDp(): Dp = when {
    isThin -> 1.5.dp
    isBold -> 3.5.dp
    else -> 3.dp
}

/** Stroke width for bitmap export (matches [resolveStrokeWidthDp]). */
fun MemeText.resolveStrokeWidthDpForExport(): Float = when {
    isThin -> 1.5f
    isBold -> 3.5f
    else -> 3f
}

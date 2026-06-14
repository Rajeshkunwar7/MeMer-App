package org.app.create_meme.meme_editor.presentation

import androidx.compose.ui.graphics.Color

enum class MemeTextColor {
    White,
    Black,
    Blue,
    Green,
    Red,
    Purple,
    Pink,
    DarkGrey,
    Gold,
    Yellow;

    fun toComposeColor(): Color = when (this) {
        White -> Color(0xFFFFFFFF)
        Black -> Color(0xFF000000)
        Blue -> Color(0xFF2196F3)
        Green -> Color(0xFF4CAF50)
        Red -> Color(0xFFF44336)
        Purple -> Color(0xFF9C27B0)
        Pink -> Color(0xFFE91E63)
        DarkGrey -> Color(0xFF424242)
        Gold -> Color(0xFFFFD700)
        Yellow -> Color(0xFFFFEB3B)
    }

    fun toArgb(): Int = when (this) {
        White -> 0xFFFFFFFF.toInt()
        Black -> 0xFF000000.toInt()
        Blue -> 0xFF2196F3.toInt()
        Green -> 0xFF4CAF50.toInt()
        Red -> 0xFFF44336.toInt()
        Purple -> 0xFF9C27B0.toInt()
        Pink -> 0xFFE91E63.toInt()
        DarkGrey -> 0xFF424242.toInt()
        Gold -> 0xFFFFD700.toInt()
        Yellow -> 0xFFFFEB3B.toInt()
    }

    fun toStrokeComposeColor(): Color = when (this) {
        Black, DarkGrey -> Color.White
        White -> Color.Black
        Blue, Green, Red, Purple, Pink, Gold, Yellow -> Color.Black
    }

    fun toStrokeArgb(): Int = when (this) {
        Black, DarkGrey -> 0xFFFFFFFF.toInt()
        White -> 0xFF000000.toInt()
        Blue, Green, Red, Purple, Pink, Gold, Yellow -> 0xFF000000.toInt()
    }
}

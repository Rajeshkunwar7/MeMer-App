package org.app.create_meme.meme_editor.presentation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle

@Composable
fun OutlinedImpactText(
    text: String,
    strokeTextStyle: TextStyle,
    fillTextStyle: TextStyle,
    modifier: Modifier = Modifier,
) {

    Box(modifier){

        Text(text, style = strokeTextStyle)
        Text(text, style = fillTextStyle)

    }


}



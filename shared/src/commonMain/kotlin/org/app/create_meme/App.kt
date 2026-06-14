package org.app.create_meme

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.app.create_meme.core.presentation.NavigationRoot
import org.app.create_meme.core.theme.MemeCreatorTheme

@Composable
@Preview
fun App() {
    MemeCreatorTheme {
        NavigationRoot()
    }
}

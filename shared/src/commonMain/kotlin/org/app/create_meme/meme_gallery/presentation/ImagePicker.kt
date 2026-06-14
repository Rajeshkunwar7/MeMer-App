package org.app.create_meme.meme_gallery.presentation

import androidx.compose.runtime.Composable

@Composable
expect fun rememberGalleryImagePicker(onResult: (String?) -> Unit): () -> Unit

@Composable
expect fun rememberCameraImagePicker(onResult: (String?) -> Unit): () -> Unit

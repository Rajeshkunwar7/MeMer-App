package org.app.create_meme.core.presentation

import kotlinx.serialization.Serializable

sealed interface Routes {

    @Serializable
    data object Home : Routes

    @Serializable
    data object MemeGallery : Routes

    @Serializable
    data class MemeEditor(
        val id: String,
        val sourceKind: String,
        val sourceRef: String,
    ) : Routes

}

package org.app.create_meme.meme_gallery.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.app.create_meme.core.presentation.MemeTemplate
import org.app.create_meme.core.presentation.memeTemplates
import org.app.create_meme.meme_gallery.presentation.component.AvailableMemesHeader
import org.app.create_meme.meme_gallery.presentation.component.MemeTemplateCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemeGalleryScreen(
    onBackClick: () -> Unit,
    onMemeTemplateSelected: (MemeTemplate) -> Unit,
) {
    Scaffold { innerPadding ->
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Adaptive(150.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalItemSpacing = 16.dp,
            contentPadding = PaddingValues(
                start = innerPadding.calculateLeftPadding(LayoutDirection.Ltr) + 24.dp,
                end = innerPadding.calculateRightPadding(LayoutDirection.Ltr) + 24.dp,
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
            ),
        ) {
            item(span = StaggeredGridItemSpan.FullLine) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                        )
                    }
                }
            }
            item(span = StaggeredGridItemSpan.FullLine) {
                AvailableMemesHeader()
            }
            items(
                items = memeTemplates,
                key = { it.id },
            ) { memeTemplate ->
                MemeTemplateCard(
                    memeTemplate = memeTemplate,
                    onClick = { onMemeTemplateSelected(memeTemplate) },
                )
            }
        }
    }
}

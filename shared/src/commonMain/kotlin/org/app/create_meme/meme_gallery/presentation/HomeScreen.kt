package org.app.create_meme.meme_gallery.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import creatememe.shared.generated.resources.Res
import creatememe.shared.generated.resources.app_name
import creatememe.shared.generated.resources.create_your_funny_meme
import creatememe.shared.generated.resources.pick_from_gallery
import creatememe.shared.generated.resources.take_from_camera
import org.app.create_meme.core.presentation.MemeImageSource
import org.app.create_meme.core.presentation.MemeTemplate
import org.app.create_meme.core.presentation.memeTemplates
import org.app.create_meme.meme_gallery.presentation.component.AvailableMemesHeader
import org.app.create_meme.meme_gallery.presentation.component.MemeTemplateCard
import org.jetbrains.compose.resources.stringResource
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

private const val HOME_MEME_PREVIEW_COUNT = 12

@OptIn(ExperimentalMaterial3Api::class, ExperimentalUuidApi::class)
@Composable
fun HomeScreen(
    onMemeTemplateSelected: (MemeTemplate) -> Unit,
    onBrowseMemesClick: () -> Unit,
) {
    val launchGalleryPicker = rememberGalleryImagePicker { localPath ->
        if (localPath != null) {
            onMemeTemplateSelected(
                MemeTemplate(
                    id = Uuid.random().toString(),
                    imageSource = MemeImageSource.Gallery(localPath),
                )
            )
        }
    }

    val launchCameraPicker = rememberCameraImagePicker { localPath ->
        if (localPath != null) {
            onMemeTemplateSelected(
                MemeTemplate(
                    id = Uuid.random().toString(),
                    imageSource = MemeImageSource.Camera(localPath),
                )
            )
        }
    }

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
                HomeHero()
            }
            item(span = StaggeredGridItemSpan.FullLine) {
                CreateMemeActionsRow(
                    onCameraClick = launchCameraPicker,
                    onGalleryClick = launchGalleryPicker,
                )
            }
            item(span = StaggeredGridItemSpan.FullLine) {
                AvailableMemesHeader(onViewAllClick = onBrowseMemesClick)
            }
            items(
                items = memeTemplates.take(HOME_MEME_PREVIEW_COUNT),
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

@Composable
private fun HomeHero(modifier: Modifier = Modifier) {
    val headline = stringResource(Res.string.create_your_funny_meme)
    val words = headline.split(" ")
    val wordColors = listOf(
        Color(0xFF2196F3),
        Color(0xFF4CAF50),
        Color(0xFFFFD700),
    )
    val fallbackColor = MaterialTheme.colorScheme.onSurface
    val coloredHeadline = buildAnnotatedString {
        words.forEachIndexed { index, word ->
            withStyle(SpanStyle(color = wordColors.getOrElse(index) { fallbackColor })) {
                append(word)
            }
            if (index < words.lastIndex) {
                append(" ")
            }
        }
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 32.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.app_name),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
            ),
            color = Color.White,
            textAlign = TextAlign.Center,
            fontSize = 36.sp,
            lineHeight = 42.sp,
            fontStyle = FontStyle.Italic,
        )
        Text(
            text = coloredHeadline,
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 28.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun CreateMemeActionsRow(
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CreateMemeActionButton(
            onClick = onCameraClick,
            icon = Icons.Filled.PhotoCamera,
            label = stringResource(Res.string.take_from_camera),
            modifier = Modifier.weight(1f),
        )
        CreateMemeActionButton(
            onClick = onGalleryClick,
            icon = Icons.Filled.AddPhotoAlternate,
            label = stringResource(Res.string.pick_from_gallery),
            iconScale = 1.15f,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun CreateMemeActionButton(
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    iconScale: Float = 1f,
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 16.dp),
        ) {
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    modifier = Modifier
                        .size(34.dp)
                        .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        },
                    contentDescription = label,
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .heightIn(min = 30.dp),
            )
        }
    }
}

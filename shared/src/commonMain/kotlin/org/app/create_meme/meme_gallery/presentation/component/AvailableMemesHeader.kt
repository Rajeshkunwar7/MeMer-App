package org.app.create_meme.meme_gallery.presentation.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import creatememe.shared.generated.resources.Res
import creatememe.shared.generated.resources.available_memes
import creatememe.shared.generated.resources.choose_template_desc
import creatememe.shared.generated.resources.view_all
import org.jetbrains.compose.resources.stringResource

@Composable
fun AvailableMemesHeader(
    modifier: Modifier = Modifier,
    onViewAllClick: (() -> Unit)? = null,
) {
    var descriptionVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        descriptionVisible = true
    }
    val infiniteTransition = rememberInfiniteTransition()
    val descriptionAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.available_memes),
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 28.sp),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            if (onViewAllClick != null) {
                TextButton(onClick = onViewAllClick) {
                    Text(text = stringResource(Res.string.view_all))
                }
            }
        }
        AnimatedVisibility(
            visible = descriptionVisible,
            enter = fadeIn(animationSpec = tween(durationMillis = 600)) +
                slideInVertically(
                    animationSpec = tween(durationMillis = 600),
                    initialOffsetY = { it / 3 },
                ),
        ) {
            Text(
                text = stringResource(Res.string.choose_template_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary.copy(alpha = descriptionAlpha),
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

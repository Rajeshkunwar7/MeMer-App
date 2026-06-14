package org.app.create_meme.core.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import org.app.create_meme.meme_editor.presentation.MemeEditorRoot
import org.app.create_meme.meme_gallery.presentation.HomeScreen
import org.app.create_meme.meme_gallery.presentation.MemeGalleryScreen

@Composable
fun NavigationRoot() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.Home
    ) {
        composable<Routes.Home> {
            HomeScreen(
                onMemeTemplateSelected = { memeTemplate ->
                    navController.navigate(memeTemplate.toEditorRoute())
                },
                onBrowseMemesClick = {
                    navController.navigate(Routes.MemeGallery)
                },
            )
        }

        composable<Routes.MemeGallery> {
            MemeGalleryScreen(
                onBackClick = { navController.navigateUp() },
                onMemeTemplateSelected = { memeTemplate ->
                    navController.navigate(memeTemplate.toEditorRoute())
                },
            )
        }

        composable<Routes.MemeEditor> {
            val route = it.toRoute<Routes.MemeEditor>()
            val memeTemplate = remember(route.id, route.sourceKind, route.sourceRef) {
                route.toMemeTemplate()
            }
            MemeEditorRoot(
                memeTemplate = memeTemplate,
                onBackClick = { navController.navigateUp() },
            )
        }
    }
}

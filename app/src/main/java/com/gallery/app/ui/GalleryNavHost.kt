package com.gallery.app.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gallery.app.viewmodel.GalleryViewModel

sealed class Screen(val route: String) {
    object Gallery : Screen("gallery")
    object Detail : Screen("detail/{mediaId}") {
        fun createRoute(mediaId: Long) = "detail/$mediaId"
    }
    object Albums : Screen("albums")
}

@Composable
fun GalleryNavHost(viewModel: GalleryViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Gallery.route,
    ) {
        composable(Screen.Gallery.route) {
            GalleryScreen(
                viewModel = viewModel,
                onMediaClick = { mediaItem ->
                    navController.navigate(Screen.Detail.createRoute(mediaItem.id))
                },
                onAlbumsClick = {
                    navController.navigate(Screen.Albums.route)
                }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("mediaId") { type = NavType.LongType })
        ) { backStackEntry ->
            val mediaId = backStackEntry.arguments?.getLong("mediaId") ?: return@composable
            val mediaItem = viewModel.getItemById(mediaId) ?: return@composable
            MediaDetailScreen(
                mediaItem = mediaItem,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Albums.route) {
            AlbumsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

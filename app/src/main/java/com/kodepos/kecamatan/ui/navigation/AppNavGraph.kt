package com.kodepos.kecamatan.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.kodepos.kecamatan.AppContainer
import com.kodepos.kecamatan.ui.screen.about.AboutScreen
import com.kodepos.kecamatan.ui.screen.address.AddressFormatScreen
import com.kodepos.kecamatan.ui.screen.detail.DetailScreen
import com.kodepos.kecamatan.ui.screen.favorite.FavoriteScreen
import com.kodepos.kecamatan.ui.screen.history.HistoryScreen
import com.kodepos.kecamatan.ui.screen.home.HomeScreen
import com.kodepos.kecamatan.ui.screen.result.ResultScreen
import com.kodepos.kecamatan.ui.screen.splash.SplashScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    container: AppContainer
) {
    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) {
            SplashScreen(onDone = {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }
        composable(Screen.Home.route) {
            HomeScreen(
                container = container,
                onSearch = { navController.navigate(Screen.Result.createRoute(it)) },
                onOpenDetail = { navController.navigate(Screen.Detail.createRoute(it)) },
                onFavorite = { navController.navigate(Screen.Favorite.route) },
                onHistory = { navController.navigate(Screen.History.route) },
                onAddress = { navController.navigate(Screen.Address.createRoute()) },
                onAbout = { navController.navigate(Screen.About.route) }
            )
        }
        composable(
            route = Screen.Result.route,
            arguments = listOf(navArgument("query") { type = NavType.StringType })
        ) {
            val query = Uri.decode(it.arguments?.getString("query").orEmpty())
            ResultScreen(
                initialQuery = query,
                container = container,
                onBack = navController::popBackStack,
                onOpenDetail = { id -> navController.navigate(Screen.Detail.createRoute(id)) }
            )
        }
        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) {
            DetailScreen(
                id = it.arguments?.getInt("id") ?: -1,
                container = container,
                onBack = navController::popBackStack,
                onOpenDetail = { id -> navController.navigate(Screen.Detail.createRoute(id)) },
                onAddress = { id -> navController.navigate(Screen.Address.createRoute(id)) }
            )
        }
        composable(
            route = Screen.Address.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) {
            AddressFormatScreen(
                id = it.arguments?.getString("id")?.toIntOrNull(),
                container = container,
                onBack = navController::popBackStack
            )
        }
        composable(Screen.Favorite.route) {
            FavoriteScreen(
                container = container,
                onBack = navController::popBackStack,
                onOpenDetail = { id -> navController.navigate(Screen.Detail.createRoute(id)) }
            )
        }
        composable(Screen.History.route) {
            HistoryScreen(
                container = container,
                onBack = navController::popBackStack,
                onSearch = { query -> navController.navigate(Screen.Result.createRoute(query)) }
            )
        }
        composable(Screen.About.route) {
            AboutScreen(onBack = navController::popBackStack)
        }
    }
}

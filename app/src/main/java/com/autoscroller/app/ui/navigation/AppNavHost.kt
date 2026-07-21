package com.autoscroller.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.autoscroller.app.ui.screens.home.HomeScreen
import com.autoscroller.app.ui.screens.developer.DeveloperScreen

/**
 * Application navigation graph.
 *
 * All screen destinations are registered here. The graph starts at [NavRoutes.Home].
 * Additional screens (Settings, AppRegistry, Stats, Developer) will be added
 * in subsequent phases.
 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.Home.route,
        modifier = modifier
    ) {
        composable(NavRoutes.Home.route) {
            HomeScreen(
                onNavigateToDeveloper = { navController.navigate(NavRoutes.Developer.route) }
            )
        }

        composable(NavRoutes.Developer.route) {
            DeveloperScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Phase 2: composable(NavRoutes.AppRegistry.route) { AppRegistryScreen(...) }
        // Phase 5: composable(NavRoutes.Settings.route) { SettingsScreen(...) }
    }
}

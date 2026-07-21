package com.autoscroller.app.ui.navigation

/**
 * Type-safe navigation route definitions.
 *
 * Each route is a singleton object with a unique string identifier.
 * New screens are added by creating new objects here and registering
 * them in [AppNavHost].
 */
sealed class NavRoutes(val route: String) {
    data object Home : NavRoutes("home")

    // Phase 2+
    // data object AppRegistry : NavRoutes("app_registry")
    // data object AppProfileEdit : NavRoutes("app_profile_edit/{packageName}")

    // Phase 5
    // data object Settings : NavRoutes("settings")
    // data object Stats : NavRoutes("stats")
    
    data object Developer : NavRoutes("developer")
}

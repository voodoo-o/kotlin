package com.example.alistwithdetails.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.alistwithdetails.ui.profile.EditProfileScreen
import com.example.alistwithdetails.ui.profile.ProfileScreen
import com.example.alistwithdetails.ui.screens.FavoritesScreen
import com.example.alistwithdetails.ui.screens.RepoDetailsScreen
import com.example.alistwithdetails.ui.screens.ReposListScreen
import com.example.alistwithdetails.ui.screens.SettingsScreen

sealed class Screen(val route: String) {
    object ReposList : Screen("repos_list")
    object Favorites : Screen("favorites")
    object Profile : Screen("profile")
    object EditProfile : Screen("edit_profile")
    object Settings : Screen("settings")
    object RepoDetails : Screen("repo_details/{owner}/{repoName}") {
        fun withArgs(owner: String, repoName: String): String {
            return "repo_details/$owner/$repoName"
        }
    }
}

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun AppNavigation(navController: NavHostController, innerPadding: PaddingValues) {
    NavHost(navController, startDestination = Screen.ReposList.route, modifier = Modifier.padding(innerPadding)) {
        composable(Screen.ReposList.route) { ReposListScreen(navController) }
        composable(Screen.Favorites.route) { FavoritesScreen(navController) }
        composable(Screen.Settings.route) { SettingsScreen(navController) }
        composable(Screen.RepoDetails.route) { RepoDetailsScreen(navController) }
        composable(Screen.Profile.route) { ProfileScreen(navController) }
        composable(Screen.EditProfile.route) { EditProfileScreen(navController) }
    }
}

@Composable
fun BottomNavigationBar(
    navController: NavController
) {
    val items = listOf(
        BottomNavItem("Repositories", Icons.Default.List, Screen.ReposList.route),
        BottomNavItem("Favorites", Icons.Default.Star, Screen.Favorites.route),
        BottomNavItem("Profile", Icons.Default.Person, Screen.Profile.route)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    // Show bottom bar on the main 3 screens
    val shouldShowBottomBar = items.any { it.route == currentDestination?.route }

    if (shouldShowBottomBar) {
        NavigationBar {
            items.forEach { item ->
                val isSelected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                NavigationBarItem(
                    icon = { Icon(item.icon, contentDescription = item.label) },
                    label = { Text(item.label) },
                    selected = isSelected,
                    onClick = {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    }
}

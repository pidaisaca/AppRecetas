package com.example.recetas.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.recetas.RecetasApplication
import com.example.recetas.ui.screens.FavoritesListScreen
import com.example.recetas.ui.screens.HomeScreen
import com.example.recetas.ui.screens.LoginScreen
import com.example.recetas.ui.screens.RecipeScreen
import com.example.recetas.ui.screens.SearchScreen
import com.example.recetas.ui.screens.UserProfileScreen
import com.example.recetas.ui.viewmodel.RecipeViewModel
import com.example.recetas.ui.viewmodel.RecipeViewModelFactory

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val application = context.applicationContext as RecetasApplication
    val viewModel: RecipeViewModel = viewModel(
        factory = RecipeViewModelFactory(application.container.recipeRepository)
    )

    val navController = rememberNavController()
    val bottomNavItems = listOf(
        Screen.Home,
        Screen.Search,
        Screen.Favorites,
        Screen.Profile,
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = bottomNavItems.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = stringResource(screen.titleResId)) },
                            label = { Text(stringResource(screen.titleResId)) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(navController = navController, viewModel = viewModel)
            }
            composable(Screen.Home.route) {
                HomeScreen(navController = navController, viewModel = viewModel)
            }
            composable(Screen.Search.route) {
                SearchScreen(navController = navController, viewModel = viewModel)
            }
            composable(Screen.Catalog.route) {
                FavoritesListScreen(navController = navController, viewModel = viewModel)
            }
            composable(Screen.Favorites.route) {
                FavoritesListScreen(navController = navController, viewModel = viewModel)
            }
            composable(
                route = Screen.RecipeDetail.route,
                arguments = listOf(
                    navArgument("recipeId") {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) { backStackEntry ->
                val recipeId = backStackEntry.arguments?.getInt("recipeId")
                RecipeScreen(navController = navController, recipeId = recipeId, viewModel = viewModel)
            }
            composable(Screen.Profile.route) {
                UserProfileScreen(navController = navController, viewModel = viewModel)
            }
        }
    }
}

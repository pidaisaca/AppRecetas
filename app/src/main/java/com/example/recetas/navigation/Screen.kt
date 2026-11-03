package com.example.recetas.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.recetas.R

sealed class Screen(
    val route: String,
    @StringRes val titleResId: Int,
    val icon: ImageVector,
) {
    object Login : Screen(
        route = "login",
        titleResId = R.string.nav_login,
        icon = Icons.Default.Lock,
    )

    object Home : Screen(
        route = "home",
        titleResId = R.string.nav_home,
        icon = Icons.Default.Home,
    )

    object Search : Screen(
        route = "search",
        titleResId = R.string.nav_search,
        icon = Icons.Default.Search,
    )

    object Catalog : Screen(
        route = "catalog",
        titleResId = R.string.nav_catalog,
        icon = Icons.AutoMirrored.Filled.List,
    )

    object Favorites : Screen(
        route = "favorites",
        titleResId = R.string.nav_favorites,
        icon = Icons.Default.Favorite,
    )

    object RecipeDetail : Screen(
        route = "recipe/{recipeId}",
        titleResId = R.string.nav_recipe,
        icon = Icons.Default.Restaurant,
    ) {
        fun createRoute(recipeId: Int) = "recipe/$recipeId"
    }

    object Profile : Screen(
        route = "profile",
        titleResId = R.string.nav_profile,
        icon = Icons.Default.Person,
    )
}

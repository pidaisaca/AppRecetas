package com.example.recetas.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.recetas.navigation.Screen
import com.example.recetas.ui.components.RecipeCard
import com.example.recetas.ui.viewmodel.RecipeViewModel

@Composable
fun HomeScreen(navController: NavController, viewModel: RecipeViewModel) {
    val recipes by viewModel.recipes.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedCatId by viewModel.selectedCategoryId.collectAsState()
    val user by viewModel.currentUser.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = if (user != null) "¡Hola, ${user?.name}!" else "¡Bienvenido a Recetas!",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = if (user != null) "Explora todas tus recetas disponibles" else "Modo Invitado - Explora recetas gratuitas",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Categorías en carrusel horizontal
        LazyRow(
            contentPadding = PaddingValues(end = 16.dp)
        ) {
            items(categories) { category ->
                val isSelected = selectedCatId == category.id
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectCategory(category.id) },
                    label = { Text(category.name) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (user == null) {
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "🔒 Inicia sesión para desbloquear recetas exclusivas",
                        style = MaterialTheme.typography.labelLarge
                    )
                    TextButton(
                        onClick = { navController.navigate(Screen.Login.route) }
                    ) {
                        Text(text = "Iniciar Sesión / Registrarse")
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(recipes) { recipe ->
                RecipeCard(
                    recipe = recipe,
                    isFavorite = viewModel.isFavorite(recipe.id),
                    isLoggedIn = user != null,
                    onClick = {
                        if (!recipe.isGuestAllowed && user == null) {
                            navController.navigate(Screen.Login.route)
                        } else {
                            navController.navigate(Screen.RecipeDetail.createRoute(recipe.id))
                        }
                    },
                    onFavoriteClick = { viewModel.toggleFavorite(recipe.id) }
                )
            }
        }
    }
}

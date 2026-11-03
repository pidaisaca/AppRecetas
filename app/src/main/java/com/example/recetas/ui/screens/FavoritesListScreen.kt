package com.example.recetas.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.recetas.navigation.Screen
import com.example.recetas.ui.components.RecipeCard
import com.example.recetas.ui.viewmodel.RecipeViewModel

@Composable
fun FavoritesListScreen(navController: NavController, viewModel: RecipeViewModel) {
    val user by viewModel.currentUser.collectAsState()
    val favorites by viewModel.favoriteRecipes.collectAsState()

    if (user == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🔒 Inicia Sesión",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Para guardar y ver tus recetas favoritas debes haber iniciado sesión.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { navController.navigate(Screen.Login.route) }
                    ) {
                        Text(text = "Ir a Iniciar Sesión")
                    }
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Mis Recetas Favoritas",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (favorites.isEmpty()) {
                Text(
                    text = "Aún no has añadido ninguna receta a favoritos.",
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(favorites) { recipe ->
                        RecipeCard(
                            recipe = recipe,
                            isFavorite = true,
                            isLoggedIn = true,
                            onClick = { navController.navigate(Screen.RecipeDetail.createRoute(recipe.id)) },
                            onFavoriteClick = { viewModel.toggleFavorite(recipe.id) }
                        )
                    }
                }
            }
        }
    }
}

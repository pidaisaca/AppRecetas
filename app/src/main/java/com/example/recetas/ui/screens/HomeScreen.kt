package com.example.recetas.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.recetas.R
import com.example.recetas.navigation.Screen
import com.example.recetas.ui.components.HeroRecipeCard
import com.example.recetas.ui.components.HorizontalRecipeCard
import com.example.recetas.ui.themes.PeachAvatar
import com.example.recetas.ui.themes.PeachAvatarText
import com.example.recetas.ui.viewmodel.RecipeViewModel

@Composable
fun HomeScreen(navController: NavController, viewModel: RecipeViewModel) {
    val recipes by viewModel.recipes.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedCatId by viewModel.selectedCategoryId.collectAsState()
    val user by viewModel.currentUser.collectAsState()

    val heroRecipe = recipes.firstOrNull { it.isChoiceOfWeek } ?: recipes.firstOrNull()
    val nightRecipes = recipes.filter { it.id != heroRecipe?.id }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        // 1. Encabezado de Saludo & Avatar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (user != null) "Buenos días, ${user?.name}" else "Buenos días, Invitado",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "¿Qué cocinamos hoy?",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                // Avatar con Iniciales o G (Guest)
                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable {
                            if (user != null) {
                                navController.navigate(Screen.Profile.route)
                            } else {
                                navController.navigate(Screen.Login.route)
                            }
                        },
                    color = if (user != null) PeachAvatar else MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (user != null) user!!.name.take(2).uppercase() else "G",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (user != null) PeachAvatarText else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // 2. Barra de Búsqueda tipo Píldora
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .clickable { navController.navigate(Screen.Search.route) },
                color = Color.White,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Buscar",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "¿Qué quieres cocinar?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Aviso Modo Invitado si corresponde
        if (user == null) {
            item {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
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
        }

        // 3. Tarjeta Hero ("Elección de la Semana")
        if (heroRecipe != null) {
            item {
                HeroRecipeCard(
                    recipe = heroRecipe,
                    isFavorite = viewModel.isFavorite(heroRecipe.id),
                    isLoggedIn = user != null,
                    onClick = {
                        if (!heroRecipe.isGuestAllowed && user == null) {
                            navController.navigate(Screen.Login.route)
                        } else {
                            navController.navigate(Screen.RecipeDetail.createRoute(heroRecipe.id))
                        }
                    },
                    onFavoriteClick = { viewModel.toggleFavorite(heroRecipe.id) }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // 4. Sección "Explora por antojo" (Carrusel de Categorías con Imágenes Redondas)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Explora por antojo",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(onClick = { navController.navigate(Screen.Search.route) }) {
                    Text(
                        text = "Ver todas",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(categories) { category ->
                    val isSelected = selectedCatId == category.id
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { viewModel.selectCategory(category.id) }
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.White,
                            shadowElevation = 2.dp
                        ) {
                            Image(
                                painter = painterResource(id = category.imageResId ?: R.drawable.cat_rapidas),
                                contentDescription = category.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp)
                                    .clip(CircleShape)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = category.name,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // 5. Sección "Para esta noche" (Listado de Recetas Horizontales)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Para esta noche",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(onClick = { navController.navigate(Screen.Search.route) }) {
                    Text(
                        text = "Ver más",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        items(nightRecipes) { recipe ->
            HorizontalRecipeCard(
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
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

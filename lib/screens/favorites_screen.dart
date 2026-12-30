import 'package:material_ui/material_ui.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../models/recipe.dart';
import '../providers/auth_provider.dart';
import '../providers/recipe_provider.dart';
import '../widgets/horizontal_recipe_card.dart';
import '../widgets/state_feedback_widgets.dart';

/// Listado de recetas favoritas persistidas por usuario en `shared_preferences`.
/// Equivalente en Kotlin/Compose: `FavoritesListScreen.kt`.
class FavoritesScreen extends StatelessWidget {
  const FavoritesScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final auth = context.watch<AuthProvider>();
    final recipeProvider = context.watch<RecipeProvider>();

    if (!auth.isLoggedIn) {
      return Scaffold(
        body: SafeArea(
          child: EmptyStateView(
            icon: Icons.lock_outline_rounded,
            title: 'Inicia sesión para ver favoritos',
            subtitle:
                'Guarda tus recetas preferidas y accede a ellas desde cualquier dispositivo.',
            action: FilledButton.icon(
              onPressed: () => context.push('/login'),
              icon: const Icon(Icons.login_rounded),
              label: const Text('Ir a iniciar sesión'),
            ),
          ),
        ),
      );
    }

    final favoriteIds = auth.favoriteIds;

    return Scaffold(
      body: SafeArea(
        child: Center(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 1120),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Padding(
                  padding: const EdgeInsets.fromLTRB(16, 16, 16, 12),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        'Mis recetas favoritas',
                        style: Theme.of(context).textTheme.headlineMedium,
                      ),
                      const SizedBox(height: 4),
                      Text(
                        '${favoriteIds.length} receta(s) guardada(s)',
                        style: Theme.of(context).textTheme.bodyMedium,
                      ),
                    ],
                  ),
                ),
                Expanded(
                  child: favoriteIds.isEmpty
                      ? EmptyStateView(
                          icon: Icons.favorite_border_rounded,
                          title: 'Aún no tienes favoritos',
                          subtitle:
                              'Pulsa el corazón en cualquier receta para guardarla aquí.',
                          action: OutlinedButton(
                            onPressed: () => context.go('/home'),
                            child: const Text('Explorar recetas'),
                          ),
                        )
                      : FutureBuilder<List<Recipe>>(
                          future: recipeProvider
                              .resolveFavoriteRecipes(favoriteIds),
                          builder: (context, snapshot) {
                            if (snapshot.connectionState ==
                                    ConnectionState.waiting &&
                                !snapshot.hasData) {
                              return const LoadingView(
                                message: 'Cargando tus favoritos...',
                              );
                            }

                            final favorites = snapshot.data ?? const [];
                            if (favorites.isEmpty) {
                              return const EmptyStateView(
                                icon: Icons.favorite_border_rounded,
                                title: 'No se pudieron cargar tus favoritos',
                                subtitle:
                                    'Comprueba tu conexión e inténtalo de nuevo.',
                              );
                            }

                            return LayoutBuilder(
                              builder: (context, constraints) {
                                final width = constraints.maxWidth - 32;
                                final columns = width >= 980
                                    ? 3
                                    : (width >= 620 ? 2 : 1);

                                if (columns == 1) {
                                  return ListView.separated(
                                    padding: const EdgeInsets.fromLTRB(
                                        16, 0, 16, 24),
                                    itemCount: favorites.length,
                                    separatorBuilder: (_, _) =>
                                        const SizedBox(height: 12),
                                    itemBuilder: (context, index) {
                                      final recipe = favorites[index];
                                      return HorizontalRecipeCard(
                                        recipe: recipe,
                                        isFavorite: true,
                                        isLoggedIn: true,
                                        onTap: () => context
                                            .push('/recipe/${recipe.id}'),
                                        onFavoriteTap: () =>
                                            auth.toggleFavorite(recipe.id),
                                      );
                                    },
                                  );
                                }

                                return GridView.builder(
                                  padding:
                                      const EdgeInsets.fromLTRB(16, 0, 16, 24),
                                  itemCount: favorites.length,
                                  gridDelegate:
                                      SliverGridDelegateWithFixedCrossAxisCount(
                                    crossAxisCount: columns,
                                    crossAxisSpacing: 14,
                                    mainAxisSpacing: 14,
                                    mainAxisExtent: 120,
                                  ),
                                  itemBuilder: (context, index) {
                                    final recipe = favorites[index];
                                    return HorizontalRecipeCard(
                                      recipe: recipe,
                                      isFavorite: true,
                                      isLoggedIn: true,
                                      onTap: () =>
                                          context.push('/recipe/${recipe.id}'),
                                      onFavoriteTap: () =>
                                          auth.toggleFavorite(recipe.id),
                                    );
                                  },
                                );
                              },
                            );
                          },
                        ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

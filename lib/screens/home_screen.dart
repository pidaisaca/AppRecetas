import 'package:material_ui/material_ui.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../models/recipe.dart';
import '../providers/auth_provider.dart';
import '../providers/recipe_provider.dart';
import '../widgets/hero_recipe_card.dart';
import '../widgets/horizontal_recipe_card.dart';
import '../widgets/network_recipe_image.dart';
import '../widgets/state_feedback_widgets.dart';

/// Pantalla principal de descubrimiento fiel al diseño Figma de la UT1/UT2.
///
/// Equivalente en Kotlin/Compose: `HomeScreen.kt` (`LazyColumn` + `LazyRow`).
/// En Flutter se adapta de lista de 1 columna (móvil) a cuadrícula de 2–3 columnas
/// (tableta/web/escritorio) mediante `LayoutBuilder`.
class HomeScreen extends StatelessWidget {
  const HomeScreen({super.key});

  void _openRecipe(BuildContext context, Recipe recipe, bool isLoggedIn) {
    if (!recipe.isGuestAllowed && !isLoggedIn) {
      context.push('/login');
      return;
    }
    context.push('/recipe/${recipe.id}');
  }

  @override
  Widget build(BuildContext context) {
    final auth = context.watch<AuthProvider>();
    final recipeProvider = context.watch<RecipeProvider>();
    final user = auth.currentUser;
    final recipes = recipeProvider.recipes;
    final heroRecipe = recipeProvider.heroRecipe;
    final nightRecipes = recipes.where((r) => r.id != heroRecipe?.id).toList();

    return Scaffold(
      floatingActionButton: auth.isLoggedIn
          ? FloatingActionButton.extended(
              onPressed: () => context.push('/recipe-form'),
              backgroundColor: AppColors.forestGreen,
              foregroundColor: Colors.white,
              icon: const Icon(Icons.add_rounded),
              label: const Text('Nueva receta'),
            )
          : null,
      body: SafeArea(
        child: Center(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 1120),
            child: RefreshIndicator(
              color: AppColors.forestGreen,
              onRefresh: recipeProvider.loadRecipes,
              child: CustomScrollView(
                slivers: [
                  // 1. Encabezado de saludo & Avatar
                  SliverPadding(
                    padding: const EdgeInsets.fromLTRB(16, 16, 16, 0),
                    sliver: SliverToBoxAdapter(
                      child: Row(
                        mainAxisAlignment: MainAxisAlignment.spaceBetween,
                        children: [
                          Expanded(
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text(
                                  user != null
                                      ? 'Buenos días, ${user.name}'
                                      : 'Buenos días, Invitado',
                                  style: Theme.of(context).textTheme.bodyMedium,
                                ),
                                const SizedBox(height: 2),
                                Text(
                                  '¿Qué cocinamos hoy?',
                                  style: Theme.of(context).textTheme.headlineMedium,
                                ),
                              ],
                            ),
                          ),
                          const SizedBox(width: 12),
                          InkWell(
                            borderRadius: BorderRadius.circular(50),
                            onTap: () {
                              if (user != null) {
                                context.go('/profile');
                              } else {
                                context.push('/login');
                              }
                            },
                            child: CircleAvatar(
                              radius: 23,
                              backgroundColor: user != null
                                  ? AppColors.peachAvatar
                                  : AppColors.mintSoft,
                              child: Text(
                                user != null ? user.initials : 'G',
                                style: TextStyle(
                                  fontWeight: FontWeight.bold,
                                  fontSize: 15,
                                  color: user != null
                                      ? AppColors.peachAvatarText
                                      : AppColors.forestGreen,
                                ),
                              ),
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),

                  // 2. Barra de búsqueda tipo píldora (abre pestaña Buscar)
                  SliverPadding(
                    padding: const EdgeInsets.fromLTRB(16, 16, 16, 0),
                    sliver: SliverToBoxAdapter(
                      child: Material(
                        color: Colors.white,
                        elevation: 1,
                        shadowColor: Colors.black.withValues(alpha: 0.08),
                        borderRadius: BorderRadius.circular(50),
                        child: InkWell(
                          borderRadius: BorderRadius.circular(50),
                          onTap: () => context.go('/search'),
                          child: const SizedBox(
                            height: 52,
                            child: Padding(
                              padding: EdgeInsets.symmetric(horizontal: 18),
                              child: Row(
                                children: [
                                  Icon(
                                    Icons.search_rounded,
                                    color: AppColors.oliveText,
                                  ),
                                  SizedBox(width: 12),
                                  Text(
                                    '¿Qué quieres cocinar?',
                                    style: TextStyle(
                                      color: AppColors.oliveText,
                                      fontSize: 15,
                                    ),
                                  ),
                                ],
                              ),
                            ),
                          ),
                        ),
                      ),
                    ),
                  ),

                  // Aviso de modo invitado
                  if (!auth.isLoggedIn)
                    SliverPadding(
                      padding: const EdgeInsets.fromLTRB(16, 16, 16, 0),
                      sliver: SliverToBoxAdapter(
                        child: Card(
                          child: Padding(
                            padding: const EdgeInsets.symmetric(
                              horizontal: 16,
                              vertical: 12,
                            ),
                            child: Wrap(
                              alignment: WrapAlignment.spaceBetween,
                              crossAxisAlignment: WrapCrossAlignment.center,
                              spacing: 12,
                              runSpacing: 8,
                              children: [
                                const Row(
                                  mainAxisSize: MainAxisSize.min,
                                  children: [
                                    Icon(
                                      Icons.lock_outline_rounded,
                                      color: AppColors.forestGreen,
                                      size: 20,
                                    ),
                                    SizedBox(width: 8),
                                    Flexible(
                                      child: Text(
                                        'Inicia sesión para desbloquear recetas exclusivas y favoritos.',
                                        style: TextStyle(
                                          fontWeight: FontWeight.w600,
                                          fontSize: 13,
                                        ),
                                      ),
                                    ),
                                  ],
                                ),
                                TextButton(
                                  onPressed: () => context.push('/login'),
                                  child: const Text('Entrar / Registrarse'),
                                ),
                              ],
                            ),
                          ),
                        ),
                      ),
                    ),

                  // Estado de carga o error sin datos
                  if (recipeProvider.isLoading && recipes.isEmpty)
                    const SliverFillRemaining(
                      hasScrollBody: false,
                      child: LoadingView(
                        message: 'Cargando recetas desde TheMealDB...',
                      ),
                    )
                  else if (recipeProvider.errorMessage != null && recipes.isEmpty)
                    SliverFillRemaining(
                      hasScrollBody: false,
                      child: ErrorRetryView(
                        message: recipeProvider.errorMessage!,
                        onRetry: recipeProvider.loadRecipes,
                      ),
                    )
                  else ...[
                    // 3. Tarjeta Hero ("Elección de la semana")
                    if (heroRecipe != null)
                      SliverPadding(
                        padding: const EdgeInsets.fromLTRB(16, 20, 16, 0),
                        sliver: SliverToBoxAdapter(
                          child: HeroRecipeCard(
                            recipe: heroRecipe,
                            isFavorite: auth.isFavorite(heroRecipe.id),
                            isLoggedIn: auth.isLoggedIn,
                            onTap: () =>
                                _openRecipe(context, heroRecipe, auth.isLoggedIn),
                            onFavoriteTap: () => auth.toggleFavorite(heroRecipe.id),
                          ),
                        ),
                      ),

                    // 4. Carrusel "Explora por antojo" (Categorías circulares)
                    if (recipeProvider.categories.isNotEmpty) ...[
                      SliverPadding(
                        padding: const EdgeInsets.fromLTRB(16, 24, 16, 8),
                        sliver: SliverToBoxAdapter(
                          child: Row(
                            mainAxisAlignment: MainAxisAlignment.spaceBetween,
                            children: [
                              Text(
                                'Explora por antojo',
                                style: Theme.of(context).textTheme.titleLarge,
                              ),
                              TextButton(
                                onPressed: () => context.go('/search'),
                                child: const Text('Ver todas'),
                              ),
                            ],
                          ),
                        ),
                      ),
                      SliverToBoxAdapter(
                        child: SizedBox(
                          height: 108,
                          child: ListView.separated(
                            padding: const EdgeInsets.symmetric(horizontal: 16),
                            scrollDirection: Axis.horizontal,
                            itemCount: recipeProvider.categories.length,
                            separatorBuilder: (_, _) => const SizedBox(width: 14),
                            itemBuilder: (context, index) {
                              final category = recipeProvider.categories[index];
                              final isSelected =
                                  recipeProvider.selectedCategory == category.name;
                              return InkWell(
                                borderRadius: BorderRadius.circular(16),
                                onTap: () =>
                                    recipeProvider.selectCategory(category.name),
                                child: SizedBox(
                                  width: 74,
                                  child: Column(
                                    children: [
                                      AnimatedContainer(
                                        duration: const Duration(milliseconds: 200),
                                        width: 66,
                                        height: 66,
                                        padding: const EdgeInsets.all(3),
                                        decoration: BoxDecoration(
                                          shape: BoxShape.circle,
                                          color: isSelected
                                              ? AppColors.forestGreen
                                              : Colors.white,
                                          boxShadow: [
                                            BoxShadow(
                                              color: Colors.black
                                                  .withValues(alpha: 0.08),
                                              blurRadius: 6,
                                              offset: const Offset(0, 2),
                                            ),
                                          ],
                                        ),
                                        child: ClipOval(
                                          child: NetworkRecipeImage(
                                            imageUrl: category.imageUrl,
                                            iconSize: 22,
                                          ),
                                        ),
                                      ),
                                      const SizedBox(height: 6),
                                      Text(
                                        category.name,
                                        maxLines: 1,
                                        overflow: TextOverflow.ellipsis,
                                        style: TextStyle(
                                          fontSize: 12,
                                          fontWeight: isSelected
                                              ? FontWeight.w700
                                              : FontWeight.w500,
                                          color: isSelected
                                              ? AppColors.forestGreen
                                              : AppColors.charcoalText,
                                        ),
                                      ),
                                    ],
                                  ),
                                ),
                              );
                            },
                          ),
                        ),
                      ),
                    ],

                    // 5. Sección "Para esta noche" (Lista/Grid responsive)
                    SliverPadding(
                      padding: const EdgeInsets.fromLTRB(16, 20, 16, 12),
                      sliver: SliverToBoxAdapter(
                        child: Row(
                          mainAxisAlignment: MainAxisAlignment.spaceBetween,
                          children: [
                            Text(
                              recipeProvider.selectedCategory != null
                                  ? 'Categoría: ${recipeProvider.selectedCategory}'
                                  : 'Para esta noche',
                              style: Theme.of(context).textTheme.titleLarge,
                            ),
                            if (recipeProvider.selectedCategory != null)
                              TextButton(
                                onPressed: () =>
                                    recipeProvider.selectCategory(null),
                                child: const Text('Limpiar'),
                              )
                            else
                              TextButton(
                                onPressed: () => context.go('/search'),
                                child: const Text('Ver más'),
                              ),
                          ],
                        ),
                      ),
                    ),

                    if (nightRecipes.isEmpty)
                      const SliverToBoxAdapter(
                        child: Padding(
                          padding: EdgeInsets.all(24),
                          child: EmptyStateView(
                            icon: Icons.search_off_rounded,
                            title: 'Sin recetas adicionales',
                            subtitle:
                                'Prueba seleccionando otra categoría o busca por ingrediente.',
                          ),
                        ),
                      )
                    else
                      SliverPadding(
                        padding: const EdgeInsets.fromLTRB(16, 0, 16, 88),
                        sliver: SliverLayoutBuilder(
                          builder: (context, constraints) {
                            final width = constraints.crossAxisExtent;
                            final columns = width >= 980
                                ? 3
                                : (width >= 620 ? 2 : 1);

                            if (columns == 1) {
                              return SliverList.separated(
                                itemCount: nightRecipes.length,
                                separatorBuilder: (_, _) =>
                                    const SizedBox(height: 12),
                                itemBuilder: (context, index) {
                                  final recipe = nightRecipes[index];
                                  return HorizontalRecipeCard(
                                    recipe: recipe,
                                    isFavorite: auth.isFavorite(recipe.id),
                                    isLoggedIn: auth.isLoggedIn,
                                    onTap: () => _openRecipe(
                                      context,
                                      recipe,
                                      auth.isLoggedIn,
                                    ),
                                    onFavoriteTap: () =>
                                        auth.toggleFavorite(recipe.id),
                                  );
                                },
                              );
                            }

                            return SliverGrid.builder(
                              itemCount: nightRecipes.length,
                              gridDelegate:
                                  SliverGridDelegateWithFixedCrossAxisCount(
                                crossAxisCount: columns,
                                crossAxisSpacing: 14,
                                mainAxisSpacing: 14,
                                mainAxisExtent: 120,
                              ),
                              itemBuilder: (context, index) {
                                final recipe = nightRecipes[index];
                                return HorizontalRecipeCard(
                                  recipe: recipe,
                                  isFavorite: auth.isFavorite(recipe.id),
                                  isLoggedIn: auth.isLoggedIn,
                                  onTap: () => _openRecipe(
                                    context,
                                    recipe,
                                    auth.isLoggedIn,
                                  ),
                                  onFavoriteTap: () =>
                                      auth.toggleFavorite(recipe.id),
                                );
                              },
                            );
                          },
                        ),
                      ),
                  ],
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}

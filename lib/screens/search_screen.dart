import 'package:material_ui/material_ui.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../models/complexity.dart';
import '../models/recipe.dart';
import '../providers/auth_provider.dart';
import '../providers/recipe_provider.dart';
import '../widgets/horizontal_recipe_card.dart';
import '../widgets/state_feedback_widgets.dart';

/// Pantalla de búsqueda y filtrado REAL por texto, categoría, tiempo y dificultad.
///
/// Mejora respecto a la versión Kotlin UT2 (`SearchScreen.kt`): los filtros de
/// "Afina tu búsqueda" ya no son solo visuales, sino que filtran dinámicamente
/// los resultados cargados desde TheMealDB + recetas propias.
class SearchScreen extends StatefulWidget {
  const SearchScreen({super.key});

  @override
  State<SearchScreen> createState() => _SearchScreenState();
}

class _SearchScreenState extends State<SearchScreen> {
  late final TextEditingController _controller;

  @override
  void initState() {
    super.initState();
    _controller = TextEditingController(
      text: context.read<RecipeProvider>().searchQuery,
    );
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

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
    final provider = context.watch<RecipeProvider>();
    final results = provider.recipes;

    return Scaffold(
      body: SafeArea(
        child: Center(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 1120),
            child: CustomScrollView(
              slivers: [
                // 1. Encabezado
                SliverPadding(
                  padding: const EdgeInsets.fromLTRB(16, 16, 16, 0),
                  sliver: SliverToBoxAdapter(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const Text(
                          'DESCUBRE',
                          style: TextStyle(
                            fontSize: 12,
                            fontWeight: FontWeight.w800,
                            letterSpacing: 1.1,
                            color: AppColors.forestGreen,
                          ),
                        ),
                        const SizedBox(height: 2),
                        Text(
                          'Encuentra tu receta',
                          style: Theme.of(context).textTheme.headlineMedium,
                        ),
                      ],
                    ),
                  ),
                ),

                // 2. Campo de búsqueda tipo píldora
                SliverPadding(
                  padding: const EdgeInsets.fromLTRB(16, 16, 16, 0),
                  sliver: SliverToBoxAdapter(
                    child: TextField(
                      controller: _controller,
                      textInputAction: TextInputAction.search,
                      onSubmitted: (value) => provider.search(value),
                      decoration: InputDecoration(
                        hintText: 'chicken, pasta, salmon, tortilla...',
                        prefixIcon: const Icon(
                          Icons.search_rounded,
                          color: AppColors.forestGreen,
                        ),
                        suffixIcon: Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            if (_controller.text.isNotEmpty)
                              IconButton(
                                tooltip: 'Limpiar',
                                icon: const Icon(Icons.clear_rounded),
                                onPressed: () {
                                  _controller.clear();
                                  provider.clearSearch();
                                  setState(() {});
                                },
                              ),
                            IconButton(
                              tooltip: 'Buscar',
                              icon: const Icon(
                                Icons.arrow_forward_rounded,
                                color: AppColors.forestGreen,
                              ),
                              onPressed: () => provider.search(_controller.text),
                            ),
                          ],
                        ),
                        border: OutlineInputBorder(
                          borderRadius: BorderRadius.circular(50),
                          borderSide: const BorderSide(color: AppColors.forestGreen),
                        ),
                        enabledBorder: OutlineInputBorder(
                          borderRadius: BorderRadius.circular(50),
                          borderSide: BorderSide(
                            color: AppColors.forestGreen.withValues(alpha: 0.45),
                          ),
                        ),
                        focusedBorder: OutlineInputBorder(
                          borderRadius: BorderRadius.circular(50),
                          borderSide: const BorderSide(
                            color: AppColors.forestGreen,
                            width: 1.8,
                          ),
                        ),
                      ),
                      onChanged: (_) => setState(() {}),
                    ),
                  ),
                ),

                // 3. Búsquedas recientes persistidas en shared_preferences
                if (provider.recentSearches.isNotEmpty)
                  SliverPadding(
                    padding: const EdgeInsets.fromLTRB(16, 18, 16, 0),
                    sliver: SliverToBoxAdapter(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Row(
                            mainAxisAlignment: MainAxisAlignment.spaceBetween,
                            children: [
                              Text(
                                'Búsquedas recientes',
                                style: Theme.of(context).textTheme.titleMedium,
                              ),
                              TextButton(
                                onPressed: provider.clearRecentSearches,
                                child: const Text('Borrar'),
                              ),
                            ],
                          ),
                          const SizedBox(height: 6),
                          Wrap(
                            spacing: 8,
                            runSpacing: 8,
                            children: provider.recentSearches.map((term) {
                              return ActionChip(
                                avatar: const Icon(
                                  Icons.history_rounded,
                                  size: 16,
                                  color: AppColors.forestGreen,
                                ),
                                label: Text(term),
                                backgroundColor: Colors.white,
                                onPressed: () {
                                  _controller.text = term;
                                  provider.search(term);
                                  setState(() {});
                                },
                              );
                            }).toList(),
                          ),
                        ],
                      ),
                    ),
                  ),

                // 4. Panel de filtros funcionales "Afina tu búsqueda"
                SliverPadding(
                  padding: const EdgeInsets.fromLTRB(16, 20, 16, 0),
                  sliver: SliverToBoxAdapter(
                    child: Card(
                      child: Padding(
                        padding: const EdgeInsets.all(20),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Row(
                              mainAxisAlignment: MainAxisAlignment.spaceBetween,
                              children: [
                                Text(
                                  'Afina tu búsqueda',
                                  style: Theme.of(context).textTheme.titleLarge,
                                ),
                                TextButton(
                                  onPressed: provider.resetFilters,
                                  child: const Text('Restablecer'),
                                ),
                              ],
                            ),
                            const SizedBox(height: 12),
                            const Text(
                              'TIEMPO MÁXIMO',
                              style: TextStyle(
                                fontSize: 11,
                                fontWeight: FontWeight.w800,
                                letterSpacing: 1,
                                color: AppColors.oliveText,
                              ),
                            ),
                            const SizedBox(height: 8),
                            Wrap(
                              spacing: 8,
                              runSpacing: 8,
                              children: [
                                for (final option in const [15, 30, 45, 60])
                                  FilterChip(
                                    label: Text('$option min'),
                                    selected: provider.maxTimeMinutes == option,
                                    onSelected: (_) =>
                                        provider.setMaxTimeFilter(option),
                                    checkmarkColor: Colors.white,
                                  ),
                              ],
                            ),
                            const SizedBox(height: 16),
                            const Text(
                              'DIFICULTAD',
                              style: TextStyle(
                                fontSize: 11,
                                fontWeight: FontWeight.w800,
                                letterSpacing: 1,
                                color: AppColors.oliveText,
                              ),
                            ),
                            const SizedBox(height: 8),
                            Wrap(
                              spacing: 8,
                              runSpacing: 8,
                              children: Complexity.values.map((diff) {
                                return FilterChip(
                                  label: Text(diff.label),
                                  selected: provider.selectedDifficulty == diff,
                                  onSelected: (_) =>
                                      provider.setDifficultyFilter(diff),
                                  checkmarkColor: Colors.white,
                                );
                              }).toList(),
                            ),
                            const SizedBox(height: 16),
                            const Text(
                              'PREFERENCIAS',
                              style: TextStyle(
                                fontSize: 11,
                                fontWeight: FontWeight.w800,
                                letterSpacing: 1,
                                color: AppColors.oliveText,
                              ),
                            ),
                            const SizedBox(height: 8),
                            Wrap(
                              spacing: 8,
                              runSpacing: 8,
                              children: [
                                FilterChip(
                                  label: const Text('De temporada'),
                                  selected: provider.onlySeason,
                                  onSelected: (_) =>
                                      provider.toggleSeasonFilter(),
                                  checkmarkColor: Colors.white,
                                ),
                                FilterChip(
                                  label: const Text('Solo recetas propias'),
                                  selected: provider.onlyCustom,
                                  onSelected: (_) =>
                                      provider.toggleCustomFilter(),
                                  checkmarkColor: Colors.white,
                                ),
                              ],
                            ),
                            const SizedBox(height: 18),
                            SizedBox(
                              width: double.infinity,
                              child: FilledButton.icon(
                                onPressed: () =>
                                    provider.search(_controller.text),
                                icon: const Icon(Icons.restaurant_rounded),
                                label: Text('Mostrando ${results.length} recetas'),
                              ),
                            ),
                          ],
                        ),
                      ),
                    ),
                  ),
                ),

                // 5. Resultados
                SliverPadding(
                  padding: const EdgeInsets.fromLTRB(16, 24, 16, 12),
                  sliver: SliverToBoxAdapter(
                    child: Text(
                      'Recetas encontradas (${results.length})',
                      style: Theme.of(context).textTheme.titleLarge,
                    ),
                  ),
                ),

                if (provider.isLoading)
                  const SliverToBoxAdapter(
                    child: Padding(
                      padding: EdgeInsets.all(24),
                      child: LoadingView(message: 'Buscando recetas...'),
                    ),
                  )
                else if (results.isEmpty)
                  SliverToBoxAdapter(
                    child: Padding(
                      padding: const EdgeInsets.all(24),
                      child: EmptyStateView(
                        icon: Icons.search_off_rounded,
                        title: 'No encontramos coincidencias',
                        subtitle:
                            'Prueba otro término o restablece los filtros activos.',
                        action: OutlinedButton(
                          onPressed: () {
                            _controller.clear();
                            provider.resetFilters();
                            provider.clearSearch();
                            setState(() {});
                          },
                          child: const Text('Limpiar búsqueda y filtros'),
                        ),
                      ),
                    ),
                  )
                else
                  SliverPadding(
                    padding: const EdgeInsets.fromLTRB(16, 0, 16, 32),
                    sliver: SliverLayoutBuilder(
                      builder: (context, constraints) {
                        final width = constraints.crossAxisExtent;
                        final columns = width >= 980
                            ? 3
                            : (width >= 620 ? 2 : 1);

                        if (columns == 1) {
                          return SliverList.separated(
                            itemCount: results.length,
                            separatorBuilder: (_, _) =>
                                const SizedBox(height: 12),
                            itemBuilder: (context, index) {
                              final recipe = results[index];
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
                          itemCount: results.length,
                          gridDelegate:
                              SliverGridDelegateWithFixedCrossAxisCount(
                            crossAxisCount: columns,
                            crossAxisSpacing: 14,
                            mainAxisSpacing: 14,
                            mainAxisExtent: 120,
                          ),
                          itemBuilder: (context, index) {
                            final recipe = results[index];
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
            ),
          ),
        ),
      ),
    );
  }
}

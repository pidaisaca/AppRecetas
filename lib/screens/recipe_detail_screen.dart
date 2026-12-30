import 'package:material_ui/material_ui.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../models/recipe.dart';
import '../providers/auth_provider.dart';
import '../providers/recipe_provider.dart';
import '../widgets/network_recipe_image.dart';
import '../widgets/state_feedback_widgets.dart';

/// Pantalla de detalle de receta con paso de parámetro `recipeId` desde `go_router`.
///
/// Equivalente en Kotlin/Compose: `RecipeScreen.kt` recibiendo `recipeId` desde `NavHost`.
/// Adaptada en Flutter con diseño responsive: apilado en móvil y 2 columnas en Web/Escritorio.
class RecipeDetailScreen extends StatefulWidget {
  const RecipeDetailScreen({super.key, required this.recipeId});

  final String recipeId;

  @override
  State<RecipeDetailScreen> createState() => _RecipeDetailScreenState();
}

class _RecipeDetailScreenState extends State<RecipeDetailScreen> {
  late Future<Recipe?> _recipeFuture;

  @override
  void initState() {
    super.initState();
    _load();
  }

  void _load() {
    _recipeFuture = context.read<RecipeProvider>().loadRecipeDetail(widget.recipeId);
  }

  Future<void> _confirmDelete(Recipe recipe) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Eliminar receta'),
        content: Text('¿Seguro que quieres eliminar "${recipe.name}"?'),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(ctx).pop(false),
            child: const Text('Cancelar'),
          ),
          FilledButton(
            style: FilledButton.styleFrom(
              backgroundColor: Theme.of(ctx).colorScheme.error,
            ),
            onPressed: () => Navigator.of(ctx).pop(true),
            child: const Text('Eliminar'),
          ),
        ],
      ),
    );

    if (confirmed == true && mounted) {
      final recipeProvider = context.read<RecipeProvider>();
      final authProvider = context.read<AuthProvider>();
      await recipeProvider.deleteCustomRecipe(recipe.id);
      await authProvider.refreshCreatedRecipeCount();
      if (mounted) {
        context.pop();
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final auth = context.watch<AuthProvider>();

    return FutureBuilder<Recipe?>(
      future: _recipeFuture,
      builder: (context, snapshot) {
        if (snapshot.connectionState == ConnectionState.waiting) {
          return Scaffold(
            appBar: AppBar(title: const Text('Detalle')),
            body: const LoadingView(message: 'Cargando ingredientes y pasos...'),
          );
        }

        if (snapshot.hasError) {
          return Scaffold(
            appBar: AppBar(title: const Text('Detalle')),
            body: ErrorRetryView(
              message: snapshot.error.toString(),
              onRetry: () => setState(_load),
            ),
          );
        }

        final recipe = snapshot.data;
        if (recipe == null) {
          return Scaffold(
            appBar: AppBar(title: const Text('Detalle')),
            body: EmptyStateView(
              icon: Icons.no_meals_rounded,
              title: 'Receta no encontrada',
              subtitle: 'No se pudo encontrar la receta solicitada.',
              action: FilledButton(
                onPressed: () => context.pop(),
                child: const Text('Volver'),
              ),
            ),
          );
        }

        final isFav = auth.isFavorite(recipe.id);
        final canEdit = recipe.isCustom &&
            auth.currentUser != null &&
            (recipe.createdByUserId == auth.currentUser!.id ||
                auth.currentUser!.role.hasUnlimitedRecipes);

        return Scaffold(
          appBar: AppBar(
            title: Text(recipe.name),
            actions: [
              if (auth.isLoggedIn)
                IconButton(
                  tooltip: isFav ? 'Quitar de favoritos' : 'Guardar en favoritos',
                  onPressed: () => auth.toggleFavorite(recipe.id),
                  icon: Icon(
                    isFav ? Icons.favorite_rounded : Icons.favorite_border_rounded,
                    color: isFav ? AppColors.forestGreen : AppColors.oliveText,
                  ),
                ),
              if (canEdit) ...[
                IconButton(
                  tooltip: 'Editar receta',
                  onPressed: () async {
                    await context.push('/recipe-form/${recipe.id}');
                    if (mounted) setState(_load);
                  },
                  icon: const Icon(Icons.edit_outlined),
                ),
                IconButton(
                  tooltip: 'Eliminar receta',
                  onPressed: () => _confirmDelete(recipe),
                  icon: Icon(
                    Icons.delete_outline_rounded,
                    color: Theme.of(context).colorScheme.error,
                  ),
                ),
              ],
            ],
          ),
          body: LayoutBuilder(
            builder: (context, constraints) {
              final isWide = constraints.maxWidth >= 820;

              final imageSection = Hero(
                tag: 'recipe-${recipe.id}',
                child: AspectRatio(
                  aspectRatio: isWide ? 4 / 3 : 16 / 10,
                  child: NetworkRecipeImage(
                    imageUrl: recipe.imageUrl,
                    borderRadius: BorderRadius.circular(24),
                    iconSize: 64,
                  ),
                ),
              );

              final metaCard = Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Wrap(
                    alignment: WrapAlignment.spaceAround,
                    spacing: 20,
                    runSpacing: 12,
                    children: [
                      _DetailChip(
                        icon: Icons.timer_outlined,
                        label: '${recipe.timeMinutes} min',
                        caption: 'Tiempo',
                      ),
                      _DetailChip(
                        icon: Icons.speed_rounded,
                        label: recipe.difficulty.label,
                        caption: 'Dificultad',
                      ),
                      _DetailChip(
                        icon: Icons.people_outline_rounded,
                        label: '${recipe.servings} raciones',
                        caption: 'Porciones',
                      ),
                      _DetailChip(
                        icon: Icons.public_rounded,
                        label: recipe.area,
                        caption: 'Origen',
                      ),
                    ],
                  ),
                ),
              );

              final ingredientsAndSteps = Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      Chip(
                        label: Text(recipe.category),
                        backgroundColor: AppColors.mintSoft,
                        side: BorderSide.none,
                      ),
                      if (recipe.isCustom)
                        const Chip(
                          label: Text('Receta propia'),
                          backgroundColor: AppColors.peachAvatar,
                          side: BorderSide.none,
                        ),
                      for (final tag in recipe.tags)
                        Chip(
                          label: Text(tag),
                          backgroundColor: AppColors.warmCardVariant,
                        ),
                    ],
                  ),
                  const SizedBox(height: 16),
                  if (!isWide) ...[
                    metaCard,
                    const SizedBox(height: 20),
                  ],
                  Text(
                    'Ingredientes (${recipe.ingredients.length})',
                    style: Theme.of(context).textTheme.titleLarge,
                  ),
                  const SizedBox(height: 10),
                  if (recipe.ingredients.isEmpty)
                    const Text('No se especificaron ingredientes.')
                  else
                    Card(
                      child: ListView.separated(
                        shrinkWrap: true,
                        physics: const NeverScrollableScrollPhysics(),
                        itemCount: recipe.ingredients.length,
                        separatorBuilder: (_, _) => const Divider(height: 1),
                        itemBuilder: (context, index) {
                          final ing = recipe.ingredients[index];
                          return ListTile(
                            dense: true,
                            leading: const Icon(
                              Icons.circle,
                              size: 8,
                              color: AppColors.forestGreen,
                            ),
                            title: Text(ing.name),
                            trailing: Text(
                              ing.measure,
                              style: const TextStyle(
                                fontWeight: FontWeight.w700,
                                color: AppColors.forestGreen,
                              ),
                            ),
                          );
                        },
                      ),
                    ),
                  const SizedBox(height: 24),
                  Text(
                    'Pasos de preparación',
                    style: Theme.of(context).textTheme.titleLarge,
                  ),
                  const SizedBox(height: 10),
                  if (recipe.steps.isEmpty)
                    const Text('No hay pasos registrados.')
                  else
                    ListView.separated(
                      shrinkWrap: true,
                      physics: const NeverScrollableScrollPhysics(),
                      itemCount: recipe.steps.length,
                      separatorBuilder: (_, _) => const SizedBox(height: 10),
                      itemBuilder: (context, index) {
                        final step = recipe.steps[index];
                        return Card(
                          child: Padding(
                            padding: const EdgeInsets.all(16),
                            child: Row(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                CircleAvatar(
                                  radius: 16,
                                  backgroundColor: AppColors.forestGreen,
                                  foregroundColor: Colors.white,
                                  child: Text(
                                    '${step.stepNumber}',
                                    style: const TextStyle(
                                      fontWeight: FontWeight.bold,
                                      fontSize: 13,
                                    ),
                                  ),
                                ),
                                const SizedBox(width: 14),
                                Expanded(
                                  child: Column(
                                    crossAxisAlignment: CrossAxisAlignment.start,
                                    children: [
                                      Text(
                                        step.title,
                                        style: Theme.of(context)
                                            .textTheme
                                            .titleMedium,
                                      ),
                                      const SizedBox(height: 4),
                                      Text(
                                        step.description,
                                        style: Theme.of(context)
                                            .textTheme
                                            .bodyLarge,
                                      ),
                                    ],
                                  ),
                                ),
                              ],
                            ),
                          ),
                        );
                      },
                    ),
                  if (recipe.youtubeUrl != null) ...[
                    const SizedBox(height: 20),
                    Card(
                      color: AppColors.warmCardVariant,
                      child: ListTile(
                        leading: const Icon(
                          Icons.play_circle_outline_rounded,
                          color: AppColors.forestGreen,
                          size: 32,
                        ),
                        title: const Text('Vídeo de referencia disponible'),
                        subtitle: Text(
                          recipe.youtubeUrl!,
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                        ),
                      ),
                    ),
                  ],
                ],
              );

              return SingleChildScrollView(
                padding: const EdgeInsets.all(16),
                child: Center(
                  child: ConstrainedBox(
                    constraints: const BoxConstraints(maxWidth: 1120),
                    child: isWide
                        ? Row(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Expanded(
                                flex: 5,
                                child: Column(
                                  children: [
                                    imageSection,
                                    const SizedBox(height: 16),
                                    metaCard,
                                  ],
                                ),
                              ),
                              const SizedBox(width: 24),
                              Expanded(
                                flex: 7,
                                child: ingredientsAndSteps,
                              ),
                            ],
                          )
                        : Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              imageSection,
                              const SizedBox(height: 16),
                              ingredientsAndSteps,
                            ],
                          ),
                  ),
                ),
              );
            },
          ),
        );
      },
    );
  }
}

class _DetailChip extends StatelessWidget {
  const _DetailChip({
    required this.icon,
    required this.label,
    required this.caption,
  });

  final IconData icon;
  final String label;
  final String caption;

  @override
  Widget build(BuildContext context) {
    return Column(
      mainAxisSize: MainAxisSize.min,
      children: [
        Icon(icon, color: AppColors.forestGreen, size: 22),
        const SizedBox(height: 4),
        Text(
          label,
          style: const TextStyle(fontWeight: FontWeight.w700, fontSize: 13),
        ),
        Text(
          caption,
          style: const TextStyle(fontSize: 11, color: AppColors.oliveText),
        ),
      ],
    );
  }
}

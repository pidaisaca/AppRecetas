import 'package:material_ui/material_ui.dart';

import '../config/app_theme.dart';
import '../models/recipe.dart';
import 'network_recipe_image.dart';

/// Tarjeta horizontal reutilizable para Inicio, Búsqueda y Favoritos.
/// Equivalente directo a `HorizontalRecipeCard` (`ui/components/RecipeCard.kt`).
class HorizontalRecipeCard extends StatelessWidget {
  const HorizontalRecipeCard({
    super.key,
    required this.recipe,
    required this.isFavorite,
    required this.isLoggedIn,
    required this.onTap,
    this.onFavoriteTap,
  });

  final Recipe recipe;
  final bool isFavorite;
  final bool isLoggedIn;
  final VoidCallback onTap;
  final VoidCallback? onFavoriteTap;

  @override
  Widget build(BuildContext context) {
    final isLocked = !recipe.isGuestAllowed && !isLoggedIn;
    final badgeText = recipe.isCustom
        ? 'PROPIA'
        : (recipe.isSeason ? 'TEMPORADA' : recipe.category.toUpperCase());

    return Card(
      margin: EdgeInsets.zero,
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.all(12),
          child: Row(
            children: [
              SizedBox(
                width: 92,
                height: 92,
                child: NetworkRecipeImage(
                  imageUrl: recipe.imageUrl,
                  borderRadius: BorderRadius.circular(16),
                ),
              ),
              const SizedBox(width: 14),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    Text(
                      badgeText,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: TextStyle(
                        fontSize: 11,
                        fontWeight: FontWeight.w800,
                        letterSpacing: 0.6,
                        color: recipe.isCustom
                            ? AppColors.peachAvatarText
                            : AppColors.forestGreen,
                      ),
                    ),
                    const SizedBox(height: 4),
                    Text(
                      recipe.name,
                      maxLines: 2,
                      overflow: TextOverflow.ellipsis,
                      style: Theme.of(context).textTheme.titleMedium,
                    ),
                    const SizedBox(height: 8),
                    Wrap(
                      spacing: 12,
                      runSpacing: 4,
                      children: [
                        _CardMeta(
                          icon: Icons.timer_outlined,
                          label: '${recipe.timeMinutes} min',
                        ),
                        _CardMeta(
                          icon: Icons.speed_rounded,
                          label: recipe.difficulty.label,
                        ),
                      ],
                    ),
                  ],
                ),
              ),
              if (isLocked)
                Padding(
                  padding: const EdgeInsets.all(8),
                  child: Icon(
                    Icons.lock_rounded,
                    color: Theme.of(context).colorScheme.error,
                    size: 22,
                  ),
                )
              else if (isLoggedIn && onFavoriteTap != null)
                IconButton(
                  tooltip: isFavorite
                      ? 'Quitar de favoritos'
                      : 'Añadir a favoritos',
                  onPressed: onFavoriteTap,
                  icon: Icon(
                    isFavorite
                        ? Icons.favorite_rounded
                        : Icons.favorite_border_rounded,
                    color: isFavorite ? AppColors.forestGreen : Colors.grey,
                  ),
                ),
            ],
          ),
        ),
      ),
    );
  }
}

class _CardMeta extends StatelessWidget {
  const _CardMeta({required this.icon, required this.label});
  final IconData icon;
  final String label;

  @override
  Widget build(BuildContext context) {
    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        Icon(icon, size: 14, color: AppColors.oliveText),
        const SizedBox(width: 4),
        Text(
          label,
          style: const TextStyle(fontSize: 12, color: AppColors.oliveText),
        ),
      ],
    );
  }
}

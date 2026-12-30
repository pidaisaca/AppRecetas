import 'package:material_ui/material_ui.dart';

import '../config/app_theme.dart';
import '../models/recipe.dart';
import 'network_recipe_image.dart';

/// Tarjeta destacada "Elección de la Semana" con gradiente oscuro para contraste.
/// Equivalente directo a `HeroRecipeCard` de `ui/components/RecipeCard.kt`.
class HeroRecipeCard extends StatelessWidget {
  const HeroRecipeCard({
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

    return Material(
      color: Colors.transparent,
      borderRadius: BorderRadius.circular(24),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: SizedBox(
          height: 260,
          width: double.infinity,
          child: Stack(
            fit: StackFit.expand,
            children: [
              NetworkRecipeImage(
                imageUrl: recipe.imageUrl,
                iconSize: 64,
              ),
              // Gradiente oscuro inferior para asegurar legibilidad del texto.
              const DecoratedBox(
                decoration: BoxDecoration(
                  gradient: LinearGradient(
                    begin: Alignment.topCenter,
                    end: Alignment.bottomCenter,
                    colors: [
                      Colors.transparent,
                      Color(0x33000000),
                      Color(0xCC000000),
                    ],
                    stops: [0.0, 0.45, 1.0],
                  ),
                ),
              ),
              // Capa superior: Badge y botón de favorito / candado.
              Positioned(
                top: 16,
                left: 16,
                right: 16,
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Container(
                      padding: const EdgeInsets.symmetric(
                        horizontal: 12,
                        vertical: 6,
                      ),
                      decoration: BoxDecoration(
                        color: Colors.white.withValues(alpha: 0.92),
                        borderRadius: BorderRadius.circular(50),
                      ),
                      child: const Text(
                        'ELECCIÓN DE LA SEMANA',
                        style: TextStyle(
                          fontSize: 11,
                          fontWeight: FontWeight.w800,
                          letterSpacing: 0.9,
                          color: AppColors.darkForestGreen,
                        ),
                      ),
                    ),
                    if (isLocked)
                      _CircleOverlay(
                        child: Icon(
                          Icons.lock_rounded,
                          size: 20,
                          color: Theme.of(context).colorScheme.error,
                        ),
                      )
                    else if (isLoggedIn && onFavoriteTap != null)
                      _CircleOverlay(
                        child: IconButton(
                          tooltip: isFavorite
                              ? 'Quitar de favoritos'
                              : 'Añadir a favoritos',
                          onPressed: onFavoriteTap,
                          visualDensity: VisualDensity.compact,
                          icon: Icon(
                            isFavorite
                                ? Icons.favorite_rounded
                                : Icons.favorite_border_rounded,
                            color: isFavorite
                                ? AppColors.forestGreen
                                : Colors.grey.shade700,
                          ),
                        ),
                      ),
                  ],
                ),
              ),
              // Información inferior: título y metadatos.
              Positioned(
                left: 18,
                right: 18,
                bottom: 18,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      recipe.name,
                      maxLines: 2,
                      overflow: TextOverflow.ellipsis,
                      style: const TextStyle(
                        fontFamily: 'Georgia',
                        fontSize: 22,
                        fontWeight: FontWeight.bold,
                        color: Colors.white,
                      ),
                    ),
                    const SizedBox(height: 8),
                    Wrap(
                      spacing: 16,
                      runSpacing: 6,
                      children: [
                        _MetaItem(
                          icon: Icons.timer_outlined,
                          label: '${recipe.timeMinutes} min',
                        ),
                        _MetaItem(
                          icon: Icons.speed_rounded,
                          label: recipe.difficulty.label,
                        ),
                        _MetaItem(
                          icon: Icons.people_outline_rounded,
                          label: '${recipe.servings} raciones',
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _CircleOverlay extends StatelessWidget {
  const _CircleOverlay({required this.child});
  final Widget child;

  @override
  Widget build(BuildContext context) {
    return Container(
      decoration: BoxDecoration(
        color: Colors.white.withValues(alpha: 0.92),
        shape: BoxShape.circle,
      ),
      child: child,
    );
  }
}

class _MetaItem extends StatelessWidget {
  const _MetaItem({required this.icon, required this.label});
  final IconData icon;
  final String label;

  @override
  Widget build(BuildContext context) {
    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        Icon(icon, size: 16, color: Colors.white.withValues(alpha: 0.92)),
        const SizedBox(width: 4),
        Text(
          label,
          style: const TextStyle(
            fontSize: 13,
            color: Colors.white,
            fontWeight: FontWeight.w500,
          ),
        ),
      ],
    );
  }
}

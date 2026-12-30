import 'package:material_ui/material_ui.dart';

import '../config/app_theme.dart';

/// Carga imágenes remotas con indicador de progreso y fallback seguro si falla la red
/// o la URL está vacía.
///
/// Equivalente en Kotlin/Compose: sustituye `painterResource(R.drawable.*)` (recursos
/// locales estáticos) por carga multimedia remota (`Image.network` / Coil en Compose).
class NetworkRecipeImage extends StatelessWidget {
  const NetworkRecipeImage({
    super.key,
    required this.imageUrl,
    this.fit = BoxFit.cover,
    this.borderRadius,
    this.iconSize = 36,
  });

  final String? imageUrl;
  final BoxFit fit;
  final BorderRadius? borderRadius;
  final double iconSize;

  @override
  Widget build(BuildContext context) {
    final trimmedUrl = imageUrl?.trim();
    final content = (trimmedUrl == null || trimmedUrl.isEmpty)
        ? _Placeholder(iconSize: iconSize)
        : Image.network(
            trimmedUrl,
            fit: fit,
            loadingBuilder: (context, child, loadingProgress) {
              if (loadingProgress == null) return child;
              return Container(
                color: AppColors.warmCardVariant,
                alignment: Alignment.center,
                child: const SizedBox(
                  width: 24,
                  height: 24,
                  child: CircularProgressIndicator(
                    strokeWidth: 2.2,
                    color: AppColors.forestGreen,
                  ),
                ),
              );
            },
            errorBuilder: (context, error, stackTrace) =>
                _Placeholder(iconSize: iconSize),
          );

    if (borderRadius != null) {
      return ClipRRect(borderRadius: borderRadius!, child: content);
    }
    return content;
  }
}

class _Placeholder extends StatelessWidget {
  const _Placeholder({required this.iconSize});
  final double iconSize;

  @override
  Widget build(BuildContext context) {
    return Container(
      decoration: const BoxDecoration(
        gradient: LinearGradient(
          colors: [AppColors.mintSoft, AppColors.warmCardVariant],
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
        ),
      ),
      alignment: Alignment.center,
      child: Icon(
        Icons.restaurant_menu_rounded,
        size: iconSize,
        color: AppColors.forestGreen.withValues(alpha: 0.7),
      ),
    );
  }
}

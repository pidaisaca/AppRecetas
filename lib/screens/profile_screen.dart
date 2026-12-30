import 'package:material_ui/material_ui.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../providers/auth_provider.dart';
import '../providers/recipe_provider.dart';
import '../repositories/recipe_repository.dart';

/// Pantalla de perfil "Mi cocina" fiel al diseño Figma de `UserProfileScreen.kt`.
/// Muestra estadísticas reales conectadas a `AuthProvider` y `RecipeProvider`.
class ProfileScreen extends StatefulWidget {
  const ProfileScreen({super.key});

  @override
  State<ProfileScreen> createState() => _ProfileScreenState();
}

class _ProfileScreenState extends State<ProfileScreen> {
  bool _remindersEnabled = true;
  final Set<String> _dietPrefs = {'De temporada'};

  @override
  Widget build(BuildContext context) {
    final auth = context.watch<AuthProvider>();
    final recipeProvider = context.watch<RecipeProvider>();
    final user = auth.currentUser;
    final favoritesCount = auth.favoriteIds.length;
    final createdCount = auth.createdRecipeCount;
    final categoriesCount = recipeProvider.categories.length;

    final maxNormal = RecipeRepository.maxRecipesForNormalUser;
    final progress = user == null
        ? 0.0
        : (user.role.hasUnlimitedRecipes
            ? 1.0
            : (createdCount / maxNormal).clamp(0.0, 1.0));

    return Scaffold(
      body: SafeArea(
        child: Center(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 780),
            child: ListView(
              padding: const EdgeInsets.fromLTRB(16, 16, 16, 32),
              children: [
                // 1. Encabezado "Mi cocina"
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Text(
                      'Mi cocina',
                      style: Theme.of(context).textTheme.headlineMedium,
                    ),
                    if (user != null)
                      FilledButton.icon(
                        onPressed: () => context.push('/recipe-form'),
                        icon: const Icon(Icons.add_rounded, size: 18),
                        label: const Text('Crear receta'),
                      ),
                  ],
                ),
                const SizedBox(height: 20),

                // 2. Cabecera del usuario
                Row(
                  children: [
                    CircleAvatar(
                      radius: 36,
                      backgroundColor: AppColors.peachAvatar,
                      child: Text(
                        user != null ? user.initials : 'IN',
                        style: const TextStyle(
                          fontSize: 22,
                          fontWeight: FontWeight.bold,
                          color: AppColors.peachAvatarText,
                        ),
                      ),
                    ),
                    const SizedBox(width: 16),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            user?.name ?? 'Modo Invitado',
                            style: Theme.of(context).textTheme.titleLarge,
                          ),
                          const SizedBox(height: 2),
                          Text(
                            user != null
                                ? '${user.role.displayName} · ${user.email}'
                                : 'Inicia sesión para crear recetas y guardar favoritos',
                            style: Theme.of(context).textTheme.bodyMedium,
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 20),

                // 3. Tarjeta de estadísticas reales
                Card(
                  child: Padding(
                    padding: const EdgeInsets.symmetric(vertical: 18),
                    child: Row(
                      mainAxisAlignment: MainAxisAlignment.spaceEvenly,
                      children: [
                        _StatColumn(
                          value: '$createdCount',
                          label: 'Creadas',
                        ),
                        const _VerticalStatDivider(),
                        _StatColumn(
                          value: '$favoritesCount',
                          label: 'Favoritas',
                        ),
                        const _VerticalStatDivider(),
                        _StatColumn(
                          value: '$categoriesCount',
                          label: 'Categorías',
                        ),
                      ],
                    ),
                  ),
                ),
                const SizedBox(height: 24),

                // 4. Preferencias de alimentación
                Text(
                  'Mi alimentación',
                  style: Theme.of(context).textTheme.titleLarge,
                ),
                const SizedBox(height: 10),
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    for (final pref in const [
                      'Pescetariana',
                      'De temporada',
                      'Poco picante',
                      'Rápida (< 30 min)',
                    ])
                      FilterChip(
                        label: Text(pref),
                        selected: _dietPrefs.contains(pref),
                        checkmarkColor: Colors.white,
                        onSelected: (selected) {
                          setState(() {
                            if (selected) {
                              _dietPrefs.add(pref);
                            } else {
                              _dietPrefs.remove(pref);
                            }
                          });
                        },
                      ),
                  ],
                ),
                const SizedBox(height: 20),

                // 5. Tarjeta verde de progreso / límite según rol
                Container(
                  padding: const EdgeInsets.all(18),
                  decoration: BoxDecoration(
                    color: AppColors.forestGreen,
                    borderRadius: BorderRadius.circular(20),
                  ),
                  child: Row(
                    children: [
                      CircleAvatar(
                        radius: 22,
                        backgroundColor: Colors.white.withValues(alpha: 0.2),
                        child: const Icon(
                          Icons.restaurant_menu_rounded,
                          color: Colors.white,
                        ),
                      ),
                      const SizedBox(width: 14),
                      Expanded(
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(
                              user == null
                                  ? 'Plan invitado · Solo lectura'
                                  : (user.role.hasUnlimitedRecipes
                                      ? 'Cuenta ${user.role.displayName} · Recetas ilimitadas'
                                      : 'Cupo estándar · $createdCount de $maxNormal recetas'),
                              style: const TextStyle(
                                color: Colors.white,
                                fontWeight: FontWeight.bold,
                                fontSize: 15,
                              ),
                            ),
                            const SizedBox(height: 8),
                            ClipRRect(
                              borderRadius: BorderRadius.circular(50),
                              child: LinearProgressIndicator(
                                value: progress,
                                minHeight: 7,
                                color: AppColors.goldAccent,
                                backgroundColor:
                                    Colors.white.withValues(alpha: 0.28),
                              ),
                            ),
                          ],
                        ),
                      ),
                    ],
                  ),
                ),
                const SizedBox(height: 20),

                // 6. Accesos rápidos
                Card(
                  child: Column(
                    children: [
                      ListTile(
                        leading: const CircleAvatar(
                          backgroundColor: AppColors.mintSoft,
                          child: Icon(
                            Icons.favorite_rounded,
                            color: AppColors.forestGreen,
                          ),
                        ),
                        title: const Text(
                          'Mis favoritas',
                          style: TextStyle(fontWeight: FontWeight.w700),
                        ),
                        subtitle: Text('$favoritesCount recetas guardadas'),
                        trailing: const Icon(Icons.chevron_right_rounded),
                        onTap: () => context.go('/favorites'),
                      ),
                      const Divider(height: 1),
                      SwitchListTile(
                        secondary: const CircleAvatar(
                          backgroundColor: AppColors.mintSoft,
                          child: Icon(
                            Icons.notifications_outlined,
                            color: AppColors.forestGreen,
                          ),
                        ),
                        title: const Text(
                          'Recordatorios',
                          style: TextStyle(fontWeight: FontWeight.w700),
                        ),
                        subtitle: Text(
                          _remindersEnabled
                              ? 'Avisos de cocina activados'
                              : 'Avisos silenciados',
                        ),
                        value: _remindersEnabled,
                        activeThumbColor: Colors.white,
                        activeTrackColor: AppColors.forestGreen,
                        onChanged: (v) => setState(() => _remindersEnabled = v),
                      ),
                      const Divider(height: 1),
                      ListTile(
                        leading: const CircleAvatar(
                          backgroundColor: AppColors.mintSoft,
                          child: Icon(
                            Icons.edit_note_rounded,
                            color: AppColors.forestGreen,
                          ),
                        ),
                        title: const Text(
                          'Añadir receta propia',
                          style: TextStyle(fontWeight: FontWeight.w700),
                        ),
                        subtitle: const Text('Guarda tus recetas localmente'),
                        trailing: const Icon(Icons.chevron_right_rounded),
                        onTap: () {
                          if (user == null) {
                            context.push('/login');
                          } else {
                            context.push('/recipe-form');
                          }
                        },
                      ),
                    ],
                  ),
                ),
                const SizedBox(height: 24),

                // 7. Botón de sesión
                if (user != null)
                  OutlinedButton.icon(
                    onPressed: () async {
                      await auth.logout();
                    },
                    icon: const Icon(Icons.logout_rounded),
                    label: const Text('Cerrar sesión'),
                  )
                else
                  FilledButton.icon(
                    onPressed: () => context.push('/login'),
                    icon: const Icon(Icons.login_rounded),
                    label: const Text('Iniciar sesión / Registrarse'),
                  ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

class _StatColumn extends StatelessWidget {
  const _StatColumn({required this.value, required this.label});
  final String value;
  final String label;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        Text(
          value,
          style: Theme.of(context).textTheme.headlineMedium,
        ),
        const SizedBox(height: 2),
        Text(
          label,
          style: const TextStyle(fontSize: 12, color: AppColors.oliveText),
        ),
      ],
    );
  }
}

class _VerticalStatDivider extends StatelessWidget {
  const _VerticalStatDivider();

  @override
  Widget build(BuildContext context) {
    return Container(
      height: 36,
      width: 1,
      color: AppColors.warmBorder,
    );
  }
}

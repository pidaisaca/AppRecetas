import 'package:go_router/go_router.dart';

import '../screens/add_edit_recipe_screen.dart';
import '../screens/favorites_screen.dart';
import '../screens/home_screen.dart';
import '../screens/login_screen.dart';
import '../screens/main_shell_screen.dart';
import '../screens/profile_screen.dart';
import '../screens/recipe_detail_screen.dart';
import '../screens/search_screen.dart';

/// Configuración centralizada de rutas con `go_router`.
///
/// Equivalente en Kotlin/Compose: `Screen.kt` + `AppNavigation.kt` (`NavHost`).
/// - `StatefulShellRoute.indexedStack` conserva el estado de cada pestaña
///   (equivalente a `saveState = true` / `restoreState = true` en Compose).
/// - Las rutas `/recipe/:id`, `/recipe-form` y `/login` se muestran a pantalla
///   completa sin la barra inferior ni el rail lateral.
final GoRouter appRouter = GoRouter(
  initialLocation: '/home',
  routes: [
    StatefulShellRoute.indexedStack(
      builder: (context, state, navigationShell) {
        return MainShellScreen(navigationShell: navigationShell);
      },
      branches: [
        StatefulShellBranch(
          routes: [
            GoRoute(
              path: '/home',
              builder: (context, state) => const HomeScreen(),
            ),
          ],
        ),
        StatefulShellBranch(
          routes: [
            GoRoute(
              path: '/search',
              builder: (context, state) => const SearchScreen(),
            ),
          ],
        ),
        StatefulShellBranch(
          routes: [
            GoRoute(
              path: '/favorites',
              builder: (context, state) => const FavoritesScreen(),
            ),
          ],
        ),
        StatefulShellBranch(
          routes: [
            GoRoute(
              path: '/profile',
              builder: (context, state) => const ProfileScreen(),
            ),
          ],
        ),
      ],
    ),
    GoRoute(
      path: '/login',
      builder: (context, state) => const LoginScreen(),
    ),
    GoRoute(
      path: '/recipe/:id',
      builder: (context, state) {
        final id = state.pathParameters['id'] ?? '';
        return RecipeDetailScreen(recipeId: id);
      },
    ),
    GoRoute(
      path: '/recipe-form',
      builder: (context, state) => const AddEditRecipeScreen(),
    ),
    GoRoute(
      path: '/recipe-form/:id',
      builder: (context, state) {
        final id = state.pathParameters['id'];
        return AddEditRecipeScreen(recipeId: id);
      },
    ),
  ],
);

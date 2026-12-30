import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import 'config/app_router.dart';
import 'config/app_theme.dart';
import 'providers/auth_provider.dart';
import 'providers/recipe_provider.dart';
import 'repositories/recipe_repository.dart';

/// Punto de entrada multiplataforma de AppRecetas (Android, Web, Escritorio).
///
/// Equivalente en Kotlin/Compose: `MainActivity.kt` (`setContent { RecetasTheme { AppNavigation() } }`).
void main() {
  WidgetsFlutterBinding.ensureInitialized();
  runApp(const RecetasApp());
}

class RecetasApp extends StatelessWidget {
  const RecetasApp({super.key, this.repository});

  /// Permite inyectar un repositorio fake en tests unitarios o de widgets.
  final RecipeRepository? repository;

  @override
  Widget build(BuildContext context) {
    final repo = repository ?? RecipeRepository();

    return MultiProvider(
      providers: [
        ChangeNotifierProvider(create: (_) => AuthProvider(repo)),
        ChangeNotifierProxyProvider<AuthProvider, RecipeProvider>(
          create: (_) => RecipeProvider(repo),
          update: (_, auth, recipeProvider) {
            final provider = recipeProvider ?? RecipeProvider(repo);
            provider.syncGuestMode(!auth.isLoggedIn);
            return provider;
          },
        ),
      ],
      child: MaterialApp.router(
        title: 'Recetas · Multiplataforma',
        debugShowCheckedModeBanner: false,
        theme: AppTheme.lightTheme,
        routerConfig: appRouter,
      ),
    );
  }
}

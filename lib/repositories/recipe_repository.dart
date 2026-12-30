import '../models/recipe.dart';
import '../models/recipe_category.dart';
import '../models/user.dart';
import '../services/local_storage_service.dart';
import '../services/recipe_api_service.dart';
import '../services/security_utils.dart';

/// Resultado tipado para operaciones de autenticación (evita excepciones crudas en UI).
class AuthResult {
  const AuthResult.success(this.user) : errorMessage = null;
  const AuthResult.failure(this.errorMessage) : user = null;

  final AppUser? user;
  final String? errorMessage;

  bool get isSuccess => user != null;
}

/// Fuente única de verdad (Single Source of Truth) que combina:
/// - **TheMealDB API** para recetas, categorías e imágenes remotas.
/// - **LocalStorageService** para sesión, favoritos, búsquedas y recetas propias.
///
/// Equivalente directo a `data/RecipeRepository.kt` en Kotlin/Compose.
class RecipeRepository {
  RecipeRepository({
    RecipeApiService? apiService,
    LocalStorageService? storageService,
  })  : _api = apiService ?? RecipeApiService(),
        _storage = storageService ?? LocalStorageService();

  static const int maxRecipesForNormalUser = 5;
  static const int maxLoginAttempts = 3;
  static const int lockoutDurationMinutes = 5;

  final RecipeApiService _api;
  final LocalStorageService _storage;

  // ===========================================================================
  // CATEGORÍAS Y RECETAS
  // ===========================================================================

  Future<List<RecipeCategory>> getCategories() => _api.fetchCategories();

  Future<List<Recipe>> getRecipes({
    String query = '',
    String? category,
    required bool isGuest,
  }) async {
    final customRecipes = await _storage.loadCustomRecipes();

    final trimmedQuery = query.trim();
    List<Recipe> apiRecipes;
    if (trimmedQuery.isNotEmpty) {
      apiRecipes = await _api.searchRecipes(trimmedQuery);
    } else if (category != null && category.isNotEmpty) {
      apiRecipes = await _api.fetchRecipesByCategory(category);
    } else {
      apiRecipes = await _api.fetchInitialRecipes();
    }

    // Filtramos las recetas propias según búsqueda/categoría activa.
    final filteredCustom = customRecipes.where((r) {
      final matchesQuery = trimmedQuery.isEmpty ||
          r.name.toLowerCase().contains(trimmedQuery.toLowerCase()) ||
          r.category.toLowerCase().contains(trimmedQuery.toLowerCase());
      final matchesCat = category == null ||
          category.isEmpty ||
          r.category.toLowerCase() == category.toLowerCase();
      return matchesQuery && matchesCat;
    }).toList();

    final merged = [...filteredCustom, ...apiRecipes];
    if (isGuest) {
      return merged.where((r) => r.isGuestAllowed).toList();
    }
    return merged;
  }

  Future<Recipe?> getRecipeById(String id) async {
    // 1. Primero comprobamos si es una receta propia guardada localmente.
    final customRecipes = await _storage.loadCustomRecipes();
    for (final recipe in customRecipes) {
      if (recipe.id == id) return recipe;
    }
    // 2. Si no, consultamos el detalle completo en TheMealDB API.
    return _api.fetchRecipeById(id);
  }

  Future<List<Recipe>> getCustomRecipes() => _storage.loadCustomRecipes();

  Future<int> getUserCreatedRecipeCount(String userId) async {
    final customRecipes = await _storage.loadCustomRecipes();
    return customRecipes.where((r) => r.createdByUserId == userId).length;
  }

  Future<bool> canUserCreateRecipe(AppUser user) async {
    if (user.role.hasUnlimitedRecipes) return true;
    final count = await getUserCreatedRecipeCount(user.id);
    return count < maxRecipesForNormalUser;
  }

  Future<void> saveCustomRecipe(Recipe recipe) async {
    final list = List<Recipe>.from(await _storage.loadCustomRecipes());
    final index = list.indexWhere((r) => r.id == recipe.id);
    if (index >= 0) {
      list[index] = recipe;
    } else {
      list.insert(0, recipe);
    }
    await _storage.saveCustomRecipes(list);
  }

  Future<void> deleteCustomRecipe(String recipeId) async {
    final list = List<Recipe>.from(await _storage.loadCustomRecipes());
    list.removeWhere((r) => r.id == recipeId);
    await _storage.saveCustomRecipes(list);
  }

  // ===========================================================================
  // USUARIOS, LOGIN CON BLOQUEO Y SESIÓN
  // ===========================================================================

  Future<AppUser?> restoreSessionUser() async {
    final userId = await _storage.loadSessionUserId();
    if (userId == null) return null;
    final users = await _storage.loadUsers();
    for (final user in users) {
      if (user.id == userId) return user;
    }
    return null;
  }

  Future<AuthResult> login(String email, String password) async {
    final normalizedEmail = email.trim().toLowerCase();
    final users = List<AppUser>.from(await _storage.loadUsers());
    final index = users.indexWhere((u) => u.email.toLowerCase() == normalizedEmail);

    if (index < 0) {
      return const AuthResult.failure('Usuario no encontrado.');
    }

    final user = users[index];
    final now = DateTime.now().millisecondsSinceEpoch;

    // Verificación de bloqueo temporal por fuerza bruta (igual que en UT2).
    if (user.unblockTimeMillis > now) {
      final remainingMinutes = ((user.unblockTimeMillis - now) ~/ 60000) + 1;
      return AuthResult.failure(
        'Cuenta bloqueada por intentos fallidos. Intenta de nuevo en $remainingMinutes minuto(s).',
      );
    }

    final inputHash = SecurityUtils.hashPassword(password);
    if (user.passwordHash != inputHash) {
      final newAttempts = user.loginAttempts + 1;
      final unblockTime = newAttempts >= maxLoginAttempts
          ? now + (lockoutDurationMinutes * 60 * 1000)
          : 0;
      users[index] = user.copyWith(
        loginAttempts: newAttempts,
        unblockTimeMillis: unblockTime,
      );
      await _storage.saveUsers(users);

      if (newAttempts >= maxLoginAttempts) {
        return const AuthResult.failure(
          'Has superado el límite de 3 intentos fallidos. Cuenta bloqueada por 5 minutos.',
        );
      }
      return AuthResult.failure(
        'Contraseña incorrecta. Llevas $newAttempts de $maxLoginAttempts intentos.',
      );
    }

    // Login correcto: resetear intentos, persistir sesión y registrar auditoría.
    final resetUser = user.copyWith(loginAttempts: 0, unblockTimeMillis: 0);
    users[index] = resetUser;
    await _storage.saveUsers(users);
    await _storage.saveSessionUserId(resetUser.id);
    await _storage.appendLoginLog(resetUser.id);

    return AuthResult.success(resetUser);
  }

  Future<AuthResult> register({
    required String name,
    required String email,
    required String password,
    UserRole role = UserRole.usuarioNormal,
  }) async {
    final normalizedEmail = email.trim().toLowerCase();
    final users = List<AppUser>.from(await _storage.loadUsers());

    final exists = users.any((u) => u.email.toLowerCase() == normalizedEmail);
    if (exists) {
      return const AuthResult.failure('El correo electrónico ya está registrado.');
    }

    final newUser = AppUser(
      id: DateTime.now().millisecondsSinceEpoch.toString(),
      name: name.trim(),
      email: normalizedEmail,
      passwordHash: SecurityUtils.hashPassword(password),
      role: role,
    );

    users.add(newUser);
    await _storage.saveUsers(users);
    await _storage.saveSessionUserId(newUser.id);
    await _storage.appendLoginLog(newUser.id);

    return AuthResult.success(newUser);
  }

  Future<void> logout() => _storage.saveSessionUserId(null);

  // ===========================================================================
  // FAVORITOS Y BÚSQUEDAS RECIENTES
  // ===========================================================================

  Future<Set<String>> getFavoriteIds(String userId) =>
      _storage.loadFavoriteIds(userId);

  Future<bool> toggleFavorite(String userId, String recipeId) async {
    final favs = Set<String>.from(await _storage.loadFavoriteIds(userId));
    final added = favs.add(recipeId);
    if (!added) {
      favs.remove(recipeId);
    }
    await _storage.saveFavoriteIds(userId, favs);
    return added;
  }

  Future<List<String>> getRecentSearches() => _storage.loadRecentSearches();

  Future<void> saveRecentSearches(List<String> searches) =>
      _storage.saveRecentSearches(searches);
}

import 'dart:convert';
import 'package:shared_preferences/shared_preferences.dart';

import '../models/recipe.dart';
import '../models/user.dart';
import 'security_utils.dart';

/// Servicio de persistencia local multiplataforma basado en `shared_preferences`.
///
/// Funciona de manera idéntica en Android, Web (localStorage) y Windows.
/// Reemplaza el almacenamiento local de usuarios, favoritos, búsquedas recientes
/// y recetas propias que en la versión nativa residía en Room (`AppDatabase.kt`).
class LocalStorageService {
  static const String _usersKey = 'app_recetas_users_v1';
  static const String _sessionUserIdKey = 'app_recetas_current_user_id_v1';
  static const String _favoritesPrefix = 'app_recetas_favorites_';
  static const String _recentSearchesKey = 'app_recetas_recent_searches_v1';
  static const String _customRecipesKey = 'app_recetas_custom_recipes_v1';
  static const String _loginLogsKey = 'app_recetas_login_logs_v1';

  Future<SharedPreferences> get _prefs => SharedPreferences.getInstance();

  /// Recupera los usuarios almacenados; si es la primera ejecución,
  /// carga los mismos usuarios de ejemplo que `AppDatabase.seedDatabase`.
  Future<List<AppUser>> loadUsers() async {
    final prefs = await _prefs;
    final raw = prefs.getString(_usersKey);
    if (raw == null || raw.isEmpty) {
      final defaultUsers = _defaultSeedUsers();
      await saveUsers(defaultUsers);
      return defaultUsers;
    }

    try {
      final decoded = jsonDecode(raw) as List<dynamic>;
      final users = decoded
          .whereType<Map<String, dynamic>>()
          .map(AppUser.fromJson)
          .toList();
      if (users.isEmpty) {
        final defaultUsers = _defaultSeedUsers();
        await saveUsers(defaultUsers);
        return defaultUsers;
      }
      return users;
    } catch (_) {
      final defaultUsers = _defaultSeedUsers();
      await saveUsers(defaultUsers);
      return defaultUsers;
    }
  }

  Future<void> saveUsers(List<AppUser> users) async {
    final prefs = await _prefs;
    final encoded = jsonEncode(users.map((u) => u.toJson()).toList());
    await prefs.setString(_usersKey, encoded);
  }

  Future<String?> loadSessionUserId() async {
    final prefs = await _prefs;
    return prefs.getString(_sessionUserIdKey);
  }

  Future<void> saveSessionUserId(String? userId) async {
    final prefs = await _prefs;
    if (userId == null) {
      await prefs.remove(_sessionUserIdKey);
    } else {
      await prefs.setString(_sessionUserIdKey, userId);
    }
  }

  Future<void> appendLoginLog(String userId) async {
    final prefs = await _prefs;
    final logs = prefs.getStringList(_loginLogsKey) ?? <String>[];
    logs.add('$userId|${DateTime.now().millisecondsSinceEpoch}');
    if (logs.length > 50) {
      logs.removeRange(0, logs.length - 50);
    }
    await prefs.setStringList(_loginLogsKey, logs);
  }

  Future<Set<String>> loadFavoriteIds(String userId) async {
    final prefs = await _prefs;
    final list = prefs.getStringList('$_favoritesPrefix$userId') ?? const [];
    return list.toSet();
  }

  Future<void> saveFavoriteIds(String userId, Set<String> ids) async {
    final prefs = await _prefs;
    await prefs.setStringList('$_favoritesPrefix$userId', ids.toList());
  }

  Future<List<String>> loadRecentSearches() async {
    final prefs = await _prefs;
    return prefs.getStringList(_recentSearchesKey) ??
        const ['chicken', 'pasta', 'salmon'];
  }

  Future<void> saveRecentSearches(List<String> searches) async {
    final prefs = await _prefs;
    await prefs.setStringList(_recentSearchesKey, searches);
  }

  Future<List<Recipe>> loadCustomRecipes() async {
    final prefs = await _prefs;
    final raw = prefs.getString(_customRecipesKey);
    if (raw == null || raw.isEmpty) return const [];
    try {
      final decoded = jsonDecode(raw) as List<dynamic>;
      return decoded
          .whereType<Map<String, dynamic>>()
          .map(Recipe.fromJson)
          .toList();
    } catch (_) {
      return const [];
    }
  }

  Future<void> saveCustomRecipes(List<Recipe> recipes) async {
    final prefs = await _prefs;
    final encoded = jsonEncode(recipes.map((r) => r.toJson()).toList());
    await prefs.setString(_customRecipesKey, encoded);
  }

  List<AppUser> _defaultSeedUsers() {
    final defaultPassHash = SecurityUtils.hashPassword('1234');
    return [
      AppUser(
        id: '1',
        name: 'Lucía Martín',
        email: 'lucia@recetas.com',
        passwordHash: defaultPassHash,
        role: UserRole.usuarioPremium,
      ),
      AppUser(
        id: '2',
        name: 'Juan Normal',
        email: 'juan@recetas.com',
        passwordHash: defaultPassHash,
        role: UserRole.usuarioNormal,
      ),
      AppUser(
        id: '3',
        name: 'María Admin',
        email: 'maria@recetas.com',
        passwordHash: defaultPassHash,
        role: UserRole.admin,
      ),
    ];
  }
}

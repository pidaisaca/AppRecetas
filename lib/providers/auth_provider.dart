import 'package:flutter/foundation.dart';

import '../models/user.dart';
import '../repositories/recipe_repository.dart';

/// Provider de autenticación, sesión persistida, roles y favoritos.
///
/// Equivalente en Kotlin/Compose: la parte de `currentUser`, `favoriteIds`,
/// `login()`, `register()` y `logout()` de `RecipeViewModel` con `StateFlow`.
class AuthProvider extends ChangeNotifier {
  AuthProvider(this._repository) {
    _restoreSession();
  }

  final RecipeRepository _repository;

  AppUser? _currentUser;
  Set<String> _favoriteIds = {};
  int _createdRecipeCount = 0;
  bool _isRestoring = true;
  bool _isSubmitting = false;

  AppUser? get currentUser => _currentUser;
  bool get isLoggedIn => _currentUser != null;
  Set<String> get favoriteIds => Set.unmodifiable(_favoriteIds);
  int get createdRecipeCount => _createdRecipeCount;
  bool get isRestoring => _isRestoring;
  bool get isSubmitting => _isSubmitting;

  bool isFavorite(String recipeId) => _favoriteIds.contains(recipeId);

  Future<bool> canCreateRecipe() async {
    final user = _currentUser;
    if (user == null) return false;
    return _repository.canUserCreateRecipe(user);
  }

  Future<void> refreshCreatedRecipeCount() async {
    final user = _currentUser;
    if (user == null) {
      _createdRecipeCount = 0;
    } else {
      _createdRecipeCount = await _repository.getUserCreatedRecipeCount(user.id);
    }
    notifyListeners();
  }

  Future<void> _restoreSession() async {
    _isRestoring = true;
    notifyListeners();
    try {
      final user = await _repository.restoreSessionUser();
      _currentUser = user;
      if (user != null) {
        _favoriteIds = await _repository.getFavoriteIds(user.id);
        _createdRecipeCount = await _repository.getUserCreatedRecipeCount(user.id);
      }
    } finally {
      _isRestoring = false;
      notifyListeners();
    }
  }

  Future<String?> login(String email, String password) async {
    _isSubmitting = true;
    notifyListeners();
    try {
      final result = await _repository.login(email, password);
      if (result.isSuccess && result.user != null) {
        _currentUser = result.user;
        _favoriteIds = await _repository.getFavoriteIds(result.user!.id);
        _createdRecipeCount =
            await _repository.getUserCreatedRecipeCount(result.user!.id);
        return null;
      }
      return result.errorMessage ?? 'Error al iniciar sesión.';
    } finally {
      _isSubmitting = false;
      notifyListeners();
    }
  }

  Future<String?> register({
    required String name,
    required String email,
    required String password,
  }) async {
    _isSubmitting = true;
    notifyListeners();
    try {
      final result = await _repository.register(
        name: name,
        email: email,
        password: password,
      );
      if (result.isSuccess && result.user != null) {
        _currentUser = result.user;
        _favoriteIds = {};
        _createdRecipeCount = 0;
        return null;
      }
      return result.errorMessage ?? 'Error al registrarse.';
    } finally {
      _isSubmitting = false;
      notifyListeners();
    }
  }

  Future<void> logout() async {
    await _repository.logout();
    _currentUser = null;
    _favoriteIds = {};
    _createdRecipeCount = 0;
    notifyListeners();
  }

  Future<void> toggleFavorite(String recipeId) async {
    final user = _currentUser;
    if (user == null) return;
    final added = await _repository.toggleFavorite(user.id, recipeId);
    final updated = Set<String>.from(_favoriteIds);
    if (added) {
      updated.add(recipeId);
    } else {
      updated.remove(recipeId);
    }
    _favoriteIds = updated;
    notifyListeners();
  }
}

import 'package:flutter/foundation.dart';

import '../models/complexity.dart';
import '../models/recipe.dart';
import '../models/recipe_category.dart';
import '../repositories/recipe_repository.dart';

/// Provider reactivo para el catálogo de recetas, categorías, filtros reales,
/// detalle y CRUD de recetas propias.
///
/// Equivalente en Kotlin/Compose: `RecipeViewModel` con `StateFlow` + `viewModelScope`.
/// En Flutter, `notifyListeners()` provoca la reconstrucción solo de los widgets
/// que escuchan este provider mediante `context.watch<RecipeProvider>()` o `Consumer`.
class RecipeProvider extends ChangeNotifier {
  RecipeProvider(this._repository) {
    initialize();
  }

  final RecipeRepository _repository;

  List<RecipeCategory> _categories = [];
  List<Recipe> _recipes = [];
  List<Recipe> _allKnownRecipes = [];
  List<String> _recentSearches = [];

  String _searchQuery = '';
  String? _selectedCategory;
  int? _maxTimeMinutes;
  Complexity? _selectedDifficulty;
  bool _onlySeason = false;
  bool _onlyCustom = false;
  bool _isGuest = true;

  bool _isLoading = false;
  String? _errorMessage;

  List<RecipeCategory> get categories => List.unmodifiable(_categories);
  List<Recipe> get recipes => List.unmodifiable(filteredRecipes);
  List<Recipe> get allKnownRecipes => List.unmodifiable(_allKnownRecipes);
  List<String> get recentSearches => List.unmodifiable(_recentSearches);

  String get searchQuery => _searchQuery;
  String? get selectedCategory => _selectedCategory;
  int? get maxTimeMinutes => _maxTimeMinutes;
  Complexity? get selectedDifficulty => _selectedDifficulty;
  bool get onlySeason => _onlySeason;
  bool get onlyCustom => _onlyCustom;
  bool get isLoading => _isLoading;
  String? get errorMessage => _errorMessage;

  /// Filtros locales adicionales aplicados sobre los resultados reales de la API/local.
  /// En la versión Kotlin UT2 estos chips eran solo visuales; en Flutter son 100% reales.
  List<Recipe> get filteredRecipes {
    return _recipes.where((recipe) {
      if (_maxTimeMinutes != null && recipe.timeMinutes > _maxTimeMinutes!) {
        return false;
      }
      if (_selectedDifficulty != null && recipe.difficulty != _selectedDifficulty) {
        return false;
      }
      if (_onlySeason && !recipe.isSeason) {
        return false;
      }
      if (_onlyCustom && !recipe.isCustom) {
        return false;
      }
      return true;
    }).toList();
  }

  /// Receta destacada para el `HeroRecipeCard` de Inicio.
  Recipe? get heroRecipe {
    final list = filteredRecipes;
    if (list.isEmpty) return null;
    for (final r in list) {
      if (r.isChoiceOfWeek) return r;
    }
    return list.first;
  }

  Future<void> initialize() async {
    _recentSearches = await _repository.getRecentSearches();
    await Future.wait([
      loadCategories(),
      loadRecipes(),
    ]);
  }

  /// Sincroniza el modo invitado cuando cambia la sesión en `AuthProvider`.
  void syncGuestMode(bool isGuest) {
    if (_isGuest == isGuest) return;
    _isGuest = isGuest;
    loadRecipes();
  }

  Future<void> loadCategories() async {
    try {
      _categories = await _repository.getCategories();
      notifyListeners();
    } catch (_) {
      // Si fallan categorías se mantiene la lista actual; loadRecipes muestra el error principal.
    }
  }

  Future<void> loadRecipes() async {
    _isLoading = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final result = await _repository.getRecipes(
        query: _searchQuery,
        category: _selectedCategory,
        isGuest: _isGuest,
      );
      _recipes = result;
      _mergeIntoKnownCache(result);
    } catch (e) {
      _errorMessage = e.toString();
      // Fallback amable: mostrar recetas propias locales aunque falle la red.
      final custom = await _repository.getCustomRecipes();
      if (custom.isNotEmpty) {
        _recipes = _isGuest ? custom.where((r) => r.isGuestAllowed).toList() : custom;
        _mergeIntoKnownCache(custom);
      }
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  Future<Recipe?> loadRecipeDetail(String id) async {
    final detail = await _repository.getRecipeById(id);
    if (detail != null) {
      _mergeIntoKnownCache([detail]);
      notifyListeners();
    }
    return detail;
  }

  /// Resuelve las recetas favoritas conocidas; si alguna falta en caché, la pide a la API.
  Future<List<Recipe>> resolveFavoriteRecipes(Set<String> favoriteIds) async {
    final resolved = <Recipe>[];
    for (final id in favoriteIds) {
      Recipe? match;
      for (final r in _allKnownRecipes) {
        if (r.id == id) {
          match = r;
          break;
        }
      }
      match ??= await _repository.getRecipeById(id);
      if (match != null) {
        resolved.add(match);
      }
    }
    _mergeIntoKnownCache(resolved);
    return resolved;
  }

  Future<void> search(String query) async {
    _searchQuery = query;
    if (query.trim().length >= 2) {
      await _addRecentSearch(query.trim());
    }
    await loadRecipes();
  }

  Future<void> clearSearch() async {
    _searchQuery = '';
    await loadRecipes();
  }

  Future<void> selectCategory(String? categoryName) async {
    _selectedCategory = (_selectedCategory == categoryName) ? null : categoryName;
    await loadRecipes();
  }

  void setMaxTimeFilter(int? minutes) {
    _maxTimeMinutes = (_maxTimeMinutes == minutes) ? null : minutes;
    notifyListeners();
  }

  void setDifficultyFilter(Complexity? difficulty) {
    _selectedDifficulty = (_selectedDifficulty == difficulty) ? null : difficulty;
    notifyListeners();
  }

  void toggleSeasonFilter() {
    _onlySeason = !_onlySeason;
    notifyListeners();
  }

  void toggleCustomFilter() {
    _onlyCustom = !_onlyCustom;
    notifyListeners();
  }

  void resetFilters() {
    _maxTimeMinutes = null;
    _selectedDifficulty = null;
    _onlySeason = false;
    _onlyCustom = false;
    notifyListeners();
  }

  Future<void> clearRecentSearches() async {
    _recentSearches = [];
    await _repository.saveRecentSearches(_recentSearches);
    notifyListeners();
  }

  Future<void> _addRecentSearch(String term) async {
    final list = List<String>.from(_recentSearches);
    list.removeWhere((e) => e.toLowerCase() == term.toLowerCase());
    list.insert(0, term);
    if (list.length > 6) {
      list.removeRange(6, list.length);
    }
    _recentSearches = list;
    await _repository.saveRecentSearches(list);
  }

  // ===========================================================================
  // CRUD DE RECETAS PROPIAS
  // ===========================================================================

  Future<void> saveCustomRecipe(Recipe recipe) async {
    await _repository.saveCustomRecipe(recipe);
    _mergeIntoKnownCache([recipe]);
    await loadRecipes();
  }

  Future<void> deleteCustomRecipe(String recipeId) async {
    await _repository.deleteCustomRecipe(recipeId);
    _allKnownRecipes.removeWhere((r) => r.id == recipeId);
    _recipes.removeWhere((r) => r.id == recipeId);
    notifyListeners();
  }

  void _mergeIntoKnownCache(List<Recipe> incoming) {
    final map = <String, Recipe>{
      for (final r in _allKnownRecipes) r.id: r,
    };
    for (final r in incoming) {
      map[r.id] = r;
    }
    _allKnownRecipes = map.values.toList();
  }
}

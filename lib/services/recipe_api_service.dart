import 'dart:async';
import 'dart:convert';
import 'package:http/http.dart' as http;

import '../models/recipe.dart';
import '../models/recipe_category.dart';

/// Excepción controlada para errores de red o respuestas inválidas de la API.
class RecipeApiException implements Exception {
  RecipeApiException(this.message);
  final String message;

  @override
  String toString() => message;
}

/// Cliente HTTP para la API pública gratuita TheMealDB (sin clave de API).
///
/// Equivalente en la arquitectura nativa: reemplaza las consultas de lectura
/// de `RecipeDao` y `CategoryDao` en Room, añadiendo además imágenes reales.
/// Todas las llamadas se ejecutan de forma asíncrona (`async`/`await`) fuera
/// de los métodos `build()` de los widgets.
class RecipeApiService {
  RecipeApiService({http.Client? client}) : _client = client ?? http.Client();

  static const String _baseUrl = 'https://www.themealdb.com/api/json/v1/1';
  static const Duration _timeout = Duration(seconds: 12);

  final http.Client _client;

  /// Obtiene todas las categorías con sus miniaturas remotas.
  Future<List<RecipeCategory>> fetchCategories() async {
    final data = await _getJson('/categories.php');
    final list = (data['categories'] as List<dynamic>?) ?? const [];
    return list
        .whereType<Map<String, dynamic>>()
        .map(RecipeCategory.fromTheMealDb)
        .toList();
  }

  /// Carga un catálogo inicial variado de recetas completas desde TheMealDB.
  Future<List<Recipe>> fetchInitialRecipes() async {
    final data = await _getJson('/search.php?s=');
    final list = (data['meals'] as List<dynamic>?) ?? const [];
    final recipes = <Recipe>[];

    for (var i = 0; i < list.length; i++) {
      final raw = list[i];
      if (raw is Map<String, dynamic>) {
        recipes.add(
          Recipe.fromTheMealDb(
            raw,
            // La primera receta destacada actúa como "Elección de la semana".
            forceChoiceOfWeek: i == 0,
          ),
        );
      }
    }
    return recipes;
  }

  /// Busca recetas por nombre/palabra clave en tiempo real.
  Future<List<Recipe>> searchRecipes(String query) async {
    final encoded = Uri.encodeQueryComponent(query.trim());
    final data = await _getJson('/search.php?s=$encoded');
    final list = (data['meals'] as List<dynamic>?) ?? const [];
    return list
        .whereType<Map<String, dynamic>>()
        .map(Recipe.fromTheMealDb)
        .toList();
  }

  /// Filtra recetas por nombre de categoría (devuelve resumen con imagen).
  Future<List<Recipe>> fetchRecipesByCategory(String categoryName) async {
    final encoded = Uri.encodeQueryComponent(categoryName.trim());
    final data = await _getJson('/filter.php?c=$encoded');
    final list = (data['meals'] as List<dynamic>?) ?? const [];
    return list
        .whereType<Map<String, dynamic>>()
        .map((json) => Recipe.fromTheMealDbSummary(json, category: categoryName))
        .toList();
  }

  /// Obtiene el detalle completo (ingredientes, pasos, vídeo) de una receta.
  Future<Recipe?> fetchRecipeById(String id) async {
    final encoded = Uri.encodeQueryComponent(id.trim());
    final data = await _getJson('/lookup.php?i=$encoded');
    final list = (data['meals'] as List<dynamic>?) ?? const [];
    if (list.isEmpty) return null;
    final first = list.first;
    if (first is! Map<String, dynamic>) return null;
    return Recipe.fromTheMealDb(first);
  }

  Future<Map<String, dynamic>> _getJson(String path) async {
    final uri = Uri.parse('$_baseUrl$path');
    try {
      final response = await _client.get(uri).timeout(_timeout);
      if (response.statusCode != 200) {
        throw RecipeApiException(
          'El servidor respondió con código ${response.statusCode}.',
        );
      }
      final decoded = jsonDecode(response.body);
      if (decoded is! Map<String, dynamic>) {
        throw RecipeApiException('Formato de respuesta inesperado.');
      }
      return decoded;
    } on TimeoutException {
      throw RecipeApiException(
        'Tiempo de espera agotado al conectar con TheMealDB.',
      );
    } on RecipeApiException {
      rethrow;
    } catch (_) {
      throw RecipeApiException(
        'No se pudieron cargar las recetas. Comprueba tu conexión a internet.',
      );
    }
  }
}

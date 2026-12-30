import 'complexity.dart';
import 'ingredient.dart';
import 'recipe_step.dart';

/// Modelo de dominio unificado para recetas procedentes de TheMealDB API
/// y recetas propias almacenadas en `shared_preferences`.
///
/// Equivalente a `Recipe` (`model/Recipe.kt`) en la versión nativa.
class Recipe {
  const Recipe({
    required this.id,
    required this.name,
    required this.category,
    this.area = 'Internacional',
    required this.timeMinutes,
    required this.difficulty,
    this.servings = 2,
    this.imageUrl,
    this.youtubeUrl,
    this.ingredients = const [],
    this.steps = const [],
    this.tags = const [],
    this.isGuestAllowed = true,
    this.isSeason = false,
    this.isChoiceOfWeek = false,
    this.isCustom = false,
    this.createdByUserId,
  });

  final String id;
  final String name;
  final String category;
  final String area;
  final int timeMinutes;
  final Complexity difficulty;
  final int servings;
  final String? imageUrl;
  final String? youtubeUrl;
  final List<Ingredient> ingredients;
  final List<RecipeStep> steps;
  final List<String> tags;
  final bool isGuestAllowed;
  final bool isSeason;
  final bool isChoiceOfWeek;
  final bool isCustom;
  final String? createdByUserId;

  /// True cuando la receta solo trae resumen (`/filter.php`) y requiere `/lookup.php`.
  bool get isSummaryOnly => ingredients.isEmpty && steps.isEmpty && !isCustom;

  /// Convierte una respuesta completa de TheMealDB (`/search.php` o `/lookup.php`).
  factory Recipe.fromTheMealDb(
    Map<String, dynamic> json, {
    String? fallbackCategory,
    bool forceChoiceOfWeek = false,
  }) {
    final id = (json['idMeal'] as String?) ?? '';
    final ingredients = <Ingredient>[];

    // TheMealDB entrega hasta 20 pares strIngredientN / strMeasureN.
    for (var i = 1; i <= 20; i++) {
      final rawName = (json['strIngredient$i'] as String?)?.trim() ?? '';
      final rawMeasure = (json['strMeasure$i'] as String?)?.trim() ?? '';
      if (rawName.isNotEmpty) {
        ingredients.add(
          Ingredient(
            name: rawName,
            measure: rawMeasure.isNotEmpty ? rawMeasure : 'Al gusto',
          ),
        );
      }
    }

    final rawInstructions = (json['strInstructions'] as String?)?.trim() ?? '';
    final steps = _parseInstructions(rawInstructions);

    // Estimación determinista de tiempo, dificultad y raciones según complejidad real.
    final numericId = int.tryParse(id) ?? 0;
    final estimatedTime = _estimateMinutes(ingredients.length, steps.length, numericId);
    final difficulty = _estimateDifficulty(ingredients.length, steps.length);
    final rawTags = (json['strTags'] as String?)?.trim() ?? '';
    final tags = rawTags
        .split(',')
        .map((t) => t.trim())
        .where((t) => t.isNotEmpty)
        .toList();

    final category = ((json['strCategory'] as String?)?.trim().isNotEmpty == true)
        ? (json['strCategory'] as String).trim()
        : (fallbackCategory ?? 'General');

    return Recipe(
      id: id,
      name: (json['strMeal'] as String?)?.trim() ?? 'Receta sin nombre',
      category: category,
      area: ((json['strArea'] as String?)?.trim().isNotEmpty == true)
          ? (json['strArea'] as String).trim()
          : 'Internacional',
      timeMinutes: estimatedTime,
      difficulty: difficulty,
      servings: (numericId % 3 == 0) ? 4 : 2,
      imageUrl: json['strMealThumb'] as String?,
      youtubeUrl: ((json['strYoutube'] as String?)?.trim().isNotEmpty == true)
          ? (json['strYoutube'] as String).trim()
          : null,
      ingredients: ingredients,
      steps: steps,
      tags: tags,
      // Marcamos 1 de cada 5 recetas como exclusiva para usuarios registrados
      // para conservar la lógica de modo invitado de la versión UT2.
      isGuestAllowed: numericId == 0 ? true : (numericId % 5 != 0),
      isSeason: numericId % 3 == 1,
      isChoiceOfWeek: forceChoiceOfWeek,
      isCustom: false,
    );
  }

  /// Convierte un item resumido de `/filter.php?c=...`.
  factory Recipe.fromTheMealDbSummary(
    Map<String, dynamic> json, {
    required String category,
  }) {
    final id = (json['idMeal'] as String?) ?? '';
    final numericId = int.tryParse(id) ?? 0;
    final estimatedTime = 15 + ((numericId % 4) * 10); // 15, 25, 35, 45 min
    final difficulty = switch (numericId % 3) {
      0 => Complexity.facil,
      1 => Complexity.media,
      _ => Complexity.avanzada,
    };

    return Recipe(
      id: id,
      name: (json['strMeal'] as String?)?.trim() ?? 'Receta sin nombre',
      category: category,
      timeMinutes: estimatedTime,
      difficulty: difficulty,
      servings: (numericId % 2 == 0) ? 2 : 4,
      imageUrl: json['strMealThumb'] as String?,
      isGuestAllowed: numericId == 0 ? true : (numericId % 5 != 0),
      isSeason: numericId % 3 == 1,
      isCustom: false,
    );
  }

  factory Recipe.fromJson(Map<String, dynamic> json) {
    final rawIngredients = (json['ingredients'] as List<dynamic>?) ?? const [];
    final rawSteps = (json['steps'] as List<dynamic>?) ?? const [];
    final rawTags = (json['tags'] as List<dynamic>?) ?? const [];

    return Recipe(
      id: (json['id'] as String?) ?? '',
      name: (json['name'] as String?) ?? '',
      category: (json['category'] as String?) ?? 'General',
      area: (json['area'] as String?) ?? 'Casera',
      timeMinutes: (json['timeMinutes'] as num?)?.toInt() ?? 25,
      difficulty: Complexity.fromString((json['difficulty'] as String?) ?? 'Fácil'),
      servings: (json['servings'] as num?)?.toInt() ?? 2,
      imageUrl: json['imageUrl'] as String?,
      youtubeUrl: json['youtubeUrl'] as String?,
      ingredients: rawIngredients
          .whereType<Map<String, dynamic>>()
          .map(Ingredient.fromJson)
          .toList(),
      steps: rawSteps
          .whereType<Map<String, dynamic>>()
          .map(RecipeStep.fromJson)
          .toList(),
      tags: rawTags.map((e) => e.toString()).toList(),
      isGuestAllowed: (json['isGuestAllowed'] as bool?) ?? true,
      isSeason: (json['isSeason'] as bool?) ?? false,
      isChoiceOfWeek: (json['isChoiceOfWeek'] as bool?) ?? false,
      isCustom: (json['isCustom'] as bool?) ?? false,
      createdByUserId: json['createdByUserId'] as String?,
    );
  }

  Map<String, dynamic> toJson() => {
        'id': id,
        'name': name,
        'category': category,
        'area': area,
        'timeMinutes': timeMinutes,
        'difficulty': difficulty.label,
        'servings': servings,
        'imageUrl': imageUrl,
        'youtubeUrl': youtubeUrl,
        'ingredients': ingredients.map((e) => e.toJson()).toList(),
        'steps': steps.map((e) => e.toJson()).toList(),
        'tags': tags,
        'isGuestAllowed': isGuestAllowed,
        'isSeason': isSeason,
        'isChoiceOfWeek': isChoiceOfWeek,
        'isCustom': isCustom,
        'createdByUserId': createdByUserId,
      };

  Recipe copyWith({
    String? id,
    String? name,
    String? category,
    String? area,
    int? timeMinutes,
    Complexity? difficulty,
    int? servings,
    String? imageUrl,
    String? youtubeUrl,
    List<Ingredient>? ingredients,
    List<RecipeStep>? steps,
    List<String>? tags,
    bool? isGuestAllowed,
    bool? isSeason,
    bool? isChoiceOfWeek,
    bool? isCustom,
    String? createdByUserId,
  }) {
    return Recipe(
      id: id ?? this.id,
      name: name ?? this.name,
      category: category ?? this.category,
      area: area ?? this.area,
      timeMinutes: timeMinutes ?? this.timeMinutes,
      difficulty: difficulty ?? this.difficulty,
      servings: servings ?? this.servings,
      imageUrl: imageUrl ?? this.imageUrl,
      youtubeUrl: youtubeUrl ?? this.youtubeUrl,
      ingredients: ingredients ?? this.ingredients,
      steps: steps ?? this.steps,
      tags: tags ?? this.tags,
      isGuestAllowed: isGuestAllowed ?? this.isGuestAllowed,
      isSeason: isSeason ?? this.isSeason,
      isChoiceOfWeek: isChoiceOfWeek ?? this.isChoiceOfWeek,
      isCustom: isCustom ?? this.isCustom,
      createdByUserId: createdByUserId ?? this.createdByUserId,
    );
  }

  static List<RecipeStep> _parseInstructions(String raw) {
    if (raw.isEmpty) return const [];
    final normalized = raw.replaceAll('\r\n', '\n').replaceAll('\r', '\n');
    final chunks = normalized
        .split(RegExp(r'\n+'))
        .map((line) => line.replaceFirst(RegExp(r'^(step\s*\d+[:.\s-]*|\d+[.)]\s*)', caseSensitive: false), '').trim())
        .where((line) => line.length > 8)
        .toList();

    if (chunks.isEmpty) {
      return [RecipeStep(stepNumber: 1, title: 'Preparación', description: raw)];
    }

    return [
      for (var i = 0; i < chunks.length; i++)
        RecipeStep(
          stepNumber: i + 1,
          title: 'Paso ${i + 1}',
          description: chunks[i],
        ),
    ];
  }

  static int _estimateMinutes(int ingredientCount, int stepCount, int numericId) {
    if (ingredientCount == 0 && stepCount == 0) {
      return 20 + ((numericId % 4) * 10);
    }
    final raw = 10 + (ingredientCount * 2) + (stepCount * 4);
    if (raw <= 15) return 15;
    if (raw <= 25) return 25;
    if (raw <= 30) return 30;
    if (raw <= 45) return 45;
    return 60;
  }

  static Complexity _estimateDifficulty(int ingredientCount, int stepCount) {
    final score = ingredientCount + (stepCount * 2);
    if (score <= 16) return Complexity.facil;
    if (score <= 26) return Complexity.media;
    return Complexity.avanzada;
  }
}

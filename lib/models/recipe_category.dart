/// Categoría gastronómica obtenida desde TheMealDB (`/categories.php`).
/// Equivalente a `Category` (`model/Category.kt`).
class RecipeCategory {
  const RecipeCategory({
    required this.id,
    required this.name,
    this.imageUrl,
    this.description,
  });

  final String id;
  final String name;
  final String? imageUrl;
  final String? description;

  factory RecipeCategory.fromTheMealDb(Map<String, dynamic> json) {
    return RecipeCategory(
      id: (json['idCategory'] as String?) ?? '',
      name: (json['strCategory'] as String?) ?? '',
      imageUrl: json['strCategoryThumb'] as String?,
      description: json['strCategoryDescription'] as String?,
    );
  }
}

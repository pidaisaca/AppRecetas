/// Paso individual de preparación de una receta.
/// Equivalente a `Steps` (`model/Steps.kt`).
class RecipeStep {
  const RecipeStep({
    required this.stepNumber,
    required this.title,
    required this.description,
  });

  final int stepNumber;
  final String title;
  final String description;

  factory RecipeStep.fromJson(Map<String, dynamic> json) {
    return RecipeStep(
      stepNumber: (json['stepNumber'] as num?)?.toInt() ?? 1,
      title: (json['title'] as String?) ?? 'Paso',
      description: (json['description'] as String?) ?? '',
    );
  }

  Map<String, dynamic> toJson() => {
        'stepNumber': stepNumber,
        'title': title,
        'description': description,
      };
}

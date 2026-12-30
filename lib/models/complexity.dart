/// Nivel de dificultad de una receta.
/// Equivalente al enum `Complexity` en Kotlin (`model/Complexity.kt`).
enum Complexity {
  facil('Fácil'),
  media('Media'),
  avanzada('Avanzada');

  const Complexity(this.label);
  final String label;

  static Complexity fromString(String value) {
    final normalized = value.trim().toLowerCase();
    switch (normalized) {
      case 'fácil':
      case 'facil':
        return Complexity.facil;
      case 'media':
        return Complexity.media;
      case 'avanzada':
      case 'difícil':
      case 'dificil':
        return Complexity.avanzada;
      default:
        return Complexity.facil;
    }
  }
}

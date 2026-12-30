import 'package:material_ui/material_ui.dart';

/// Paleta de colores y tema Material 3 portados fielmente desde la versión
/// nativa Kotlin/Jetpack Compose (`Color.kt` y `Theme.kt`).
///
/// Equivalencia en Compose: `RecetasTheme` + `LightColorScheme` / `DarkColorScheme`.
class AppColors {
  AppColors._();

  // Verdes principales (identidad Figma)
  static const Color forestGreen = Color(0xFF2D5A43);
  static const Color darkForestGreen = Color(0xFF1E3D2D);
  static const Color sageGreen = Color(0xFF4A7C59);
  static const Color mintSoft = Color(0xFFD8E8DD);

  // Fondos y superficies cálidas
  static const Color warmCream = Color(0xFFF7F4EB);
  static const Color warmCard = Color(0xFFFFFFFF);
  static const Color warmCardVariant = Color(0xFFF2EFE6);
  static const Color warmBorder = Color(0xFFE0DACB);

  // Textos
  static const Color charcoalText = Color(0xFF1F241E);
  static const Color oliveText = Color(0xFF525A4D);
  static const Color subtleText = Color(0xFF8A9386);

  // Acentos
  static const Color goldAccent = Color(0xFFE5A93C);
  static const Color peachAvatar = Color(0xFFF7DFD3);
  static const Color peachAvatarText = Color(0xFFC87050);
}

class AppTheme {
  AppTheme._();

  static ThemeData get lightTheme {
    const colorScheme = ColorScheme.light(
      primary: AppColors.forestGreen,
      onPrimary: Colors.white,
      primaryContainer: AppColors.mintSoft,
      onPrimaryContainer: AppColors.darkForestGreen,
      secondary: AppColors.sageGreen,
      onSecondary: Colors.white,
      secondaryContainer: AppColors.warmCardVariant,
      onSecondaryContainer: AppColors.charcoalText,
      tertiary: AppColors.goldAccent,
      onTertiary: Colors.black,
      surface: AppColors.warmCard,
      onSurface: AppColors.charcoalText,
      surfaceContainerHighest: AppColors.warmCardVariant,
      onSurfaceVariant: AppColors.oliveText,
      outline: AppColors.warmBorder,
    );

    return ThemeData(
      useMaterial3: true,
      colorScheme: colorScheme,
      scaffoldBackgroundColor: AppColors.warmCream,
      appBarTheme: const AppBarTheme(
        backgroundColor: AppColors.warmCream,
        foregroundColor: AppColors.charcoalText,
        elevation: 0,
        scrolledUnderElevation: 0,
      ),
      cardTheme: CardThemeData(
        color: AppColors.warmCard,
        elevation: 1.5,
        shadowColor: Colors.black.withValues(alpha: 0.08),
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(20),
        ),
      ),
      navigationBarTheme: NavigationBarThemeData(
        backgroundColor: Colors.white,
        elevation: 6,
        indicatorColor: AppColors.mintSoft,
        labelTextStyle: WidgetStateProperty.resolveWith((states) {
          final isSelected = states.contains(WidgetState.selected);
          return TextStyle(
            fontSize: 12,
            fontWeight: isSelected ? FontWeight.w700 : FontWeight.w500,
            color: isSelected ? AppColors.forestGreen : AppColors.oliveText,
          );
        }),
        iconTheme: WidgetStateProperty.resolveWith((states) {
          final isSelected = states.contains(WidgetState.selected);
          return IconThemeData(
            color: isSelected ? AppColors.forestGreen : AppColors.oliveText,
          );
        }),
      ),
      navigationRailTheme: const NavigationRailThemeData(
        backgroundColor: Colors.white,
        indicatorColor: AppColors.mintSoft,
        selectedIconTheme: IconThemeData(color: AppColors.forestGreen),
        unselectedIconTheme: IconThemeData(color: AppColors.oliveText),
        selectedLabelTextStyle: TextStyle(
          color: AppColors.forestGreen,
          fontWeight: FontWeight.w700,
        ),
        unselectedLabelTextStyle: TextStyle(
          color: AppColors.oliveText,
          fontWeight: FontWeight.w500,
        ),
      ),
      chipTheme: ChipThemeData(
        backgroundColor: AppColors.warmCardVariant,
        selectedColor: AppColors.forestGreen,
        labelStyle: const TextStyle(color: AppColors.charcoalText),
        secondaryLabelStyle: const TextStyle(color: Colors.white),
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(50),
        ),
        side: const BorderSide(color: AppColors.warmBorder),
      ),
      inputDecorationTheme: InputDecorationTheme(
        filled: true,
        fillColor: Colors.white,
        contentPadding: const EdgeInsets.symmetric(horizontal: 18, vertical: 14),
        border: OutlineInputBorder(
          borderRadius: BorderRadius.circular(16),
          borderSide: const BorderSide(color: AppColors.warmBorder),
        ),
        enabledBorder: OutlineInputBorder(
          borderRadius: BorderRadius.circular(16),
          borderSide: const BorderSide(color: AppColors.warmBorder),
        ),
        focusedBorder: OutlineInputBorder(
          borderRadius: BorderRadius.circular(16),
          borderSide: const BorderSide(color: AppColors.forestGreen, width: 1.6),
        ),
      ),
      elevatedButtonTheme: ElevatedButtonThemeData(
        style: ElevatedButton.styleFrom(
          backgroundColor: AppColors.forestGreen,
          foregroundColor: Colors.white,
          shape: const StadiumBorder(),
          padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 14),
          textStyle: const TextStyle(fontWeight: FontWeight.w700, fontSize: 15),
        ),
      ),
      filledButtonTheme: FilledButtonThemeData(
        style: FilledButton.styleFrom(
          backgroundColor: AppColors.forestGreen,
          foregroundColor: Colors.white,
          shape: const StadiumBorder(),
          padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 14),
          textStyle: const TextStyle(fontWeight: FontWeight.w700, fontSize: 15),
        ),
      ),
      outlinedButtonTheme: OutlinedButtonThemeData(
        style: OutlinedButton.styleFrom(
          foregroundColor: AppColors.forestGreen,
          side: const BorderSide(color: AppColors.forestGreen),
          shape: const StadiumBorder(),
          padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 14),
        ),
      ),
      textTheme: const TextTheme(
        headlineMedium: TextStyle(
          fontFamily: 'Georgia',
          fontSize: 26,
          fontWeight: FontWeight.bold,
          color: AppColors.charcoalText,
        ),
        titleLarge: TextStyle(
          fontFamily: 'Georgia',
          fontSize: 20,
          fontWeight: FontWeight.bold,
          color: AppColors.charcoalText,
        ),
        titleMedium: TextStyle(
          fontSize: 16,
          fontWeight: FontWeight.w700,
          color: AppColors.charcoalText,
        ),
        bodyLarge: TextStyle(
          fontSize: 15,
          color: AppColors.charcoalText,
        ),
        bodyMedium: TextStyle(
          fontSize: 14,
          color: AppColors.oliveText,
        ),
        labelLarge: TextStyle(
          fontSize: 13,
          fontWeight: FontWeight.w600,
        ),
      ),
    );
  }
}

import 'package:flutter_test/flutter_test.dart';
import 'package:recetas/models/complexity.dart';
import 'package:recetas/models/recipe.dart';
import 'package:recetas/models/recipe_category.dart';
import 'package:recetas/models/user.dart';
import 'package:recetas/repositories/recipe_repository.dart';
import 'package:recetas/services/local_storage_service.dart';
import 'package:recetas/services/recipe_api_service.dart';
import 'package:recetas/services/security_utils.dart';
import 'package:recetas/main.dart';
import 'package:shared_preferences/shared_preferences.dart';

class _FakeRecipeApiService extends RecipeApiService {
  @override
  Future<List<RecipeCategory>> fetchCategories() async => const [
        RecipeCategory(id: '1', name: 'Seafood'),
        RecipeCategory(id: '2', name: 'Pasta'),
      ];

  @override
  Future<List<Recipe>> fetchInitialRecipes() async => const [
        Recipe(
          id: '52772',
          name: 'Teriyaki Chicken Casserole',
          category: 'Chicken',
          timeMinutes: 30,
          difficulty: Complexity.facil,
          servings: 4,
          isGuestAllowed: true,
          isChoiceOfWeek: true,
        ),
        Recipe(
          id: '52775',
          name: 'Vegan Lasagna',
          category: 'Pasta',
          timeMinutes: 45,
          difficulty: Complexity.media,
          servings: 4,
          isGuestAllowed: false,
        ),
      ];

  @override
  Future<List<Recipe>> searchRecipes(String query) async {
    final all = await fetchInitialRecipes();
    return all
        .where((r) => r.name.toLowerCase().contains(query.toLowerCase()))
        .toList();
  }

  @override
  Future<List<Recipe>> fetchRecipesByCategory(String categoryName) async {
    final all = await fetchInitialRecipes();
    return all
        .where((r) => r.category.toLowerCase() == categoryName.toLowerCase())
        .toList();
  }

  @override
  Future<Recipe?> fetchRecipeById(String id) async {
    final all = await fetchInitialRecipes();
    for (final r in all) {
      if (r.id == id) return r;
    }
    return null;
  }
}

void main() {
  setUp(() {
    SharedPreferences.setMockInitialValues({});
  });

  test('SecurityUtils genera hashes SHA-256 consistentes', () {
    final h1 = SecurityUtils.hashPassword('1234');
    final h2 = SecurityUtils.hashPassword('1234');
    final h3 = SecurityUtils.hashPassword('otra');
    expect(h1, equals(h2));
    expect(h1, isNot(equals(h3)));
    expect(h1.length, 64);
  });

  test('Recipe.fromTheMealDb mapea ingredientes y pasos correctamente', () {
    final recipe = Recipe.fromTheMealDb({
      'idMeal': '52772',
      'strMeal': 'Teriyaki Chicken',
      'strCategory': 'Chicken',
      'strArea': 'Japanese',
      'strInstructions': 'Marinate chicken.\nCook until tender.',
      'strIngredient1': 'Chicken',
      'strMeasure1': '500g',
      'strIngredient2': 'Soy sauce',
      'strMeasure2': '3 tbsp',
      'strIngredient3': '',
      'strTags': 'Dinner,Asian',
    });

    expect(recipe.id, '52772');
    expect(recipe.ingredients.length, 2);
    expect(recipe.steps.length, 2);
    expect(recipe.tags, ['Dinner', 'Asian']);
  });

  test('RecipeRepository bloquea cuenta tras 3 intentos fallidos', () async {
    final repo = RecipeRepository(
      apiService: _FakeRecipeApiService(),
      storageService: LocalStorageService(),
    );

    final r1 = await repo.login('lucia@recetas.com', 'mal1');
    expect(r1.isSuccess, isFalse);
    expect(r1.errorMessage, contains('1 de 3'));

    final r2 = await repo.login('lucia@recetas.com', 'mal2');
    expect(r2.isSuccess, isFalse);
    expect(r2.errorMessage, contains('2 de 3'));

    final r3 = await repo.login('lucia@recetas.com', 'mal3');
    expect(r3.isSuccess, isFalse);
    expect(r3.errorMessage, contains('bloqueada'));

    final rBlocked = await repo.login('lucia@recetas.com', '1234');
    expect(rBlocked.isSuccess, isFalse);
    expect(rBlocked.errorMessage, contains('bloqueada'));
  });

  test('RecipeRepository limita a 5 recetas para usuario normal', () async {
    final repo = RecipeRepository(
      apiService: _FakeRecipeApiService(),
      storageService: LocalStorageService(),
    );
    final auth = await repo.login('juan@recetas.com', '1234');
    expect(auth.isSuccess, isTrue);
    final user = auth.user!;
    expect(user.role, UserRole.usuarioNormal);

    for (var i = 0; i < 5; i++) {
      await repo.saveCustomRecipe(
        Recipe(
          id: 'custom_$i',
          name: 'Receta $i',
          category: 'Casera',
          timeMinutes: 20,
          difficulty: Complexity.facil,
          isCustom: true,
          createdByUserId: user.id,
        ),
      );
    }

    expect(await repo.canUserCreateRecipe(user), isFalse);
  });

  testWidgets('HomeScreen renderiza encabezado y receta destacada',
      (WidgetTester tester) async {
    final repo = RecipeRepository(
      apiService: _FakeRecipeApiService(),
      storageService: LocalStorageService(),
    );

    await tester.pumpWidget(RecetasApp(repository: repo));
    await tester.pumpAndSettle();

    expect(find.text('¿Qué cocinamos hoy?'), findsOneWidget);
    expect(find.text('Teriyaki Chicken Casserole'), findsOneWidget);
    // En modo invitado no debe mostrarse la receta exclusiva.
    expect(find.text('Vegan Lasagna'), findsNothing);
  });
}

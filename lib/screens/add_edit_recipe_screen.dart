import 'package:material_ui/material_ui.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../models/complexity.dart';
import '../models/ingredient.dart';
import '../models/recipe.dart';
import '../models/recipe_step.dart';
import '../providers/auth_provider.dart';
import '../providers/recipe_provider.dart';
import '../widgets/network_recipe_image.dart';
import '../widgets/state_feedback_widgets.dart';

/// Formulario responsive de alta/edición de recetas propias.
///
/// Cumple con el requisito de la práctica UT3 (tercera pantalla con formulario
/// validado y paso de parámetro opcional `recipeId` para modo edición) y aplica
/// la regla de negocio de la UT2: límite de 5 recetas para `usuario_normal`.
class AddEditRecipeScreen extends StatefulWidget {
  const AddEditRecipeScreen({super.key, this.recipeId});

  final String? recipeId;

  @override
  State<AddEditRecipeScreen> createState() => _AddEditRecipeScreenState();
}

class _AddEditRecipeScreenState extends State<AddEditRecipeScreen> {
  final _formKey = GlobalKey<FormState>();
  final _nameCtrl = TextEditingController();
  final _categoryCtrl = TextEditingController(text: 'Pasta');
  final _timeCtrl = TextEditingController(text: '25');
  final _servingsCtrl = TextEditingController(text: '2');
  final _imageUrlCtrl = TextEditingController();
  final _ingredientsCtrl = TextEditingController();
  final _stepsCtrl = TextEditingController();

  Complexity _difficulty = Complexity.facil;
  bool _isGuestAllowed = true;
  bool _isSeason = false;
  bool _isLoadingExisting = false;
  bool _isSaving = false;
  bool _limitReached = false;
  Recipe? _editingRecipe;

  bool get _isEditMode => widget.recipeId != null;

  @override
  void initState() {
    super.initState();
    _prepareForm();
  }

  @override
  void dispose() {
    _nameCtrl.dispose();
    _categoryCtrl.dispose();
    _timeCtrl.dispose();
    _servingsCtrl.dispose();
    _imageUrlCtrl.dispose();
    _ingredientsCtrl.dispose();
    _stepsCtrl.dispose();
    super.dispose();
  }

  Future<void> _prepareForm() async {
    final auth = context.read<AuthProvider>();
    final recipeProvider = context.read<RecipeProvider>();

    if (!_isEditMode) {
      final canCreate = await auth.canCreateRecipe();
      if (mounted && !canCreate) {
        setState(() => _limitReached = true);
      }
      return;
    }

    setState(() => _isLoadingExisting = true);
    final existing = await recipeProvider.loadRecipeDetail(widget.recipeId!);
    if (!mounted) return;

    if (existing != null) {
      _editingRecipe = existing;
      _nameCtrl.text = existing.name;
      _categoryCtrl.text = existing.category;
      _timeCtrl.text = existing.timeMinutes.toString();
      _servingsCtrl.text = existing.servings.toString();
      _imageUrlCtrl.text = existing.imageUrl ?? '';
      _difficulty = existing.difficulty;
      _isGuestAllowed = existing.isGuestAllowed;
      _isSeason = existing.isSeason;
      _ingredientsCtrl.text = existing.ingredients
          .map((i) => '${i.name} - ${i.measure}')
          .join('\n');
      _stepsCtrl.text = existing.steps.map((s) => s.description).join('\n');
    }
    setState(() => _isLoadingExisting = false);
  }

  Future<void> _save() async {
    if (!(_formKey.currentState?.validate() ?? false)) return;

    final auth = context.read<AuthProvider>();
    final user = auth.currentUser;
    if (user == null) {
      context.push('/login');
      return;
    }

    setState(() => _isSaving = true);

    final ingredients = _ingredientsCtrl.text
        .split('\n')
        .map((line) => line.trim())
        .where((line) => line.isNotEmpty)
        .map((line) {
          final parts = line.split('-');
          if (parts.length >= 2) {
            return Ingredient(
              name: parts.first.trim(),
              measure: parts.sublist(1).join('-').trim(),
            );
          }
          return Ingredient(name: line, measure: 'Al gusto');
        })
        .toList();

    final stepLines = _stepsCtrl.text
        .split('\n')
        .map((line) => line.trim())
        .where((line) => line.isNotEmpty)
        .toList();

    final steps = [
      for (var i = 0; i < stepLines.length; i++)
        RecipeStep(
          stepNumber: i + 1,
          title: 'Paso ${i + 1}',
          description: stepLines[i],
        ),
    ];

    final recipe = Recipe(
      id: _editingRecipe?.id ?? 'custom_${DateTime.now().millisecondsSinceEpoch}',
      name: _nameCtrl.text.trim(),
      category: _categoryCtrl.text.trim().isEmpty
          ? 'Casera'
          : _categoryCtrl.text.trim(),
      area: 'Casera',
      timeMinutes: int.tryParse(_timeCtrl.text.trim()) ?? 25,
      difficulty: _difficulty,
      servings: int.tryParse(_servingsCtrl.text.trim()) ?? 2,
      imageUrl: _imageUrlCtrl.text.trim().isEmpty
          ? null
          : _imageUrlCtrl.text.trim(),
      ingredients: ingredients,
      steps: steps,
      isGuestAllowed: _isGuestAllowed,
      isSeason: _isSeason,
      isCustom: true,
      createdByUserId: _editingRecipe?.createdByUserId ?? user.id,
    );

    await context.read<RecipeProvider>().saveCustomRecipe(recipe);
    await auth.refreshCreatedRecipeCount();

    if (!mounted) return;
    setState(() => _isSaving = false);
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(
          _isEditMode
              ? 'Receta actualizada correctamente.'
              : 'Receta guardada en tu cocina.',
        ),
        backgroundColor: AppColors.forestGreen,
      ),
    );
    context.pop();
  }

  @override
  Widget build(BuildContext context) {
    final auth = context.watch<AuthProvider>();

    if (!auth.isLoggedIn) {
      return Scaffold(
        appBar: AppBar(title: const Text('Nueva receta')),
        body: EmptyStateView(
          icon: Icons.lock_outline_rounded,
          title: 'Inicia sesión para crear recetas',
          subtitle:
              'Necesitas una cuenta para añadir o editar tus propias recetas.',
          action: FilledButton(
            onPressed: () => context.push('/login'),
            child: const Text('Ir a iniciar sesión'),
          ),
        ),
      );
    }

    if (_isLoadingExisting) {
      return Scaffold(
        appBar: AppBar(title: const Text('Editar receta')),
        body: const LoadingView(message: 'Cargando receta...'),
      );
    }

    if (_limitReached) {
      return Scaffold(
        appBar: AppBar(title: const Text('Límite alcanzado')),
        body: EmptyStateView(
          icon: Icons.workspace_premium_outlined,
          title: 'Cupo de 5 recetas alcanzado',
          subtitle:
              'Los usuarios estándar pueden crear hasta 5 recetas propias. Inicia sesión con una cuenta Premium (ej. lucia@recetas.com) para crear ilimitadas.',
          action: FilledButton(
            onPressed: () => context.pop(),
            child: const Text('Entendido'),
          ),
        ),
      );
    }

    return Scaffold(
      appBar: AppBar(
        title: Text(_isEditMode ? 'Editar receta' : 'Nueva receta'),
      ),
      body: Center(
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(16),
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 720),
            child: Card(
              child: Padding(
                padding: const EdgeInsets.all(24),
                child: Form(
                  key: _formKey,
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        _isEditMode
                            ? 'Actualiza los datos de tu receta'
                            : 'Comparte una nueva receta en tu cocina',
                        style: Theme.of(context).textTheme.titleLarge,
                      ),
                      const SizedBox(height: 18),
                      TextFormField(
                        controller: _nameCtrl,
                        decoration: const InputDecoration(
                          labelText: 'Nombre de la receta *',
                          hintText: 'Ej. Tortilla de papas tradicional',
                        ),
                        validator: (v) {
                          if (v == null || v.trim().length < 3) {
                            return 'Introduce un nombre de al menos 3 caracteres.';
                          }
                          return null;
                        },
                      ),
                      const SizedBox(height: 14),
                      Row(
                        children: [
                          Expanded(
                            child: TextFormField(
                              controller: _categoryCtrl,
                              decoration: const InputDecoration(
                                labelText: 'Categoría *',
                                hintText: 'Pasta, Dessert, Seafood...',
                              ),
                              validator: (v) => (v == null || v.trim().isEmpty)
                                  ? 'Indica una categoría.'
                                  : null,
                            ),
                          ),
                          const SizedBox(width: 12),
                          Expanded(
                            child: DropdownButtonFormField<Complexity>(
                              initialValue: _difficulty,
                              decoration: const InputDecoration(
                                labelText: 'Dificultad',
                              ),
                              items: Complexity.values
                                  .map(
                                    (c) => DropdownMenuItem(
                                      value: c,
                                      child: Text(c.label),
                                    ),
                                  )
                                  .toList(),
                              onChanged: (v) {
                                if (v != null) setState(() => _difficulty = v);
                              },
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(height: 14),
                      Row(
                        children: [
                          Expanded(
                            child: TextFormField(
                              controller: _timeCtrl,
                              keyboardType: TextInputType.number,
                              decoration: const InputDecoration(
                                labelText: 'Tiempo (min) *',
                              ),
                              validator: (v) {
                                final parsed = int.tryParse(v ?? '');
                                if (parsed == null || parsed <= 0) {
                                  return 'Introduce minutos válidos.';
                                }
                                return null;
                              },
                            ),
                          ),
                          const SizedBox(width: 12),
                          Expanded(
                            child: TextFormField(
                              controller: _servingsCtrl,
                              keyboardType: TextInputType.number,
                              decoration: const InputDecoration(
                                labelText: 'Raciones *',
                              ),
                              validator: (v) {
                                final parsed = int.tryParse(v ?? '');
                                if (parsed == null || parsed <= 0) {
                                  return 'Introduce raciones válidas.';
                                }
                                return null;
                              },
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(height: 14),
                      TextFormField(
                        controller: _imageUrlCtrl,
                        decoration: const InputDecoration(
                          labelText: 'URL de imagen (opcional)',
                          hintText: 'https://...',
                          prefixIcon: Icon(Icons.image_outlined),
                        ),
                        onChanged: (_) => setState(() {}),
                      ),
                      if (_imageUrlCtrl.text.trim().isNotEmpty) ...[
                        const SizedBox(height: 10),
                        SizedBox(
                          height: 150,
                          width: double.infinity,
                          child: NetworkRecipeImage(
                            imageUrl: _imageUrlCtrl.text,
                            borderRadius: BorderRadius.circular(16),
                          ),
                        ),
                      ],
                      const SizedBox(height: 14),
                      TextFormField(
                        controller: _ingredientsCtrl,
                        maxLines: 4,
                        decoration: const InputDecoration(
                          labelText: 'Ingredientes (uno por línea) *',
                          hintText: 'Papas - 400g\nHuevos - 4 uds\nCebolla - 1 ud',
                          alignLabelWithHint: true,
                        ),
                        validator: (v) => (v == null || v.trim().isEmpty)
                            ? 'Añade al menos un ingrediente.'
                            : null,
                      ),
                      const SizedBox(height: 14),
                      TextFormField(
                        controller: _stepsCtrl,
                        maxLines: 4,
                        decoration: const InputDecoration(
                          labelText: 'Pasos de preparación (uno por línea) *',
                          hintText:
                              'Pelar y cortar las papas.\nFreír suavemente en aceite.\nCuajar con huevo batido.',
                          alignLabelWithHint: true,
                        ),
                        validator: (v) => (v == null || v.trim().isEmpty)
                            ? 'Añade al menos un paso.'
                            : null,
                      ),
                      const SizedBox(height: 12),
                      SwitchListTile(
                        contentPadding: EdgeInsets.zero,
                        title: const Text('Visible para invitados'),
                        subtitle: const Text(
                          'Si se desactiva, solo usuarios con sesión iniciada podrán verla.',
                        ),
                        value: _isGuestAllowed,
                        activeThumbColor: Colors.white,
                        activeTrackColor: AppColors.forestGreen,
                        onChanged: (v) => setState(() => _isGuestAllowed = v),
                      ),
                      SwitchListTile(
                        contentPadding: EdgeInsets.zero,
                        title: const Text('Marcar como receta de temporada'),
                        value: _isSeason,
                        activeThumbColor: Colors.white,
                        activeTrackColor: AppColors.forestGreen,
                        onChanged: (v) => setState(() => _isSeason = v),
                      ),
                      const SizedBox(height: 20),
                      SizedBox(
                        width: double.infinity,
                        child: FilledButton.icon(
                          onPressed: _isSaving ? null : _save,
                          icon: const Icon(Icons.save_rounded),
                          label: Text(
                            _isEditMode ? 'Guardar cambios' : 'Publicar receta',
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}

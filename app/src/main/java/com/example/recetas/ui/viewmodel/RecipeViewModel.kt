package com.example.recetas.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recetas.data.RecipeRepository
import com.example.recetas.model.Category
import com.example.recetas.model.Ingredient
import com.example.recetas.model.Recipe
import com.example.recetas.model.Steps
import com.example.recetas.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RecipeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RecipeRepository(application)

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    private val _recipes = MutableStateFlow<List<Recipe>>(emptyList())
    val recipes: StateFlow<List<Recipe>> = _recipes.asStateFlow()

    private val _favoriteRecipes = MutableStateFlow<List<Recipe>>(emptyList())
    val favoriteRecipes: StateFlow<List<Recipe>> = _favoriteRecipes.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<Int>>(emptySet())
    val favoriteIds: StateFlow<Set<Int>> = _favoriteIds.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<Int?>(null)
    val selectedCategoryId: StateFlow<Int?> = _selectedCategoryId.asStateFlow()

    private val _currentRecipeDetail = MutableStateFlow<Recipe?>(null)
    val currentRecipeDetail: StateFlow<Recipe?> = _currentRecipeDetail.asStateFlow()

    private val _currentRecipeSteps = MutableStateFlow<List<Steps>>(emptyList())
    val currentRecipeSteps: StateFlow<List<Steps>> = _currentRecipeSteps.asStateFlow()

    private val _currentRecipeIngredients = MutableStateFlow<List<Pair<Ingredient, String>>>(emptyList())
    val currentRecipeIngredients: StateFlow<List<Pair<Ingredient, String>>> = _currentRecipeIngredients.asStateFlow()

    private val _maxTimeFilter = MutableStateFlow<Int>(0)
    val maxTimeFilter: StateFlow<Int> = _maxTimeFilter.asStateFlow()

    private val _difficultyFilter = MutableStateFlow<String>("")
    val difficultyFilter: StateFlow<String> = _difficultyFilter.asStateFlow()

    init {
        loadCategories()
        loadRecipes()
    }

    fun loadCategories() {
        viewModelScope.launch {
            repository.getCategories().collect { list ->
                _categories.value = list
            }
        }
    }

    fun setFilters(maxTime: Int, difficulty: String) {
        _maxTimeFilter.value = maxTime
        _difficultyFilter.value = difficulty
        loadRecipes()
    }

    fun clearFilters() {
        _maxTimeFilter.value = 0
        _difficultyFilter.value = ""
        _searchQuery.value = ""
        loadRecipes()
    }

    fun loadRecipes() {
        viewModelScope.launch {
            val user = _currentUser.value
            val isGuest = user == null
            val categoryId = _selectedCategoryId.value
            val query = _searchQuery.value
            val maxTime = _maxTimeFilter.value
            val difficulty = _difficultyFilter.value

            val flow = when {
                query.isNotBlank() || maxTime > 0 || difficulty.isNotBlank() -> {
                    repository.searchRecipes(
                        query = query,
                        isGuestOnly = isGuest,
                        maxTime = maxTime,
                        difficulty = difficulty
                    )
                }
                categoryId != null -> repository.getRecipesByCategory(categoryId, isGuestOnly = isGuest)
                isGuest -> repository.getGuestRecipes()
                else -> repository.getAllRecipes()
            }

            flow.collect { list ->
                _recipes.value = list
            }
        }
    }

    fun loadFavorites() {
        viewModelScope.launch {
            val user = _currentUser.value
            if (user != null) {
                repository.getFavoriteRecipes(user.id).collect { favs ->
                    _favoriteRecipes.value = favs
                    _favoriteIds.value = favs.map { it.id }.toSet()
                }
            } else {
                _favoriteRecipes.value = emptyList()
                _favoriteIds.value = emptySet()
            }
        }
    }

    fun login(email: String, pass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.loginUser(email, pass)
            result.onSuccess { user ->
                _currentUser.value = user
                loadRecipes()
                loadFavorites()
                onSuccess()
            }.onFailure { exception ->
                onError(exception.message ?: "Error al iniciar sesión")
            }
        }
    }

    fun register(name: String, email: String, pass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.registerUser(name, email, pass)
            result.onSuccess { user ->
                _currentUser.value = user
                loadRecipes()
                loadFavorites()
                onSuccess()
            }.onFailure { exception ->
                onError(exception.message ?: "Error al registrarse")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _currentUser.value = null
            _favoriteRecipes.value = emptyList()
            _favoriteIds.value = emptySet()
            loadRecipes()
        }
    }

    fun toggleFavorite(recipeId: Int) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.toggleFavorite(user.id, recipeId)
            loadFavorites()
        }
    }

    fun isFavorite(recipeId: Int): Boolean {
        return _favoriteIds.value.contains(recipeId)
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        loadRecipes()
    }

    fun selectCategory(categoryId: Int?) {
        _selectedCategoryId.value = if (_selectedCategoryId.value == categoryId) null else categoryId
        loadRecipes()
    }

    fun loadRecipeDetail(recipeId: Int) {
        viewModelScope.launch {
            _currentRecipeDetail.value = repository.getRecipeById(recipeId)
            _currentRecipeSteps.value = repository.getRecipeSteps(recipeId)
            _currentRecipeIngredients.value = repository.getRecipeIngredients(recipeId)
        }
    }
}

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

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<Int?>(null)
    val selectedCategoryId: StateFlow<Int?> = _selectedCategoryId.asStateFlow()

    init {
        loadCategories()
        loadRecipes()
    }

    fun loadCategories() {
        viewModelScope.launch {
            _categories.value = repository.getCategories()
        }
    }

    fun loadRecipes() {
        viewModelScope.launch {
            val user = _currentUser.value
            val isGuest = user == null
            val categoryId = _selectedCategoryId.value
            val query = _searchQuery.value

            val recipeList = when {
                query.isNotBlank() -> repository.searchRecipes(query, isGuestOnly = isGuest)
                categoryId != null -> repository.getRecipesByCategory(categoryId, isGuestOnly = isGuest)
                isGuest -> repository.getGuestRecipes()
                else -> repository.getAllRecipes()
            }
            _recipes.value = recipeList
        }
    }

    fun loadFavorites() {
        viewModelScope.launch {
            val user = _currentUser.value
            if (user != null) {
                _favoriteRecipes.value = repository.getFavoriteRecipes(user.id)
            } else {
                _favoriteRecipes.value = emptyList()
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
        val user = _currentUser.value ?: return false
        return repository.isFavorite(user.id, recipeId)
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        loadRecipes()
    }

    fun selectCategory(categoryId: Int?) {
        _selectedCategoryId.value = if (_selectedCategoryId.value == categoryId) null else categoryId
        loadRecipes()
    }

    fun getRecipeDetail(recipeId: Int): Recipe? {
        return repository.getRecipeById(recipeId)
    }

    fun getRecipeSteps(recipeId: Int): List<Steps> {
        return repository.getRecipeSteps(recipeId)
    }

    fun getRecipeIngredients(recipeId: Int): List<Pair<Ingredient, String>> {
        return repository.getRecipeIngredients(recipeId)
    }
}

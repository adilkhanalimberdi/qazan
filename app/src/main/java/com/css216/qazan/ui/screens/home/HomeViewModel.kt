package com.css216.qazan.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.css216.qazan.data.repository.FavoritesRepository
import com.css216.qazan.data.repository.FridgeRepository
import com.css216.qazan.data.repository.RecipeRepository
import com.css216.qazan.data.repository.UserPreferencesRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

class HomeViewModel(
    private val recipeRepository: RecipeRepository,
    fridgeRepository: FridgeRepository,
    private val favoritesRepository: FavoritesRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init {
        loadRecipe()
        viewModelScope.launch {
            fridgeRepository.ingredients.collect { ingredients ->
                _uiState.update { it.copy(fridgeCount = ingredients.size) }
            }
        }
        viewModelScope.launch {
            favoritesRepository.favorites.collect { favorites ->
                _uiState.update { it.copy(favoriteIds = favorites.map { meal -> meal.id }.toSet()) }
            }
        }
        viewModelScope.launch {
            userPreferencesRepository.darkTheme.collect { darkTheme ->
                _uiState.update { it.copy(darkTheme = darkTheme) }
            }
        }
    }

    fun loadRecipe() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(content = HomeContent.Loading) }
            try {
                val (meal, categories) = coroutineScope {
                    val mealRequest = async { recipeRepository.getRandomMeal() }
                    val categoriesRequest = async { recipeRepository.getCategories() }
                    mealRequest.await() to categoriesRequest.await()
                }
                _uiState.update { it.copy(content = HomeContent.Success(meal, categories)) }
            } catch (error: CancellationException) {
                throw error
            } catch (_: IOException) {
                _uiState.update { it.copy(content = HomeContent.Error) }
            } catch (_: HttpException) {
                _uiState.update { it.copy(content = HomeContent.Error) }
            } catch (_: SerializationException) {
                _uiState.update { it.copy(content = HomeContent.Error) }
            } catch (_: NoSuchElementException) {
                _uiState.update { it.copy(content = HomeContent.Error) }
            }
        }
    }

    fun toggleFavorite() {
        val content = _uiState.value.content as? HomeContent.Success ?: return
        viewModelScope.launch { favoritesRepository.toggle(content.meal.toSummary()) }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setDarkTheme(enabled) }
    }
}

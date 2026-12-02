package com.css216.qazan

import androidx.lifecycle.SavedStateHandle
import com.css216.qazan.data.model.Meal
import com.css216.qazan.data.repository.OfflineShoppingRepository
import com.css216.qazan.data.repository.RecipeRepository
import com.css216.qazan.fakes.FakeRecipeRepository
import com.css216.qazan.fakes.FakeShoppingDao
import com.css216.qazan.fakes.InMemoryFavoritesRepository
import com.css216.qazan.fakes.InMemoryFridgeRepository
import com.css216.qazan.ui.screens.detail.DetailContent
import com.css216.qazan.ui.screens.detail.DetailViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.SerializationException
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InvalidResponseTest {
    private val brokenRepository = object : RecipeRepository by FakeRecipeRepository() {
        override suspend fun getMealById(id: String): Meal = throw SerializationException("Unexpected JSON")
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun detailShowsErrorWhenResponseCannotBeRead() = runTest {
        val viewModel = DetailViewModel(
            SavedStateHandle(), brokenRepository, InMemoryFavoritesRepository(),
            InMemoryFridgeRepository(), OfflineShoppingRepository(FakeShoppingDao())
        )
        advanceUntilIdle()
        assertEquals(DetailContent.Error, viewModel.uiState.value.content)
    }
}

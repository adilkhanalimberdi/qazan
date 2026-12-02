package com.css216.qazan

import com.css216.qazan.fakes.FakeRecipeRepository
import com.css216.qazan.fakes.InMemoryFridgeRepository
import com.css216.qazan.ui.screens.fridge.FridgeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FridgeViewModelTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun commonProductsAreShownUntilUserTypes() = runTest {
        val viewModel = FridgeViewModel(InMemoryFridgeRepository(), FakeRecipeRepository())
        advanceUntilIdle()
        assertEquals("Chicken", viewModel.uiState.value.suggestions.first())

        viewModel.updateInput("Banana")
        assertEquals(listOf("Banana"), viewModel.uiState.value.suggestions)
    }
}

package com.css216.qazan

import com.css216.qazan.data.model.Ingredient
import com.css216.qazan.data.model.MealSummary
import com.css216.qazan.data.repository.FileBackupRepository
import com.css216.qazan.data.repository.OfflineShoppingRepository
import com.css216.qazan.fakes.FakeShoppingDao
import com.css216.qazan.fakes.InMemoryBackupFileStorage
import com.css216.qazan.fakes.InMemoryFavoritesRepository
import com.css216.qazan.fakes.InMemoryFridgeRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class FileBackupRepositoryTest {
    private val fileStorage = InMemoryBackupFileStorage()
    private val favorites = InMemoryFavoritesRepository()
    private val fridge = InMemoryFridgeRepository()
    private val shopping = OfflineShoppingRepository(FakeShoppingDao())
    private val backup = FileBackupRepository(fileStorage, favorites, fridge, shopping)

    @Test
    fun importRestoresExportedData() = runTest {
        favorites.toggle(MealSummary("1", "Soup", null))
        fridge.add("Chicken")
        shopping.addAll(listOf(Ingredient("Rice", "200 g")), "Soup")
        shopping.setBought(1, true)
        backup.exportTo(FILE)

        val newShopping = OfflineShoppingRepository(FakeShoppingDao())
        val newFavorites = InMemoryFavoritesRepository()
        val newFridge = InMemoryFridgeRepository()
        FileBackupRepository(fileStorage, newFavorites, newFridge, newShopping).importFrom(FILE)

        assertEquals(listOf("Soup"), newFavorites.favorites.first().map { it.name })
        assertEquals(listOf("Chicken"), newFridge.ingredients.first())
        assertTrue(newShopping.items.first().single().isBought)
    }

    @Test
    fun importingTwiceAddsNoDuplicates() = runTest {
        favorites.toggle(MealSummary("1", "Soup", null))
        fridge.add("Chicken")
        shopping.addAll(listOf(Ingredient("Rice", "200 g")), "Soup")
        backup.exportTo(FILE)

        backup.importFrom(FILE)
        backup.importFrom(FILE)

        assertEquals(1, favorites.favorites.first().size)
        assertEquals(1, fridge.ingredients.first().size)
        assertEquals(1, shopping.items.first().size)
    }

    @Test
    fun brokenFileChangesNothing() = runTest {
        fridge.add("Chicken")
        fileStorage.files[FILE] = "not a backup"

        assertThrows(SerializationException::class.java) {
            runBlocking { backup.importFrom(FILE) }
        }
        assertEquals(listOf("Chicken"), fridge.ingredients.first())
    }

    private companion object {
        const val FILE = "content://backup.json"
    }
}

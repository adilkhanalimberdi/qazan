package com.css216.qazan.data.repository

import com.css216.qazan.data.local.ShoppingDao
import com.css216.qazan.data.local.ShoppingEntity
import com.css216.qazan.data.model.Ingredient
import com.css216.qazan.data.model.IngredientMatcher
import com.css216.qazan.data.model.ShoppingItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class OfflineShoppingRepository(private val dao: ShoppingDao) : ShoppingRepository {
    override val items = dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override suspend fun addAll(items: List<Ingredient>, source: String) {
        insertMissing(items.map { ShoppingEntity(name = it.name.trim(), measure = it.measure, source = source) })
    }

    override suspend fun restore(items: List<ShoppingItem>) {
        insertMissing(items.map {
            ShoppingEntity(name = it.name.trim(), measure = it.measure, source = it.source, isBought = it.isBought)
        })
    }

    private suspend fun insertMissing(rows: List<ShoppingEntity>) {
        val current = dao.observeAll().first().toMutableList()
        for (row in rows) {
            if (row.name.isBlank()) continue
            if (current.any {
                it.source == row.source && it.measure == row.measure &&
                    IngredientMatcher.matches(it.name, row.name)
            }) continue
            dao.insert(row)
            current += row
        }
    }

    override suspend fun setBought(id: Long, bought: Boolean) = dao.setBought(id, bought)

    override suspend fun clearBought() = dao.clearBought()
}

private fun ShoppingEntity.toDomain() = ShoppingItem(id, name, measure, source, isBought)

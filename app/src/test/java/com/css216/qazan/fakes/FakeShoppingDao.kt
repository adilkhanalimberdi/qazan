package com.css216.qazan.fakes

import com.css216.qazan.data.local.ShoppingDao
import com.css216.qazan.data.local.ShoppingEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeShoppingDao : ShoppingDao {
    private val rows = MutableStateFlow<List<ShoppingEntity>>(emptyList())

    override fun observeAll() = rows

    override suspend fun insert(item: ShoppingEntity) {
        rows.update { it + item.copy(id = it.size + 1L) }
    }

    override suspend fun setBought(id: Long, bought: Boolean) {
        rows.update { current -> current.map { if (it.id == id) it.copy(isBought = bought) else it } }
    }

    override suspend fun clearBought() {
        rows.update { current -> current.filterNot { it.isBought } }
    }
}

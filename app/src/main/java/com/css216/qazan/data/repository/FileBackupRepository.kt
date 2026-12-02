package com.css216.qazan.data.repository

import com.css216.qazan.data.backup.BackupData
import com.css216.qazan.data.backup.BackupFileStorage
import com.css216.qazan.data.backup.BackupSerializer
import com.css216.qazan.data.backup.toBackup
import com.css216.qazan.data.backup.toDomain
import kotlinx.coroutines.flow.first

class FileBackupRepository(
    private val fileStorage: BackupFileStorage,
    private val favoritesRepository: FavoritesRepository,
    private val fridgeRepository: FridgeRepository,
    private val shoppingRepository: ShoppingRepository
) : BackupRepository {
    override suspend fun exportTo(uri: String) {
        val data = BackupData(
            version = BackupSerializer.CURRENT_VERSION,
            favorites = favoritesRepository.favorites.first().map { it.toBackup() },
            fridge = fridgeRepository.ingredients.first(),
            shopping = shoppingRepository.items.first().map { it.toBackup() }
        )
        fileStorage.write(uri, BackupSerializer.encode(data))
    }

    override suspend fun importFrom(uri: String) {
        // The whole file is decoded first, so a broken file changes nothing.
        val data = BackupSerializer.decode(fileStorage.read(uri))
        importFavorites(data)
        data.fridge.forEach { fridgeRepository.add(it) }
        shoppingRepository.restore(data.shopping.map { it.toDomain() })
    }

    private suspend fun importFavorites(data: BackupData) {
        val savedIds = favoritesRepository.favorites.first().map { it.id }.toSet()
        data.favorites.distinctBy { it.id }
            .filterNot { it.id in savedIds }
            .forEach { favoritesRepository.toggle(it.toDomain()) }
    }
}

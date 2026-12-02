package com.css216.qazan.data.backup

import kotlinx.serialization.Serializable

/** Content of a backup file. The version is required so unrelated JSON files are rejected. */
@Serializable
data class BackupData(
    val version: Int,
    val favorites: List<BackupMeal> = emptyList(),
    val fridge: List<String> = emptyList(),
    val shopping: List<BackupShoppingItem> = emptyList()
)

@Serializable
data class BackupMeal(
    val id: String,
    val name: String,
    val thumbUrl: String? = null,
    val category: String = "",
    val area: String = ""
)

@Serializable
data class BackupShoppingItem(
    val name: String,
    val measure: String,
    val source: String? = null,
    val isBought: Boolean = false
)

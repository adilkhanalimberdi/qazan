package com.css216.qazan.data.repository

/** Saves user data to a file and restores it. */
interface BackupRepository {
    /** Writes favorites, fridge ingredients and the shopping list to the file. */
    suspend fun exportTo(uri: String)

    /** Adds the data from the file to the current data. Nothing is deleted. */
    suspend fun importFrom(uri: String)
}

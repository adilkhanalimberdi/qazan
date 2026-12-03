package com.css216.qazan.data.backup

/** Reads and writes text files that the user picked in the system file dialog. */
interface BackupFileStorage {
    suspend fun read(uri: String): String
    suspend fun write(uri: String, text: String)
}

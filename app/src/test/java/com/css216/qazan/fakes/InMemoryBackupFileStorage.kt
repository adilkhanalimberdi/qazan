package com.css216.qazan.fakes

import com.css216.qazan.data.backup.BackupFileStorage

class InMemoryBackupFileStorage : BackupFileStorage {
    val files = mutableMapOf<String, String>()

    override suspend fun read(uri: String): String = files.getValue(uri)

    override suspend fun write(uri: String, text: String) {
        files[uri] = text
    }
}

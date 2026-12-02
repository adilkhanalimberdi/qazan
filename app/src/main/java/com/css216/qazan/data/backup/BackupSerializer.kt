package com.css216.qazan.data.backup

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** Turns backup data into JSON text and back. */
object BackupSerializer {
    const val CURRENT_VERSION = 1

    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    fun encode(data: BackupData): String = json.encodeToString(BackupData.serializer(), data)

    /** Throws [SerializationException] when the text is not a supported backup file. */
    fun decode(text: String): BackupData {
        val data = json.decodeFromString(BackupData.serializer(), text)
        if (data.version != CURRENT_VERSION) {
            throw SerializationException("Unsupported backup version: ${data.version}")
        }
        return data
    }
}

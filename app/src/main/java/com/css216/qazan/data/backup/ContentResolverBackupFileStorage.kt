package com.css216.qazan.data.backup

import android.content.ContentResolver
import android.net.Uri
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ContentResolverBackupFileStorage(private val contentResolver: ContentResolver) : BackupFileStorage {
    override suspend fun read(uri: String): String = withContext(Dispatchers.IO) {
        val stream = contentResolver.openInputStream(Uri.parse(uri))
            ?: throw IOException("Cannot open file for reading")
        stream.bufferedReader().use { it.readText() }
    }

    override suspend fun write(uri: String, text: String) = withContext(Dispatchers.IO) {
        // "wt" truncates the file, otherwise the tail of a longer old file would remain.
        val stream = contentResolver.openOutputStream(Uri.parse(uri), "wt")
            ?: throw IOException("Cannot open file for writing")
        stream.bufferedWriter().use { it.write(text) }
    }
}

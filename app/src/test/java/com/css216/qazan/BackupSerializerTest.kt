package com.css216.qazan

import com.css216.qazan.data.backup.BackupData
import com.css216.qazan.data.backup.BackupMeal
import com.css216.qazan.data.backup.BackupSerializer
import com.css216.qazan.data.backup.BackupShoppingItem
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BackupSerializerTest {
    @Test
    fun decodedDataEqualsEncodedData() {
        val data = BackupData(
            version = BackupSerializer.CURRENT_VERSION,
            favorites = listOf(BackupMeal("1", "Soup", null, "Starter", "French")),
            fridge = listOf("Chicken"),
            shopping = listOf(BackupShoppingItem("Rice", "200 g", "Soup", true))
        )

        assertEquals(data, BackupSerializer.decode(BackupSerializer.encode(data)))
    }

    @Test
    fun unrelatedJsonIsRejected() {
        assertThrows(SerializationException::class.java) { BackupSerializer.decode("{}") }
    }

    @Test
    fun unsupportedVersionIsRejected() {
        assertThrows(SerializationException::class.java) { BackupSerializer.decode("""{"version": 2}""") }
    }
}

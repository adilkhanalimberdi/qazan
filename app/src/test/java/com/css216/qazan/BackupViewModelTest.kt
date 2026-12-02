package com.css216.qazan

import com.css216.qazan.data.repository.BackupRepository
import com.css216.qazan.ui.screens.backup.BackupMessage
import com.css216.qazan.ui.screens.backup.BackupViewModel
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BackupViewModelTest {
    private val repository = object : BackupRepository {
        override suspend fun exportTo(uri: String) = Unit
        override suspend fun importFrom(uri: String) = throw IOException("No file")
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun successfulExportShowsMessage() = runTest {
        val viewModel = BackupViewModel(repository)
        viewModel.exportTo("file")
        advanceUntilIdle()
        assertEquals(BackupMessage.Exported, viewModel.uiState.value.message)
    }

    @Test
    fun failedImportShowsError() = runTest {
        val viewModel = BackupViewModel(repository)
        viewModel.importFrom("file")
        advanceUntilIdle()
        assertEquals(BackupMessage.ImportFailed, viewModel.uiState.value.message)
    }
}

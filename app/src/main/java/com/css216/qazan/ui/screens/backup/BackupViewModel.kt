package com.css216.qazan.ui.screens.backup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.css216.qazan.data.repository.BackupRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException

class BackupViewModel(private val backupRepository: BackupRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(BackupUiState())
    val uiState: StateFlow<BackupUiState> = _uiState.asStateFlow()

    fun exportTo(uri: String) {
        runBackup(BackupMessage.Exported, BackupMessage.ExportFailed) { backupRepository.exportTo(uri) }
    }

    fun importFrom(uri: String) {
        runBackup(BackupMessage.Imported, BackupMessage.ImportFailed) { backupRepository.importFrom(uri) }
    }

    private fun runBackup(success: BackupMessage, failure: BackupMessage, action: suspend () -> Unit) {
        if (_uiState.value.isWorking) return
        _uiState.update { it.copy(isWorking = true, message = null) }
        viewModelScope.launch {
            val message = try {
                action()
                success
            } catch (_: IOException) {
                failure
            } catch (_: SecurityException) {
                failure
            } catch (_: SerializationException) {
                failure
            }
            _uiState.update { it.copy(isWorking = false, message = message) }
        }
    }
}

package com.css216.qazan.ui.screens.backup

data class BackupUiState(
    val isWorking: Boolean = false,
    val message: BackupMessage? = null
)

enum class BackupMessage { Exported, Imported, ExportFailed, ImportFailed }

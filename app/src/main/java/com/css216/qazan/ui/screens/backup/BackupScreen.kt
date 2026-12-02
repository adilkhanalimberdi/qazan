package com.css216.qazan.ui.screens.backup

import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.css216.qazan.R
import com.css216.qazan.ui.AppViewModelProvider
import com.css216.qazan.ui.components.ScreenHeading
import com.css216.qazan.ui.theme.Dimensions
import com.css216.qazan.ui.theme.QazanTheme

private const val BACKUP_FILE_NAME = "qazan-backup.json"
private const val JSON_MIME_TYPE = "application/json"

// Some file providers report .json files as plain binary data.
private val IMPORT_MIME_TYPES = arrayOf(JSON_MIME_TYPE, "application/octet-stream")

@Composable
fun BackupRoute(onBack: () -> Unit, viewModel: BackupViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val uiState by viewModel.uiState.collectAsState()
    // The system dialog returns null when the user closes it without choosing a file.
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(JSON_MIME_TYPE)) { uri ->
        if (uri != null) viewModel.exportTo(uri.toString())
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.importFrom(uri.toString())
    }
    BackupScreen(
        uiState = uiState,
        onBack = onBack,
        onExport = { exportLauncher.launch(BACKUP_FILE_NAME) },
        onImport = { importLauncher.launch(IMPORT_MIME_TYPES) }
    )
}

@Composable
fun BackupScreen(uiState: BackupUiState, onBack: () -> Unit, onExport: () -> Unit, onImport: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(Dimensions.screenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimensions.large)
    ) {
        ScreenHeading(stringResource(R.string.backup_title), onBack = onBack)
        Text(stringResource(R.string.backup_description), style = MaterialTheme.typography.bodyLarge)
        Button(
            onClick = onExport,
            enabled = !uiState.isWorking,
            modifier = Modifier.fillMaxWidth().heightIn(min = Dimensions.buttonHeight),
            shape = MaterialTheme.shapes.large
        ) { Text(stringResource(R.string.export_backup)) }
        OutlinedButton(
            onClick = onImport,
            enabled = !uiState.isWorking,
            modifier = Modifier.fillMaxWidth().heightIn(min = Dimensions.buttonHeight),
            shape = MaterialTheme.shapes.large
        ) { Text(stringResource(R.string.import_backup)) }
        Text(
            stringResource(R.string.import_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (uiState.isWorking) LinearProgressIndicator(Modifier.fillMaxWidth())
        uiState.message?.let { BackupMessageText(it) }
    }
}

@Composable
private fun BackupMessageText(message: BackupMessage) {
    val (textId, color) = when (message) {
        BackupMessage.Exported -> R.string.backup_exported to MaterialTheme.colorScheme.tertiary
        BackupMessage.Imported -> R.string.backup_imported to MaterialTheme.colorScheme.tertiary
        BackupMessage.ExportFailed -> R.string.backup_export_failed to MaterialTheme.colorScheme.error
        BackupMessage.ImportFailed -> R.string.backup_import_failed to MaterialTheme.colorScheme.error
    }
    Text(stringResource(textId), style = MaterialTheme.typography.titleMedium, color = color)
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BackupPreview() {
    QazanTheme { BackupScreen(BackupUiState(message = BackupMessage.Exported), {}, {}, {}) }
}

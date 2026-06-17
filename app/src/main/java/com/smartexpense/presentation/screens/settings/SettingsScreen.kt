package com.smartexpense.presentation.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartexpense.utils.Constants

@Composable
fun SettingsScreen(
    contentPadding: PaddingValues,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val darkMode by viewModel.darkMode.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Card(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
            ListItem(
                headlineContent = { Text("Dark Mode") },
                supportingContent = { Text("Use a darker color scheme") },
                leadingContent = { Icon(Icons.Filled.DarkMode, contentDescription = null) },
                trailingContent = {
                    Switch(
                        checked = darkMode,
                        onCheckedChange = viewModel::setDarkMode
                    )
                }
            )
        }

        Card(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
            ListItem(
                headlineContent = { Text("Export to CSV") },
                supportingContent = { Text("Share all expenses as a CSV file") },
                leadingContent = {
                    if (uiState.isExporting) {
                        CircularProgressIndicator(modifier = Modifier.padding(4.dp))
                    } else {
                        Icon(Icons.Filled.FileDownload, contentDescription = null)
                    }
                },
                modifier = Modifier.clickable { viewModel.exportCsv(context) }
            )
        }

        Text(
            text = "About",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp)
        )

        Card(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
            Column {
                ListItem(
                    headlineContent = { Text("App Version") },
                    supportingContent = { Text(Constants.APP_VERSION) },
                    leadingContent = { Icon(Icons.Filled.Info, contentDescription = null) }
                )
                ListItem(
                    headlineContent = { Text("Developer") },
                    supportingContent = { Text(Constants.DEVELOPER_NAME) },
                    leadingContent = { Icon(Icons.Filled.Person, contentDescription = null) }
                )
            }
        }

        Text(
            text = "SmartExpense — an AI-powered, offline-first expense tracker built with " +
                "Jetpack Compose, Room, Hilt, CameraX and ML Kit.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )

        uiState.message?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }
    }
}

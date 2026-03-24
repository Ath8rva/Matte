package com.matte.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.matte.ai.OllamaClient
import com.matte.data.SettingsRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settingsRepository: SettingsRepository,
    ollamaClient: OllamaClient,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val ollamaUrl by settingsRepository.ollamaUrl.collectAsState(initial = "")
    val modelName by settingsRepository.modelName.collectAsState(initial = "")
    val translateLang by settingsRepository.defaultTranslateLang.collectAsState(initial = "English")
    val showIndicator by settingsRepository.showIndicator.collectAsState(initial = true)

    var editedUrl by remember(ollamaUrl) { mutableStateOf(ollamaUrl) }
    var editedModel by remember(modelName) { mutableStateOf(modelName) }
    var editedLang by remember(translateLang) { mutableStateOf(translateLang) }
    var availableModels by remember { mutableStateOf<List<String>>(emptyList()) }
    var modelsExpanded by remember { mutableStateOf(false) }
    var isTesting by remember { mutableStateOf(false) }
    var connectionResult by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Ollama URL
            Text("Ollama Server", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = editedUrl,
                onValueChange = { editedUrl = it },
                label = { Text("Server URL") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            Button(
                onClick = {
                    scope.launch {
                        isTesting = true
                        connectionResult = null
                        ollamaClient.configure(editedUrl.trimEnd('/'))
                        val result = ollamaClient.testConnection()
                        connectionResult = if (result.isSuccess) {
                            settingsRepository.setOllamaUrl(editedUrl.trimEnd('/'))
                            val modelsResult = ollamaClient.listModels()
                            modelsResult.onSuccess { availableModels = it }
                            "Connected"
                        } else {
                            "Failed: ${result.exceptionOrNull()?.message}"
                        }
                        isTesting = false
                    }
                },
                enabled = editedUrl.isNotBlank() && !isTesting,
            ) {
                if (isTesting) {
                    CircularProgressIndicator(modifier = Modifier.height(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Test & Save")
                }
            }

            connectionResult?.let {
                Text(
                    text = it,
                    color = if (it.startsWith("Connected")) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            // Model
            Text("Model", style = MaterialTheme.typography.titleMedium)

            if (availableModels.isNotEmpty()) {
                ExposedDropdownMenuBox(
                    expanded = modelsExpanded,
                    onExpandedChange = { modelsExpanded = it },
                ) {
                    OutlinedTextField(
                        value = editedModel,
                        onValueChange = {},
                        label = { Text("Model") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modelsExpanded) },
                    )
                    ExposedDropdownMenu(
                        expanded = modelsExpanded,
                        onDismissRequest = { modelsExpanded = false },
                    ) {
                        availableModels.forEach { model ->
                            DropdownMenuItem(
                                text = { Text(model) },
                                onClick = {
                                    editedModel = model
                                    modelsExpanded = false
                                    scope.launch { settingsRepository.setModelName(model) }
                                },
                            )
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = editedModel,
                    onValueChange = {
                        editedModel = it
                        scope.launch { settingsRepository.setModelName(it) }
                    },
                    label = { Text("Model Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }

            // Default translate language
            Text("Translation", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = editedLang,
                onValueChange = {
                    editedLang = it
                    scope.launch { settingsRepository.setDefaultTranslateLang(it) }
                },
                label = { Text("Default Translation Language") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            // Floating indicator toggle
            Text("Processing Indicator", style = MaterialTheme.typography.titleMedium)

            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                Text("Show floating spinner while processing")
                Switch(
                    checked = showIndicator,
                    onCheckedChange = { scope.launch { settingsRepository.setShowIndicator(it) } },
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

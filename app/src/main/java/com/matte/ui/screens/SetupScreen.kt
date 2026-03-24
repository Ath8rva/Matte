package com.matte.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.matte.ai.OllamaClient
import com.matte.data.SettingsRepository
import com.matte.util.AccessibilityUtil
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(
    settingsRepository: SettingsRepository,
    ollamaClient: OllamaClient,
    onSetupComplete: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var ollamaUrl by remember { mutableStateOf("") }
    var modelName by remember { mutableStateOf("") }
    var availableModels by remember { mutableStateOf<List<String>>(emptyList()) }
    var modelsExpanded by remember { mutableStateOf(false) }
    var connectionStatus by remember { mutableStateOf<ConnectionStatus>(ConnectionStatus.Untested) }
    var isTesting by remember { mutableStateOf(false) }
    var isLoadingModels by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Welcome to Matte") })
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
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Matte helps you write with AI in any app",
                style = MaterialTheme.typography.headlineMedium,
            )

            Text(
                text = "Type @matte, @fix, @emoji, or @translate in any text field and Matte will replace your text with an AI-powered response.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Step 1: Ollama URL
            Text(
                text = "1. Connect to Ollama",
                style = MaterialTheme.typography.titleMedium,
            )

            OutlinedTextField(
                value = ollamaUrl,
                onValueChange = {
                    ollamaUrl = it
                    connectionStatus = ConnectionStatus.Untested
                },
                label = { Text("Ollama Server URL") },
                placeholder = { Text("https://your-domain.ngrok-free.dev") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            Button(
                onClick = {
                    scope.launch {
                        isTesting = true
                        connectionStatus = ConnectionStatus.Testing
                        ollamaClient.configure(ollamaUrl.trimEnd('/'))
                        val result = ollamaClient.testConnection()
                        connectionStatus = if (result.isSuccess) {
                            // Also load models
                            isLoadingModels = true
                            val modelsResult = ollamaClient.listModels()
                            modelsResult.onSuccess { models ->
                                availableModels = models
                                if (models.isNotEmpty() && modelName.isEmpty()) {
                                    modelName = models.first()
                                }
                            }
                            isLoadingModels = false
                            ConnectionStatus.Connected
                        } else {
                            ConnectionStatus.Failed(result.exceptionOrNull()?.message ?: "Unknown error")
                        }
                        isTesting = false
                    }
                },
                enabled = ollamaUrl.isNotBlank() && !isTesting,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (isTesting) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(20.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text("Test Connection")
                }
            }

            when (val status = connectionStatus) {
                is ConnectionStatus.Connected -> {
                    StatusRow(icon = Icons.Default.Check, text = "Connected", isError = false)
                }
                is ConnectionStatus.Failed -> {
                    StatusRow(icon = Icons.Default.Close, text = "Failed: ${status.error}", isError = true)
                }
                else -> {}
            }

            // Step 2: Model selection
            AnimatedVisibility(visible = connectionStatus is ConnectionStatus.Connected) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "2. Select Model",
                        style = MaterialTheme.typography.titleMedium,
                    )

                    if (availableModels.isNotEmpty()) {
                        ExposedDropdownMenuBox(
                            expanded = modelsExpanded,
                            onExpandedChange = { modelsExpanded = it },
                        ) {
                            OutlinedTextField(
                                value = modelName,
                                onValueChange = { modelName = it },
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
                                            modelName = model
                                            modelsExpanded = false
                                        },
                                    )
                                }
                            }
                        }
                    } else if (isLoadingModels) {
                        CircularProgressIndicator()
                    } else {
                        OutlinedTextField(
                            value = modelName,
                            onValueChange = { modelName = it },
                            label = { Text("Model Name") },
                            placeholder = { Text("llama3.2") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                    }
                }
            }

            // Step 3: Permissions
            AnimatedVisibility(visible = connectionStatus is ConnectionStatus.Connected && modelName.isNotBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "3. Grant Permissions",
                        style = MaterialTheme.typography.titleMedium,
                    )

                    OutlinedButton(
                        onClick = { AccessibilityUtil.openAccessibilitySettings(context) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        val enabled = AccessibilityUtil.isServiceEnabled(context)
                        Icon(
                            imageVector = if (enabled) Icons.Default.Check else Icons.Default.Close,
                            contentDescription = null,
                        )
                        Text(
                            text = if (enabled) "  Accessibility: Enabled" else "  Enable Accessibility Service",
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }

                    OutlinedButton(
                        onClick = { AccessibilityUtil.openOverlaySettings(context) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        val canOverlay = AccessibilityUtil.canDrawOverlays(context)
                        Icon(
                            imageVector = if (canOverlay) Icons.Default.Check else Icons.Default.Close,
                            contentDescription = null,
                        )
                        Text(
                            text = if (canOverlay) "  Draw Over Apps: Enabled" else "  Enable Draw Over Apps",
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Complete setup
            Button(
                onClick = {
                    scope.launch {
                        settingsRepository.setOllamaUrl(ollamaUrl.trimEnd('/'))
                        settingsRepository.setModelName(modelName)
                        settingsRepository.setSetupCompleted(true)
                        onSetupComplete()
                    }
                },
                enabled = connectionStatus is ConnectionStatus.Connected && modelName.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            ) {
                Text("Start Using Matte", style = MaterialTheme.typography.titleMedium)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun StatusRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, isError: Boolean) {
    androidx.compose.foundation.layout.Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        )
        Text(
            text = text,
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

private sealed class ConnectionStatus {
    data object Untested : ConnectionStatus()
    data object Testing : ConnectionStatus()
    data object Connected : ConnectionStatus()
    data class Failed(val error: String) : ConnectionStatus()
}

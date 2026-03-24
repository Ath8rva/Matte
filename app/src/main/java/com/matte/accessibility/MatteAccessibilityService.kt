package com.matte.accessibility

import android.accessibilityservice.AccessibilityService
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast
import com.matte.R
import com.matte.ai.OllamaClient
import com.matte.ai.PromptTemplates
import com.matte.data.CommandHistoryEntry
import com.matte.data.MatteDatabase
import com.matte.data.SettingsRepository
import com.matte.ui.MainActivity
import com.matte.ui.overlay.FloatingIndicator
import com.matte.util.AccessibilityUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MatteAccessibilityService : AccessibilityService() {

    companion object {
        private const val CHANNEL_ID = "matte_service_channel"
        private const val NOTIFICATION_ID = 1
        private const val DEBOUNCE_MS = 500L
    }

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val ollamaClient = OllamaClient()
    private val commandParser = CommandParser()
    private lateinit var settings: SettingsRepository
    private lateinit var database: MatteDatabase
    private var floatingIndicator: FloatingIndicator? = null
    private var debounceJob: Job? = null
    private var isProcessing = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        settings = SettingsRepository(this)
        database = MatteDatabase.getInstance(this)

        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())

        if (AccessibilityUtil.canDrawOverlays(this)) {
            floatingIndicator = FloatingIndicator(this)
        }

        // Load settings and custom commands
        scope.launch {
            ollamaClient.configure(settings.getOllamaUrlSync())
            val customCommands = database.customCommandDao().getAllSync()
            commandParser.updateCustomCommands(customCommands)
        }

        // Keep custom commands up to date
        scope.launch {
            database.customCommandDao().getAll().collect { commands ->
                commandParser.updateCustomCommands(commands)
            }
        }

        // Keep Ollama URL up to date
        scope.launch {
            settings.ollamaUrl.collect { url ->
                ollamaClient.configure(url)
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) return
        if (isProcessing) return

        val source = event.source ?: return
        val text = source.text?.toString() ?: return
        if (text.isBlank()) return

        // Debounce — wait for user to stop typing
        debounceJob?.cancel()
        debounceJob = scope.launch {
            delay(DEBOUNCE_MS)
            processText(text, source, event.packageName?.toString() ?: "")
        }
    }

    private fun processText(text: String, source: AccessibilityNodeInfo, appPackage: String) {
        val parsed = commandParser.parse(text) ?: return

        isProcessing = true

        scope.launch {
            try {
                // Show floating indicator
                val showIndicator = settings.getShowIndicatorSync()
                if (showIndicator) {
                    floatingIndicator?.show()
                }

                // Resolve system prompt
                val systemPrompt = if (parsed.isCustom) {
                    parsed.systemPrompt ?: return@launch
                } else {
                    val defaultLang = settings.getDefaultTranslateLangSync()
                    val args = parsed.args ?: if (parsed.command == "translate") defaultLang else null
                    PromptTemplates.forBuiltInCommand(parsed.command, args)
                }

                val model = settings.getModelNameSync()

                // Call Ollama
                val result = ollamaClient.chat(model, systemPrompt, parsed.text)

                result.onSuccess { response ->
                    // Inject response into text field
                    val arguments = Bundle().apply {
                        putCharSequence(
                            AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                            response.trim()
                        )
                    }
                    source.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments)

                    // Log to history
                    database.commandHistoryDao().insert(
                        CommandHistoryEntry(
                            appPackage = appPackage,
                            command = "@${parsed.command}",
                            inputText = parsed.text,
                            outputText = response.trim(),
                        )
                    )
                }.onFailure { error ->
                    launch(Dispatchers.Main) {
                        Toast.makeText(
                            this@MatteAccessibilityService,
                            "Matte: ${error.message ?: "Failed to reach Ollama"}",
                            Toast.LENGTH_SHORT,
                        ).show()
                    }
                }
            } finally {
                floatingIndicator?.hide()
                isProcessing = false
            }
        }
    }

    override fun onInterrupt() {
        debounceJob?.cancel()
        isProcessing = false
        floatingIndicator?.hide()
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
        ollamaClient.close()
        floatingIndicator?.hide()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = getString(R.string.channel_description)
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("Matte is active")
            .setContentText("Listening for @commands in all apps")
            .setSmallIcon(android.R.drawable.ic_menu_edit)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }
}

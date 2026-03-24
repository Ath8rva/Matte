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
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommandGuideScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Command Guide") },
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
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "How to use Matte",
                style = MaterialTheme.typography.headlineMedium,
            )

            Text(
                text = "Type your text in any app, then add a @command at the end. Matte will replace your text with the AI response.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            GuideCard(
                command = "@matte",
                title = "AI Reply",
                description = "Generate a contextual AI response to the text you typed.",
                examples = listOf(
                    "Hey, want to grab lunch tomorrow? @matte",
                    "Can you explain quantum computing? @matte",
                    "Write a thank you note for the gift @matte",
                ),
            )

            GuideCard(
                command = "@fix",
                title = "Grammar Fix",
                description = "Correct grammar, spelling, and punctuation errors in your text.",
                examples = listOf(
                    "i hav a problm with this sentense @fix",
                    "Their going to the store tommorrow @fix",
                ),
            )

            GuideCard(
                command = "@emoji",
                title = "Add Emojis",
                description = "Enhance your text with relevant emojis placed naturally.",
                examples = listOf(
                    "I love this beautiful weather today @emoji",
                    "Happy birthday to my best friend @emoji",
                ),
            )

            GuideCard(
                command = "@translate",
                title = "Translate",
                description = "Translate your text to another language. Add the target language after the command.",
                examples = listOf(
                    "Good morning, how are you? @translate spanish",
                    "I would like to order coffee @translate french",
                    "Thank you very much @translate japanese",
                    "Hello world @translate  (uses default language from settings)",
                ),
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun GuideCard(
    command: String,
    title: String,
    description: String,
    examples: List<String>,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "$command  —  $title",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontFamily = FontFamily.Monospace,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Examples:",
                style = MaterialTheme.typography.labelLarge,
            )
            examples.forEach { example ->
                Text(
                    text = "  \"$example\"",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }
}

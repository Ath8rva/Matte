package com.matte.accessibility

import com.matte.data.CustomCommand

data class ParsedCommand(
    val text: String,
    val command: String,
    val systemPrompt: String?,
    val args: String?,
    val isCustom: Boolean,
)

class CommandParser {

    companion object {
        val BUILT_IN_COMMANDS = setOf("matte", "fix", "emoji", "translate")
        // Matches text ending with @command (optionally with args like @translate spanish)
        // Uses greedy (.+) for group 1 so it matches the LAST @ in the text
        private val COMMAND_REGEX = Regex("""^(.+)\s+@(\w+)(?:\s+(\S+))?\s*$""")
    }

    private var customCommands: Map<String, CustomCommand> = emptyMap()

    fun updateCustomCommands(commands: List<CustomCommand>) {
        customCommands = commands.associateBy { it.trigger.lowercase() }
    }

    fun parse(text: String): ParsedCommand? {
        val trimmed = text.trim()
        if (trimmed.length < 3) return null

        val match = COMMAND_REGEX.matchEntire(trimmed) ?: return null
        val inputText = match.groupValues[1].trim()
        val command = match.groupValues[2].lowercase()
        val args = match.groupValues[3].takeIf { it.isNotBlank() }

        if (inputText.isEmpty()) return null

        // Check built-in commands
        if (command in BUILT_IN_COMMANDS) {
            return ParsedCommand(
                text = inputText,
                command = command,
                systemPrompt = null, // Will be resolved by PromptTemplates
                args = args,
                isCustom = false,
            )
        }

        // Check custom commands
        val custom = customCommands[command]
        if (custom != null) {
            return ParsedCommand(
                text = inputText,
                command = command,
                systemPrompt = custom.systemPrompt,
                args = args,
                isCustom = true,
            )
        }

        return null
    }
}

package com.matte.ai

object PromptTemplates {

    val MATTE = """
        You are a helpful assistant. Generate a contextual reply to the following message.
        Output ONLY the reply text, no explanation, no quotes, no prefixes.
    """.trimIndent()

    val FIX = """
        Fix grammar, spelling, and punctuation in the following text.
        Output ONLY the corrected text, nothing else. Do not add explanations.
    """.trimIndent()

    val EMOJI = """
        Add relevant emojis to the following text naturally, placing them where they fit contextually.
        Output ONLY the text with emojis added, nothing else.
    """.trimIndent()

    fun translate(language: String): String = """
        Translate the following text to $language.
        Output ONLY the translation, nothing else. Do not add explanations or the original text.
    """.trimIndent()

    fun forBuiltInCommand(command: String, args: String?): String = when (command) {
        "matte" -> MATTE
        "fix" -> FIX
        "emoji" -> EMOJI
        "translate" -> translate(args ?: "English")
        else -> MATTE
    }
}

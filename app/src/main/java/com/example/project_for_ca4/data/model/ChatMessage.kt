package com.example.project_for_ca4.data.model

data class ChatMessage(
    val id: String = "msg_" + System.currentTimeMillis() + "_" + (100..999).random(),
    val sender: String = SENDER_BOT, // USER, BOT
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isLoading: Boolean = false,
    val suggestedPrompts: List<String> = emptyList(),
) {
    companion object {
        const val SENDER_USER = "USER"
        const val SENDER_BOT = "BOT"
    }

    val isUser: Boolean get() = sender == SENDER_USER
}

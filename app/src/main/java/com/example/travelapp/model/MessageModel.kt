package com.example.travelapp.model

data class MessageModel(
    val message: String,
    val sentBy: String,
    val type: MessageType = MessageType.TEXT,
    val options: List<String> = emptyList()
) {
    companion object {
        const val SENT_BY_ME = "me"
        const val SENT_BY_GPT = "gpt"
    }
}

enum class MessageType {
    TEXT,
    BUTTONS
}
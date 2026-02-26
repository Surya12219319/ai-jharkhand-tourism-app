package com.example.travelapp.api

data class OpenRouterResponse(
    val choices: List<Choice>
)

data class Choice(
    val message: Message
)
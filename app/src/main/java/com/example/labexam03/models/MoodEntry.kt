package com.example.labexam03.models

import java.util.UUID

data class MoodEntry(
    val id: String = UUID.randomUUID().toString(),
    val moodEmoji: String,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
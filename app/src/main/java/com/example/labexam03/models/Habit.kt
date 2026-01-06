package com.example.labexam03.models

import java.util.UUID

data class Habit(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val targetCount: Int,
    val currentCount: Int = 0,
    val color: Int,
    val icon: String
)
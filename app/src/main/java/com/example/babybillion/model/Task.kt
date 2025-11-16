package com.example.babybillion.model

data class Task(
    val id: Long = 0L,
    val title: String,
    val description: String?,
    val isDone: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
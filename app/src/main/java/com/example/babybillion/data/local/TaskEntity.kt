package com.example.babybillion.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val description: String?,
    val isDone: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
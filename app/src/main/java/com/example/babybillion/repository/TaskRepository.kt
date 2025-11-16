package com.example.babybillion.repository

import androidx.lifecycle.LiveData
import com.example.babybillion.model.Task

interface TaskRepository {
    fun observeTasks(): LiveData<List<Task>>
    suspend fun addTask(task: Task): Long
    suspend fun updateTask(task: Task)
    suspend fun deleteTask(task: Task)
    suspend fun syncWithNetwork(): Result<Unit>
}
package com.example.babybillion.network

import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

data class NetworkTask(val id: Long?, val title: String, val description: String?, val isDone: Boolean)

@Singleton
class DummyNetwork @Inject constructor() {
    // Simulate network delay and return dummy tasks
    suspend fun fetchTasks(): List<NetworkTask> {
        delay(2000) // simulate 2s network delay
        return listOf(
            NetworkTask(null, "Buy groceries", "Milk, bread, eggs", false),
            NetworkTask(null, "Finish assignment", "Android TaskBoard", false),
            NetworkTask(null, "Call mom", "Check in", true)
        )
    }
}
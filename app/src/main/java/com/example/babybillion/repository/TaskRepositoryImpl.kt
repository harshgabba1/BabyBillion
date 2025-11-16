package com.example.babybillion.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.example.babybillion.data.local.TaskDao
import com.example.babybillion.data.local.TaskEntity
import com.example.babybillion.model.Task
import com.example.babybillion.network.DummyNetwork
import com.example.babybillion.network.NetworkTask
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val dao: TaskDao,
    private val network: DummyNetwork
) : TaskRepository {

    override fun observeTasks(): LiveData<List<Task>> {
        return dao.getAllTasks().map { list ->
            list.map { it.toModel() }
        }
    }

    override suspend fun addTask(task: Task): Long = withContext(Dispatchers.IO) {
        dao.insert(task.toEntity())
    }

    override suspend fun updateTask(task: Task) = withContext(Dispatchers.IO) {
        dao.update(task.toEntity())
    }

    override suspend fun deleteTask(task: Task) = withContext(Dispatchers.IO) {
        dao.delete(task.toEntity())
    }

    override suspend fun syncWithNetwork(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val net = network.fetchTasks()
            val entities = net.map { NetworkTaskToEntity(it) }
            dao.replaceAll(entities)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun Task.toEntity(): TaskEntity =
        TaskEntity(id = if (id == 0L) 0L else id, title = title, description = description, isDone = isDone, updatedAt = updatedAt)

    private fun TaskEntity.toModel(): Task =
        Task(id = id, title = title, description = description, isDone = isDone, updatedAt = updatedAt)

    private fun NetworkTaskToEntity(nt: NetworkTask): TaskEntity {
        return TaskEntity(
            id = 0L,
            title = nt.title,
            description = nt.description,
            isDone = nt.isDone,
            updatedAt = System.currentTimeMillis()
        )
    }
}
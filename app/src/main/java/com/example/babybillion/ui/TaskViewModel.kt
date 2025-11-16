package com.example.babybillion.ui

import androidx.lifecycle.*
import com.example.babybillion.model.Task
import com.example.babybillion.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class UiState {
    object Idle: UiState()
    object Loading: UiState()
    object Empty: UiState()
    data class Error(val message: String): UiState()
}

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val repo: TaskRepository
) : ViewModel() {

    val tasks: LiveData<List<Task>> = repo.observeTasks()

    private val _uiState = MutableLiveData<UiState>(UiState.Idle)
    val uiState: LiveData<UiState> = _uiState

    fun loadInitialState() {
        _uiState.value = UiState.Idle
        // If tasks LiveData is empty, UI can display empty state by observing tasks
    }

    fun addTask(title: String, desc: String?) {
        if (title.isBlank()) {
            _uiState.value = UiState.Error("Title required")
            return
        }
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val id = repo.addTask(Task(title = title, description = desc))
            _uiState.value = UiState.Idle
        }
    }

    fun updateTask(task: Task) = viewModelScope.launch {
        _uiState.value = UiState.Loading
        repo.updateTask(task)
        _uiState.value = UiState.Idle
    }

    fun deleteTask(task:Task) = viewModelScope.launch {
        _uiState.value = UiState.Loading
        repo.deleteTask(task)
        _uiState.value = UiState.Idle
    }

    fun toggleDone(task: Task) = viewModelScope.launch {
        repo.updateTask(task.copy(isDone = !task.isDone, updatedAt = System.currentTimeMillis()))
    }

    fun syncFromNetwork() = viewModelScope.launch {
        _uiState.value = UiState.Loading
        val res = repo.syncWithNetwork()
        _uiState.value = if (res.isSuccess) UiState.Idle else UiState.Error(res.exceptionOrNull()?.message ?: "Sync failed")
    }
}

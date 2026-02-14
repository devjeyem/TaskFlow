package com.example.taskflow

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskflow.data.TaskDatabase
import com.example.taskflow.data.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel - Manages UI-related data and survives configuration changes
 * Connects the UI to the Repository/Database
 */
class TaskViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: TaskRepository
    
    // StateFlow that the UI observes - automatically updates when database changes
    val tasks: StateFlow<List<Task>>
    
    init {
        val database = TaskDatabase.getDatabase(application)
        val taskDao = database.taskDao()
        repository = TaskRepository(taskDao)
        
        // Convert Flow to StateFlow for Compose
        tasks = repository.allTasks.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }
    
    // Add a new task to database
    fun addTask(task: Task) {
        viewModelScope.launch {
            repository.insertTask(task)
        }
    }
    
    // Update task in database (e.g., mark as completed)
    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task)
        }
    }
    
    // Delete a task from database
    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }
    
    // Toggle task completion status
    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task.copy(isCompleted = !task.isCompleted))
        }
    }
}

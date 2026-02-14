package com.example.taskflow.data

import com.example.taskflow.Priority
import com.example.taskflow.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository - Acts as a single source of truth for data
 * Converts between Task (UI model) and TaskEntity (database model)
 */
class TaskRepository(private val taskDao: TaskDao) {
    
    // Get all tasks as Flow of Task objects
    val allTasks: Flow<List<Task>> = taskDao.getAllTasks().map { entities ->
        entities.map { it.toTask() }
    }
    
    suspend fun insertTask(task: Task) {
        taskDao.insertTask(task.toEntity())
    }
    
    suspend fun updateTask(task: Task) {
        taskDao.updateTask(task.toEntity())
    }
    
    suspend fun deleteTask(task: Task) {
        taskDao.deleteTaskById(task.id)
    }
    
    // Convert TaskEntity to Task (database -> UI)
    private fun TaskEntity.toTask(): Task {
        return Task(
            id = id,
            title = title,
            description = description,
            dueDate = dueDate,
            dueTime = dueTime,
            priority = Priority.valueOf(priority),
            isCompleted = isCompleted,
            createdAt = createdAt,
            imageUri = imageUri
        )
    }
    
    // Convert Task to TaskEntity (UI -> database)
    private fun Task.toEntity(): TaskEntity {
        return TaskEntity(
            id = id,
            title = title,
            description = description,
            dueDate = dueDate,
            dueTime = dueTime,
            priority = priority.name,
            isCompleted = isCompleted,
            createdAt = createdAt,
            imageUri = imageUri
        )
    }
}

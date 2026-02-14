package com.example.taskflow.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * DAO - Data Access Object
 * Defines all database operations (CRUD - Create, Read, Update, Delete)
 */
@Dao
interface TaskDao {
    
    // Get all tasks as a Flow (automatically updates UI when data changes)
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, dueDate ASC")
    fun getAllTasks(): Flow<List<TaskEntity>>
    
    // Insert a new task
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)
    
    // Update an existing task
    @Update
    suspend fun updateTask(task: TaskEntity)
    
    // Delete a task
    @Delete
    suspend fun deleteTask(task: TaskEntity)
    
    // Delete task by ID
    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: String)
    
    // Get a single task by ID
    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: String): TaskEntity?
}

package com.example.taskflow.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room Entity - Represents a table in the database
 * Each property becomes a column in the "tasks" table
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val dueDate: Long?,
    val dueTime: String?,
    val priority: String,  // Stored as "LOW", "MEDIUM", "HIGH"
    val isCompleted: Boolean,
    val createdAt: Long,
    val imageUri: String?  // Camera API: Stores the photo URI
)

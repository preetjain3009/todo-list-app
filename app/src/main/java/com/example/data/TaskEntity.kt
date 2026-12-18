package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.TaskPriority

/**
 * Local Room entity representing a single task stored on-device.
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val notes: String = "",
    val priority: String = TaskPriority.MEDIUM.name,
    val dueDateMillis: Long? = null,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
) {
    val taskPriority: TaskPriority
        get() = TaskPriority.entries.firstOrNull { it.name == priority } ?: TaskPriority.MEDIUM
}

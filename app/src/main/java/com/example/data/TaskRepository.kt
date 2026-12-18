package com.example.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository mediating between the UI ViewModel and the local Room DAO.
 */
interface TaskRepository {
    val allTasks: Flow<List<TaskEntity>>
    suspend fun addTask(task: TaskEntity): Long
    suspend fun restoreTasks(tasks: List<TaskEntity>)
    suspend fun updateTask(task: TaskEntity)
    suspend fun deleteTask(task: TaskEntity)
    suspend fun clearCompleted(): List<TaskEntity>
}

class LocalTaskRepository(private val taskDao: TaskDao) : TaskRepository {
    override val allTasks: Flow<List<TaskEntity>> = taskDao.observeAllTasks()

    override suspend fun addTask(task: TaskEntity): Long = taskDao.insertTask(task)

    override suspend fun restoreTasks(tasks: List<TaskEntity>) {
        if (tasks.isNotEmpty()) {
            taskDao.insertTasks(tasks)
        }
    }

    override suspend fun updateTask(task: TaskEntity) {
        taskDao.updateTask(task)
    }

    override suspend fun deleteTask(task: TaskEntity) {
        taskDao.deleteTask(task)
    }

    override suspend fun clearCompleted(): List<TaskEntity> = taskDao.clearCompletedAtomically()
}

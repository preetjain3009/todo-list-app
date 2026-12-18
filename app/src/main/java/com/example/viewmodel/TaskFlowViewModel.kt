package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.TaskEntity
import com.example.data.TaskRepository
import com.example.model.TaskFilter
import com.example.model.TaskPriority
import com.example.model.TaskSort
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Immutable snapshot of everything rendered on the Task Flow dashboard.
 */
data class TaskFlowUiState(
    val allTasks: List<TaskEntity> = emptyList(),
    val filteredTasks: List<TaskEntity> = emptyList(),
    val activeFilter: TaskFilter = TaskFilter.ALL,
    val activeSort: TaskSort = TaskSort.NEWEST,
    val totalCount: Int = 0,
    val activeCount: Int = 0,
    val completedCount: Int = 0,
    val completionProgress: Float = 0f,
    val isLoading: Boolean = true,
)

/**
 * One-off events emitted by the ViewModel for snackbar feedback and Undo actions.
 */
sealed interface TaskFlowEvent {
    data object TaskAdded : TaskFlowEvent
    data object TaskUpdated : TaskFlowEvent
    data class TaskDeleted(val task: TaskEntity) : TaskFlowEvent
    data class CompletedCleared(val removedTasks: List<TaskEntity>) : TaskFlowEvent
}

class TaskFlowViewModel(
    private val repository: TaskRepository,
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(TaskFilter.ALL)
    private val selectedSort = MutableStateFlow(TaskSort.NEWEST)

    private val _events = MutableSharedFlow<TaskFlowEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<TaskFlowEvent> = _events.asSharedFlow()

    val uiState: StateFlow<TaskFlowUiState> = combine(
        repository.allTasks,
        selectedFilter,
        selectedSort,
    ) { tasks, filter, sort ->
        val completed = tasks.count { it.isCompleted }
        val active = tasks.size - completed
        val filtered = when (filter) {
            TaskFilter.ALL -> tasks
            TaskFilter.ACTIVE -> tasks.filter { !it.isCompleted }
            TaskFilter.COMPLETED -> tasks.filter { it.isCompleted }
        }
        val sorted = sortTasks(filtered, sort)
        val progress = if (tasks.isEmpty()) 0f else completed.toFloat() / tasks.size.toFloat()

        TaskFlowUiState(
            allTasks = tasks,
            filteredTasks = sorted,
            activeFilter = filter,
            activeSort = sort,
            totalCount = tasks.size,
            activeCount = active,
            completedCount = completed,
            completionProgress = progress,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TaskFlowUiState(),
    )

    fun setFilter(filter: TaskFilter) {
        selectedFilter.value = filter
    }

    fun setSort(sort: TaskSort) {
        selectedSort.value = sort
    }

    fun addTask(
        title: String,
        notes: String = "",
        priority: TaskPriority = TaskPriority.MEDIUM,
        dueDateMillis: Long? = null,
    ): Boolean {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return false

        val now = System.currentTimeMillis()
        val task = TaskEntity(
            title = cleanTitle,
            notes = notes.trim(),
            priority = priority.name,
            dueDateMillis = dueDateMillis,
            isCompleted = false,
            createdAt = now,
            updatedAt = now,
        )
        viewModelScope.launch {
            repository.addTask(task)
            _events.emit(TaskFlowEvent.TaskAdded)
        }
        return true
    }

    fun updateTask(
        task: TaskEntity,
        newTitle: String,
        newNotes: String,
        newPriority: TaskPriority,
        newDueDateMillis: Long? = task.dueDateMillis,
    ): Boolean {
        val cleanTitle = newTitle.trim()
        if (cleanTitle.isEmpty()) return false

        val updated = task.copy(
            title = cleanTitle,
            notes = newNotes.trim(),
            priority = newPriority.name,
            dueDateMillis = newDueDateMillis,
            updatedAt = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            repository.updateTask(updated)
            _events.emit(TaskFlowEvent.TaskUpdated)
        }
        return true
    }

    fun toggleTaskCompletion(task: TaskEntity) {
        viewModelScope.launch {
            repository.updateTask(
                task.copy(
                    isCompleted = !task.isCompleted,
                    updatedAt = System.currentTimeMillis(),
                )
            )
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
            _events.emit(TaskFlowEvent.TaskDeleted(task))
        }
    }

    fun clearCompletedTasks() {
        viewModelScope.launch {
            val removed = repository.clearCompleted()
            if (removed.isNotEmpty()) {
                _events.emit(TaskFlowEvent.CompletedCleared(removed))
            }
        }
    }

    fun restoreTasks(tasks: List<TaskEntity>) {
        viewModelScope.launch {
            repository.restoreTasks(tasks)
        }
    }

    private fun sortTasks(tasks: List<TaskEntity>, sort: TaskSort): List<TaskEntity> {
        val comparator: Comparator<TaskEntity> = when (sort) {
            TaskSort.NEWEST -> compareBy<TaskEntity> { it.isCompleted }
                .thenByDescending { it.createdAt }

            TaskSort.PRIORITY -> compareBy<TaskEntity> { it.isCompleted }
                .thenByDescending { it.taskPriority.sortOrder }
                .thenBy { it.dueDateMillis ?: Long.MAX_VALUE }
                .thenByDescending { it.createdAt }

            TaskSort.DUE_DATE -> compareBy<TaskEntity> { it.isCompleted }
                .thenBy { it.dueDateMillis ?: Long.MAX_VALUE }
                .thenByDescending { it.taskPriority.sortOrder }
                .thenByDescending { it.createdAt }
        }
        return tasks.sortedWith(comparator)
    }
}

class TaskFlowViewModelFactory(
    private val repository: TaskRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskFlowViewModel::class.java)) {
            return TaskFlowViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

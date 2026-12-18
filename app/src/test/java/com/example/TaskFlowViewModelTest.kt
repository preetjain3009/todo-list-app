package com.example

import com.example.data.TaskEntity
import com.example.data.TaskRepository
import com.example.model.TaskFilter
import com.example.model.TaskPriority
import com.example.viewmodel.TaskFlowViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TaskFlowViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeTaskRepository
    private lateinit var viewModel: TaskFlowViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeTaskRepository()
        viewModel = TaskFlowViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.collectUiState() = backgroundScope.launch {
        viewModel.uiState.collect()
    }

    @Test
    fun `add task rejects blank titles and stores trimmed valid titles`() = runTest {
        collectUiState()

        assertFalse(viewModel.addTask("   "))
        assertTrue(viewModel.addTask("  Prepare slides  ", "Quarterly review", TaskPriority.HIGH))
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, state.totalCount)
        assertEquals(1, state.activeCount)
        assertEquals(0, state.completedCount)
        assertEquals("Prepare slides", state.allTasks.first().title)
        assertEquals(TaskPriority.HIGH, state.allTasks.first().taskPriority)
    }

    @Test
    fun `toggle completion updates counts progress and filters`() = runTest {
        collectUiState()

        viewModel.addTask("First task")
        viewModel.addTask("Second task")
        advanceUntilIdle()

        val firstTask = viewModel.uiState.value.allTasks.first()
        viewModel.toggleTaskCompletion(firstTask)
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.totalCount)
        assertEquals(1, viewModel.uiState.value.activeCount)
        assertEquals(1, viewModel.uiState.value.completedCount)
        assertEquals(0.5f, viewModel.uiState.value.completionProgress, 0.001f)

        viewModel.setFilter(TaskFilter.ACTIVE)
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.filteredTasks.size)
        assertFalse(viewModel.uiState.value.filteredTasks.first().isCompleted)

        viewModel.setFilter(TaskFilter.COMPLETED)
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.filteredTasks.size)
        assertTrue(viewModel.uiState.value.filteredTasks.first().isCompleted)
    }

    @Test
    fun `edit delete clear completed and undo restore work accurately`() = runTest {
        collectUiState()

        viewModel.addTask("Draft email")
        viewModel.addTask("Buy groceries")
        advanceUntilIdle()

        val draft = viewModel.uiState.value.allTasks.first { it.title == "Draft email" }
        assertTrue(viewModel.updateTask(draft, "Send email", "To design team", TaskPriority.LOW))
        advanceUntilIdle()

        val updated = viewModel.uiState.value.allTasks.first { it.id == draft.id }
        assertEquals("Send email", updated.title)
        assertEquals("To design team", updated.notes)
        assertEquals(TaskPriority.LOW, updated.taskPriority)

        // Complete one and clear completed
        viewModel.toggleTaskCompletion(updated)
        advanceUntilIdle()
        viewModel.clearCompletedTasks()
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.totalCount)
        assertEquals(0, viewModel.uiState.value.completedCount)

        // Restore cleared task (undo)
        viewModel.restoreTasks(listOf(updated.copy(isCompleted = true)))
        advanceUntilIdle()
        assertEquals(2, viewModel.uiState.value.totalCount)
        assertEquals(1, viewModel.uiState.value.completedCount)

        // Delete remaining active task
        val groceries = viewModel.uiState.value.allTasks.first { it.title == "Buy groceries" }
        viewModel.deleteTask(groceries)
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.totalCount)
    }

    @Test
    fun `sort by priority orders high medium low and keeps completed below active`() = runTest {
        collectUiState()

        val tomorrow = com.example.util.DueDateUtils.startOfDayMillis(1)
        val nextWeek = com.example.util.DueDateUtils.startOfDayMillis(7)

        viewModel.addTask("Low task", priority = TaskPriority.LOW, dueDateMillis = tomorrow)
        viewModel.addTask("High later", priority = TaskPriority.HIGH, dueDateMillis = nextWeek)
        viewModel.addTask("Medium task", priority = TaskPriority.MEDIUM, dueDateMillis = tomorrow)
        viewModel.addTask("High soon", priority = TaskPriority.HIGH, dueDateMillis = tomorrow)
        advanceUntilIdle()

        val lowTask = viewModel.uiState.value.allTasks.first { it.title == "Low task" }
        viewModel.toggleTaskCompletion(lowTask)
        viewModel.setSort(com.example.model.TaskSort.PRIORITY)
        advanceUntilIdle()

        assertEquals(
            listOf("High soon", "High later", "Medium task", "Low task"),
            viewModel.uiState.value.filteredTasks.map { it.title },
        )
    }

    @Test
    fun `sort by due date orders earliest first with undated tasks last`() = runTest {
        collectUiState()

        val yesterday = com.example.util.DueDateUtils.startOfDayMillis(-1)
        val today = com.example.util.DueDateUtils.startOfDayMillis(0)
        val nextWeek = com.example.util.DueDateUtils.startOfDayMillis(7)

        viewModel.addTask("No date", priority = TaskPriority.HIGH, dueDateMillis = null)
        viewModel.addTask("Next week", priority = TaskPriority.LOW, dueDateMillis = nextWeek)
        viewModel.addTask("Overdue", priority = TaskPriority.MEDIUM, dueDateMillis = yesterday)
        viewModel.addTask("Today", priority = TaskPriority.LOW, dueDateMillis = today)
        advanceUntilIdle()

        viewModel.setSort(com.example.model.TaskSort.DUE_DATE)
        advanceUntilIdle()

        assertEquals(
            listOf("Overdue", "Today", "Next week", "No date"),
            viewModel.uiState.value.filteredTasks.map { it.title },
        )

        // Verify status detection
        assertEquals(
            com.example.util.DueDateStatus.OVERDUE,
            com.example.util.DueDateUtils.statusFor(yesterday, isCompleted = false),
        )
        assertEquals(
            com.example.util.DueDateStatus.TODAY,
            com.example.util.DueDateUtils.statusFor(today, isCompleted = false),
        )
        assertEquals(
            com.example.util.DueDateStatus.UPCOMING,
            com.example.util.DueDateUtils.statusFor(nextWeek, isCompleted = false),
        )
        // Completed past-due task is NOT shown as overdue
        assertEquals(
            com.example.util.DueDateStatus.UPCOMING,
            com.example.util.DueDateUtils.statusFor(yesterday, isCompleted = true),
        )
    }

    @Test
    fun `utc to local date picker conversion round trips cleanly`() {
        val localToday = com.example.util.DueDateUtils.startOfDayMillis(0)
        val utc = com.example.util.DueDateUtils.localStartOfDayToUtcDatePickerMillis(localToday)
        val roundTripped = com.example.util.DueDateUtils.utcDatePickerMillisToLocalStartOfDay(utc)
        assertEquals(localToday, roundTripped)
    }
}

private class FakeTaskRepository : TaskRepository {
    private var nextId = 1L
    private val items = MutableStateFlow<List<TaskEntity>>(emptyList())

    override val allTasks: Flow<List<TaskEntity>> = items.asStateFlow()

    override suspend fun addTask(task: TaskEntity): Long {
        val id = if (task.id == 0L) nextId++ else task.id
        val saved = task.copy(id = id)
        items.value = (items.value + saved).sortedWith(
            compareBy<TaskEntity> { it.isCompleted }.thenByDescending { it.createdAt }
        )
        return id
    }

    override suspend fun restoreTasks(tasks: List<TaskEntity>) {
        val current = items.value.associateBy { it.id }.toMutableMap()
        tasks.forEach { current[it.id] = it }
        items.value = current.values.sortedWith(
            compareBy<TaskEntity> { it.isCompleted }.thenByDescending { it.createdAt }
        )
    }

    override suspend fun updateTask(task: TaskEntity) {
        items.value = items.value
            .map { if (it.id == task.id) task else it }
            .sortedWith(compareBy<TaskEntity> { it.isCompleted }.thenByDescending { it.createdAt })
    }

    override suspend fun deleteTask(task: TaskEntity) {
        items.value = items.value.filterNot { it.id == task.id }
    }

    override suspend fun clearCompleted(): List<TaskEntity> {
        val removed = items.value.filter { it.isCompleted }
        items.value = items.value.filterNot { it.isCompleted }
        return removed
    }
}

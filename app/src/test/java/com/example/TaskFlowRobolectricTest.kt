package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.LocalTaskRepository
import com.example.data.TaskDatabase
import com.example.data.TaskEntity
import com.example.ui.screen.TaskFlowScreen
import com.example.ui.theme.TaskFlowTheme
import com.example.viewmodel.TaskFlowViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class TaskFlowRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var database: TaskDatabase
    private lateinit var repository: LocalTaskRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, TaskDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = LocalTaskRepository(database.taskDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `app name matches Task Flow`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Task Flow", context.getString(R.string.app_name))
    }

    @Test
    fun `room repository persists updates and clears completed tasks`() = runBlocking {
        val id1 = repository.addTask(TaskEntity(title = "Task One"))
        val id2 = repository.addTask(TaskEntity(title = "Task Two"))

        val initial = repository.allTasks.first()
        assertEquals(2, initial.size)

        val taskOne = initial.first { it.id == id1 }
        repository.updateTask(taskOne.copy(isCompleted = true))

        val removed = repository.clearCompleted()
        assertEquals(1, removed.size)
        assertEquals(id1, removed.first().id)

        val remaining = repository.allTasks.first()
        assertEquals(1, remaining.size)
        assertEquals(id2, remaining.first().id)
    }

    @Test
    fun `empty state shows and quick add creates a visible task`() {
        val viewModel = TaskFlowViewModel(repository)

        composeRule.setContent {
            TaskFlowTheme {
                TaskFlowScreen(viewModel = viewModel)
            }
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule.onNodeWithTag("empty_state_all").assertExists()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("empty_state_all").assertIsDisplayed()

        composeRule.onNodeWithTag("quick_add_input").performTextInput("Ship Task Flow")
        composeRule.onNodeWithTag("quick_add_button").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule.onNodeWithText("Ship Task Flow").assertExists()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithText("Ship Task Flow").assertIsDisplayed()
    }

    @Test
    fun `filter chips separate active and completed tasks`() = runBlocking {
        val activeId = repository.addTask(TaskEntity(title = "Active task", isCompleted = false))
        val doneId = repository.addTask(TaskEntity(title = "Done task", isCompleted = true))
        val viewModel = TaskFlowViewModel(repository)

        composeRule.setContent {
            TaskFlowTheme {
                TaskFlowScreen(viewModel = viewModel)
            }
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule.onNodeWithTag("task_item_$activeId").assertExists()
                composeRule.onNodeWithTag("task_item_$doneId").assertExists()
                true
            }.getOrDefault(false)
        }

        composeRule.onNodeWithTag("task_item_$activeId").assertIsDisplayed()
        composeRule.onNodeWithTag("task_item_$doneId").assertIsDisplayed()

        composeRule.onNodeWithTag("filter_chip_active").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("task_item_$activeId").assertIsDisplayed()
        composeRule.onNodeWithTag("task_item_$doneId").assertDoesNotExist()

        composeRule.onNodeWithTag("filter_chip_completed").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("task_item_$doneId").assertIsDisplayed()
        composeRule.onNodeWithTag("task_item_$activeId").assertDoesNotExist()
    }

    @Test
    fun `due date badge displays and sort menu switches between priority and due date`() = runBlocking {
        val today = com.example.util.DueDateUtils.startOfDayMillis(0)
        val idWithDue = repository.addTask(
            TaskEntity(
                title = "Urgent launch",
                priority = com.example.model.TaskPriority.HIGH.name,
                dueDateMillis = today,
            )
        )
        val viewModel = TaskFlowViewModel(repository)

        composeRule.setContent {
            TaskFlowTheme {
                TaskFlowScreen(viewModel = viewModel)
            }
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule.onNodeWithTag("task_due_$idWithDue", useUnmergedTree = true).assertExists()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("task_due_$idWithDue", useUnmergedTree = true).assertIsDisplayed()

        composeRule.onNodeWithTag("sort_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sort_option_priority").performClick()
        composeRule.waitForIdle()
        assertEquals(com.example.model.TaskSort.PRIORITY, viewModel.uiState.value.activeSort)

        composeRule.onNodeWithTag("sort_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sort_option_due_date").performClick()
        composeRule.waitForIdle()
        assertEquals(com.example.model.TaskSort.DUE_DATE, viewModel.uiState.value.activeSort)
    }
}

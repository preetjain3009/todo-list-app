package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.LocalTaskRepository
import com.example.data.TaskDatabase
import com.example.data.TaskEntity
import com.example.model.TaskPriority
import com.example.ui.screen.TaskFlowScreen
import com.example.ui.theme.TaskFlowTheme
import com.example.util.DueDateUtils
import com.example.viewmodel.TaskFlowViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class TaskFlowFullAuditTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val createdDbNames = mutableListOf<String>()

    @After
    fun cleanUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        createdDbNames.forEach { context.deleteDatabase(it) }
    }

    private fun openDiskDb(name: String): TaskDatabase {
        if (!createdDbNames.contains(name)) createdDbNames.add(name)
        val context = ApplicationProvider.getApplicationContext<Context>()
        return Room.databaseBuilder(context, TaskDatabase::class.java, name)
            .addMigrations(TaskDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()
    }

    @Test
    fun `disk persistence preserves tasks across database close and reopen`() = runBlocking {
        val dbName = "audit_persist_test.db"
        val dueTomorrow = DueDateUtils.startOfDayMillis(1)

        // First app session: add, edit, and complete tasks
        val dbSession1 = openDiskDb(dbName)
        val repo1 = LocalTaskRepository(dbSession1.taskDao())
        val activeId = repo1.addTask(
            TaskEntity(
                title = "Prepare demo",
                notes = "Review slides",
                priority = TaskPriority.HIGH.name,
                dueDateMillis = dueTomorrow,
            )
        )
        val doneId = repo1.addTask(
            TaskEntity(
                title = "Book venue",
                priority = TaskPriority.LOW.name,
                isCompleted = true,
            )
        )
        dbSession1.close()

        // Second app session (simulating app restart): reopen same SQLite file
        val dbSession2 = openDiskDb(dbName)
        val repo2 = LocalTaskRepository(dbSession2.taskDao())
        val reloaded = repo2.allTasks.first()
        dbSession2.close()

        assertEquals(2, reloaded.size)
        val reloadedActive = reloaded.first { it.id == activeId }
        assertEquals("Prepare demo", reloadedActive.title)
        assertEquals("Review slides", reloadedActive.notes)
        assertEquals(TaskPriority.HIGH, reloadedActive.taskPriority)
        assertEquals(dueTomorrow, reloadedActive.dueDateMillis)
        assertFalse(reloadedActive.isCompleted)

        val reloadedDone = reloaded.first { it.id == doneId }
        assertEquals("Book venue", reloadedDone.title)
        assertTrue(reloadedDone.isCompleted)
        assertNull(reloadedDone.dueDateMillis)
    }

    @Test
    fun `migration 1 to 2 preserves existing v1 tasks and supports new dueDateMillis`() = runBlocking {
        val dbName = "audit_migration_test.db"
        createdDbNames.add(dbName)
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()

        // Create legacy v1 schema manually without dueDateMillis column
        val rawDb = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        rawDb.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `tasks` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `title` TEXT NOT NULL,
                `notes` TEXT NOT NULL,
                `priority` TEXT NOT NULL,
                `isCompleted` INTEGER NOT NULL,
                `createdAt` INTEGER NOT NULL,
                `updatedAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        rawDb.execSQL(
            """
            INSERT INTO tasks (title, notes, priority, isCompleted, createdAt, updatedAt)
            VALUES ('Legacy task', 'Created before v2', 'HIGH', 0, 1000, 1000)
            """.trimIndent()
        )
        rawDb.version = 1
        rawDb.close()

        // Open with Room v2 and verify migration ran cleanly with data preserved
        val migratedDb = openDiskDb(dbName)
        val repo = LocalTaskRepository(migratedDb.taskDao())
        val tasksAfterMigration = repo.allTasks.first()

        assertEquals(1, tasksAfterMigration.size)
        assertEquals("Legacy task", tasksAfterMigration.first().title)
        assertEquals("Created before v2", tasksAfterMigration.first().notes)
        assertEquals(TaskPriority.HIGH, tasksAfterMigration.first().taskPriority)
        assertNull(tasksAfterMigration.first().dueDateMillis)

        // Verify saving new task with dueDateMillis works on migrated schema
        val today = DueDateUtils.startOfDayMillis(0)
        repo.addTask(TaskEntity(title = "Post-migration task", dueDateMillis = today))
        val updated = repo.allTasks.first()
        assertEquals(2, updated.size)
        assertEquals(today, updated.first { it.title == "Post-migration task" }.dueDateMillis)
        migratedDb.close()
    }

    @Test
    fun `end to end UI flow covers add edit complete filter clear completed and delete`() = runBlocking {
        val dbName = "audit_e2e_ui.db"
        val db = openDiskDb(dbName)
        val repo = LocalTaskRepository(db.taskDao())
        val viewModel = TaskFlowViewModel(repo)

        composeRule.setContent {
            TaskFlowTheme {
                TaskFlowScreen(viewModel = viewModel)
            }
        }

        // 1. Add a High-priority task via quick-add
        composeRule.onNodeWithTag("quick_priority_high").performClick()
        composeRule.onNodeWithTag("quick_add_input").performTextInput("Initial task")
        composeRule.onNodeWithTag("quick_add_button").performClick()
        composeRule.waitUntil(5_000) {
            runCatching {
                composeRule.onNodeWithText("Initial task").assertExists()
                true
            }.getOrDefault(false)
        }

        val createdId = repo.allTasks.first().first { it.title == "Initial task" }.id
        assertEquals(TaskPriority.HIGH, repo.allTasks.first().first().taskPriority)

        // 2. Edit task title, notes, priority, and due date
        composeRule.onNodeWithTag("task_edit_$createdId", useUnmergedTree = true).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("editor_title_input").performTextClearance()
        composeRule.onNodeWithTag("editor_title_input").performTextInput("Edited task")
        composeRule.onNodeWithTag("editor_notes_input").performTextInput("Updated details")
        composeRule.onNodeWithTag("editor_priority_low").performClick()
        composeRule.onNodeWithTag("editor_due_tomorrow").performClick()
        composeRule.onNodeWithTag("editor_save_button").performClick()

        composeRule.waitUntil(5_000) {
            runCatching {
                composeRule.onNodeWithText("Edited task").assertExists()
                true
            }.getOrDefault(false)
        }
        val editedTask = repo.allTasks.first().first { it.id == createdId }
        assertEquals("Updated details", editedTask.notes)
        assertEquals(TaskPriority.LOW, editedTask.taskPriority)
        assertTrue(editedTask.dueDateMillis != null)

        // 3. Complete task & check filtering
        composeRule.onNodeWithTag("task_checkbox_$createdId", useUnmergedTree = true).performClick()
        composeRule.waitUntil(5_000) {
            runCatching { runBlocking { repo.allTasks.first().first().isCompleted } }.getOrDefault(false)
        }

        composeRule.onNodeWithTag("filter_chip_active").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("empty_state_active").assertIsDisplayed()

        composeRule.onNodeWithTag("filter_chip_completed").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Edited task").assertIsDisplayed()

        // 4. Clear completed via confirmation dialog
        composeRule.onNodeWithTag("clear_completed_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("confirm_clear_button").performClick()
        composeRule.waitUntil(5_000) {
            runCatching { runBlocking { repo.allTasks.first().isEmpty() } }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("empty_state_completed").assertIsDisplayed()

        // 5. Add another task on ALL filter and delete it individually
        composeRule.onNodeWithTag("filter_chip_all").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quick_add_input").performTextInput("Temp task")
        composeRule.onNodeWithTag("quick_add_button").performClick()
        composeRule.waitUntil(5_000) {
            runCatching {
                composeRule.onNodeWithText("Temp task").assertExists()
                true
            }.getOrDefault(false)
        }
        val tempId = repo.allTasks.first().first { it.title == "Temp task" }.id
        composeRule.onNodeWithTag("task_delete_$tempId", useUnmergedTree = true).performClick()
        composeRule.waitUntil(5_000) {
            runCatching { runBlocking { repo.allTasks.first().isEmpty() } }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("empty_state_all").assertIsDisplayed()

        db.close()
    }
}

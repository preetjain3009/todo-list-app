package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.LocalTaskRepository
import com.example.data.TaskDatabase
import com.example.ui.screen.TaskFlowScreen
import com.example.ui.theme.TaskFlowTheme
import com.example.viewmodel.TaskFlowViewModel
import com.example.viewmodel.TaskFlowViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: TaskFlowViewModel by viewModels {
        val database = TaskDatabase.getInstance(applicationContext)
        TaskFlowViewModelFactory(LocalTaskRepository(database.taskDao()))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TaskFlowTheme {
                TaskFlowScreen(viewModel = viewModel)
            }
        }
    }
}

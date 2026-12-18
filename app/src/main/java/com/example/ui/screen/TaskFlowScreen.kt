package com.example.ui.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.TaskEntity
import com.example.model.TaskFilter
import com.example.model.TaskPriority
import com.example.model.TaskSort
import com.example.ui.components.ClearCompletedConfirmDialog
import com.example.ui.components.EmptyTasksState
import com.example.ui.components.QuickAddTaskBar
import com.example.ui.components.SaasGradientButton
import com.example.ui.components.SidebarContent
import com.example.ui.components.StatsSummaryRow
import com.example.ui.components.TaskDueDatePickerDialog
import com.example.ui.components.TaskEditorSheet
import com.example.ui.components.TaskItemCard
import com.example.ui.components.WelcomeBannerCard
import com.example.ui.theme.FlowBlue
import com.example.ui.theme.FlowBlueSoft
import com.example.ui.theme.FlowCoral
import com.example.ui.theme.FlowCoralSoft
import com.example.ui.theme.FlowOutlineLight
import com.example.ui.theme.FlowPurple
import com.example.ui.theme.FlowShadowAmbient
import com.example.ui.theme.FlowShadowSpot
import com.example.ui.theme.FlowSurfaceSubtleLight
import com.example.viewmodel.TaskFlowEvent
import com.example.viewmodel.TaskFlowUiState
import com.example.viewmodel.TaskFlowViewModel
import kotlinx.coroutines.launch

@Composable
fun TaskFlowScreen(
    viewModel: TaskFlowViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var quickAddText by rememberSaveable { mutableStateOf("") }
    var quickAddPriorityName by rememberSaveable { mutableStateOf(TaskPriority.MEDIUM.name) }
    val quickAddPriority = remember(quickAddPriorityName) {
        TaskPriority.entries.firstOrNull { it.name == quickAddPriorityName } ?: TaskPriority.MEDIUM
    }
    var quickAddDueDateMillis by rememberSaveable { mutableStateOf<Long?>(null) }
    var showQuickDatePicker by rememberSaveable { mutableStateOf(false) }

    var isEditorOpen by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var showClearConfirm by rememberSaveable { mutableStateOf(false) }

    // Listen for one-off CRUD events and present snackbar feedback with Undo
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            snackbarHostState.currentSnackbarData?.dismiss()
            when (event) {
                TaskFlowEvent.TaskAdded -> {
                    snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_task_added),
                        duration = SnackbarDuration.Short,
                    )
                }
                TaskFlowEvent.TaskUpdated -> {
                    snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_task_updated),
                        duration = SnackbarDuration.Short,
                    )
                }
                is TaskFlowEvent.TaskDeleted -> {
                    val result = snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_task_deleted),
                        actionLabel = context.getString(R.string.action_undo),
                        duration = SnackbarDuration.Long,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.restoreTasks(listOf(event.task))
                    }
                }
                is TaskFlowEvent.CompletedCleared -> {
                    val result = snackbarHostState.showSnackbar(
                        message = context.getString(
                            R.string.snackbar_cleared_completed,
                            event.removedTasks.size,
                        ),
                        actionLabel = context.getString(R.string.action_undo),
                        duration = SnackbarDuration.Long,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.restoreTasks(event.removedTasks)
                    }
                }
            }
        }
    }

    val openNewTaskEditor = {
        editingTask = null
        isEditorOpen = true
    }

    val openEditTaskEditor: (TaskEntity) -> Unit = { task ->
        editingTask = task
        isEditorOpen = true
    }

    val handleQuickAdd = {
        if (
            viewModel.addTask(
                title = quickAddText,
                priority = quickAddPriority,
                dueDateMillis = quickAddDueDateMillis,
            )
        ) {
            quickAddText = ""
            quickAddPriorityName = TaskPriority.MEDIUM.name
            quickAddDueDateMillis = null
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 720.dp

        if (isWideScreen) {
            PermanentNavigationDrawer(
                drawerContent = {
                    SidebarContent(
                        activeFilter = uiState.activeFilter,
                        totalCount = uiState.totalCount,
                        activeCount = uiState.activeCount,
                        completedCount = uiState.completedCount,
                        onSelectFilter = viewModel::setFilter,
                        onClearCompleted = {
                            if (uiState.completedCount > 0) showClearConfirm = true
                        },
                        modifier = Modifier
                            .statusBarsPadding()
                            .navigationBarsPadding(),
                    )
                },
            ) {
                DashboardScaffold(
                    uiState = uiState,
                    quickAddText = quickAddText,
                    quickAddPriority = quickAddPriority,
                    quickAddDueDateMillis = quickAddDueDateMillis,
                    snackbarHostState = snackbarHostState,
                    showMenuButton = false,
                    onMenuClick = {},
                    onQuickAddChange = { quickAddText = it },
                    onQuickAddPriorityChange = { quickAddPriorityName = it.name },
                    onQuickAddPickDate = { showQuickDatePicker = true },
                    onQuickAddClearDate = { quickAddDueDateMillis = null },
                    onQuickAddSubmit = handleQuickAdd,
                    onSelectFilter = viewModel::setFilter,
                    onSelectSort = viewModel::setSort,
                    onToggleComplete = viewModel::toggleTaskCompletion,
                    onEditTask = openEditTaskEditor,
                    onDeleteTask = viewModel::deleteTask,
                    onNewTaskClick = openNewTaskEditor,
                    onClearCompletedClick = {
                        if (uiState.completedCount > 0) showClearConfirm = true
                    },
                )
            }
        } else {
            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    SidebarContent(
                        activeFilter = uiState.activeFilter,
                        totalCount = uiState.totalCount,
                        activeCount = uiState.activeCount,
                        completedCount = uiState.completedCount,
                        onSelectFilter = { filter ->
                            viewModel.setFilter(filter)
                            scope.launch { drawerState.close() }
                        },
                        onClearCompleted = {
                            scope.launch { drawerState.close() }
                            if (uiState.completedCount > 0) showClearConfirm = true
                        },
                        onCloseDrawer = { scope.launch { drawerState.close() } },
                        modifier = Modifier
                            .statusBarsPadding()
                            .navigationBarsPadding(),
                    )
                },
            ) {
                DashboardScaffold(
                    uiState = uiState,
                    quickAddText = quickAddText,
                    quickAddPriority = quickAddPriority,
                    quickAddDueDateMillis = quickAddDueDateMillis,
                    snackbarHostState = snackbarHostState,
                    showMenuButton = true,
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onQuickAddChange = { quickAddText = it },
                    onQuickAddPriorityChange = { quickAddPriorityName = it.name },
                    onQuickAddPickDate = { showQuickDatePicker = true },
                    onQuickAddClearDate = { quickAddDueDateMillis = null },
                    onQuickAddSubmit = handleQuickAdd,
                    onSelectFilter = viewModel::setFilter,
                    onSelectSort = viewModel::setSort,
                    onToggleComplete = viewModel::toggleTaskCompletion,
                    onEditTask = openEditTaskEditor,
                    onDeleteTask = viewModel::deleteTask,
                    onNewTaskClick = openNewTaskEditor,
                    onClearCompletedClick = {
                        if (uiState.completedCount > 0) showClearConfirm = true
                    },
                )
            }
        }
    }

    if (showQuickDatePicker) {
        TaskDueDatePickerDialog(
            initialDueDateMillis = quickAddDueDateMillis,
            onDismiss = { showQuickDatePicker = false },
            onDateSelected = { picked ->
                quickAddDueDateMillis = picked
                showQuickDatePicker = false
            },
        )
    }

    if (isEditorOpen) {
        TaskEditorSheet(
            editingTask = editingTask,
            onDismiss = { isEditorOpen = false },
            onSave = { title, notes, priority, dueDateMillis ->
                val target = editingTask
                val saved = if (target == null) {
                    viewModel.addTask(title, notes, priority, dueDateMillis)
                } else {
                    viewModel.updateTask(target, title, notes, priority, dueDateMillis)
                }
                if (saved) {
                    isEditorOpen = false
                }
            },
        )
    }

    if (showClearConfirm) {
        ClearCompletedConfirmDialog(
            completedCount = uiState.completedCount,
            onDismiss = { showClearConfirm = false },
            onConfirm = {
                showClearConfirm = false
                viewModel.clearCompletedTasks()
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardScaffold(
    uiState: TaskFlowUiState,
    quickAddText: String,
    quickAddPriority: TaskPriority,
    quickAddDueDateMillis: Long?,
    snackbarHostState: SnackbarHostState,
    showMenuButton: Boolean,
    onMenuClick: () -> Unit,
    onQuickAddChange: (String) -> Unit,
    onQuickAddPriorityChange: (TaskPriority) -> Unit,
    onQuickAddPickDate: () -> Unit,
    onQuickAddClearDate: () -> Unit,
    onQuickAddSubmit: () -> Unit,
    onSelectFilter: (TaskFilter) -> Unit,
    onSelectSort: (TaskSort) -> Unit,
    onToggleComplete: (TaskEntity) -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onNewTaskClick: () -> Unit,
    onClearCompletedClick: () -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                    ),
                    navigationIcon = {
                        if (showMenuButton) {
                            IconButton(
                                onClick = onMenuClick,
                                modifier = Modifier.testTag("open_sidebar_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Menu,
                                    contentDescription = stringResource(id = R.string.cd_open_menu),
                                )
                            }
                        }
                    },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (showMenuButton) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .shadow(
                                            elevation = 5.dp,
                                            shape = RoundedCornerShape(10.dp),
                                            ambientColor = FlowBlue.copy(alpha = 0.25f),
                                            spotColor = FlowPurple.copy(alpha = 0.30f),
                                        )
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            Brush.linearGradient(listOf(FlowBlue, FlowPurple))
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DoneAll,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            Text(
                                text = stringResource(id = R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    },
                    actions = {
                        if (uiState.completedCount > 0) {
                            IconButton(
                                onClick = onClearCompletedClick,
                                modifier = Modifier.testTag("topbar_clear_completed_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteSweep,
                                    contentDescription = stringResource(id = R.string.action_clear_completed),
                                    tint = FlowCoral,
                                )
                            }
                        }
                    },
                )
                HorizontalDivider(color = FlowOutlineLight.copy(alpha = 0.8f), thickness = 1.dp)
            }
        },
        floatingActionButton = {
            SaasGradientButton(
                onClick = onNewTaskClick,
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                modifier = Modifier.testTag("fab_new_task"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(id = R.string.action_new_task),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 800.dp)
                    .fillMaxSize()
                    .testTag("task_list"),
                contentPadding = PaddingValues(
                    start = 18.dp,
                    end = 18.dp,
                    top = 12.dp,
                    bottom = 108.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "welcome_banner") {
                    WelcomeBannerCard(
                        totalCount = uiState.totalCount,
                        completedCount = uiState.completedCount,
                        progress = uiState.completionProgress,
                    )
                }

                item(key = "stats_row") {
                    StatsSummaryRow(
                        totalCount = uiState.totalCount,
                        activeCount = uiState.activeCount,
                        completedCount = uiState.completedCount,
                        activeFilter = uiState.activeFilter,
                        onFilterClick = onSelectFilter,
                    )
                }

                item(key = "quick_add") {
                    QuickAddTaskBar(
                        value = quickAddText,
                        selectedPriority = quickAddPriority,
                        selectedDueDateMillis = quickAddDueDateMillis,
                        onValueChange = onQuickAddChange,
                        onPriorityChange = onQuickAddPriorityChange,
                        onPickDueDateClick = onQuickAddPickDate,
                        onClearDueDate = onQuickAddClearDate,
                        onSubmit = onQuickAddSubmit,
                    )
                }

                item(key = "filter_header") {
                    FilterAndHeaderBar(
                        activeFilter = uiState.activeFilter,
                        activeSort = uiState.activeSort,
                        totalCount = uiState.totalCount,
                        activeCount = uiState.activeCount,
                        completedCount = uiState.completedCount,
                        onSelectFilter = onSelectFilter,
                        onSelectSort = onSelectSort,
                        onClearCompleted = onClearCompletedClick,
                    )
                }

                if (uiState.filteredTasks.isEmpty() && !uiState.isLoading) {
                    item(key = "empty_state") {
                        EmptyTasksState(
                            filter = uiState.activeFilter,
                            onCreateFirstTask = onNewTaskClick,
                        )
                    }
                } else {
                    items(
                        items = uiState.filteredTasks,
                        key = { it.id },
                    ) { task ->
                        TaskItemCard(
                            task = task,
                            onToggleComplete = { onToggleComplete(task) },
                            onEdit = { onEditTask(task) },
                            onDelete = { onDeleteTask(task) },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterAndHeaderBar(
    activeFilter: TaskFilter,
    activeSort: TaskSort,
    totalCount: Int,
    activeCount: Int,
    completedCount: Int,
    onSelectFilter: (TaskFilter) -> Unit,
    onSelectSort: (TaskSort) -> Unit,
    onClearCompleted: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val headingRes = when (activeFilter) {
                TaskFilter.ALL -> R.string.section_heading_all
                TaskFilter.ACTIVE -> R.string.section_heading_active
                TaskFilter.COMPLETED -> R.string.section_heading_completed
            }
            Text(
                text = stringResource(id = headingRes),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )

            SortMenuButton(
                activeSort = activeSort,
                onSelectSort = onSelectSort,
            )
        }

        if (completedCount > 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = onClearCompleted,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(FlowCoralSoft.copy(alpha = 0.65f))
                        .testTag("clear_completed_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteSweep,
                        contentDescription = null,
                        tint = FlowCoral,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(id = R.string.action_clear_completed_count, completedCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = FlowCoral,
                    )
                }
            }
        }

        // Sleek SaaS segmented pill control track
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(FlowSurfaceSubtleLight)
                .border(1.dp, FlowOutlineLight, RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            SegmentedFilterPill(
                label = stringResource(id = R.string.filter_all),
                count = totalCount,
                selected = activeFilter == TaskFilter.ALL,
                testTag = "filter_chip_all",
                onClick = { onSelectFilter(TaskFilter.ALL) },
                modifier = Modifier.weight(1f),
            )
            SegmentedFilterPill(
                label = stringResource(id = R.string.filter_active),
                count = activeCount,
                selected = activeFilter == TaskFilter.ACTIVE,
                testTag = "filter_chip_active",
                onClick = { onSelectFilter(TaskFilter.ACTIVE) },
                modifier = Modifier.weight(1f),
            )
            SegmentedFilterPill(
                label = stringResource(id = R.string.filter_completed),
                count = completedCount,
                selected = activeFilter == TaskFilter.COMPLETED,
                testTag = "filter_chip_completed",
                onClick = { onSelectFilter(TaskFilter.COMPLETED) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SortMenuButton(
    activeSort: TaskSort,
    onSelectSort: (TaskSort) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val sortLabelRes = when (activeSort) {
        TaskSort.NEWEST -> R.string.sort_newest
        TaskSort.PRIORITY -> R.string.sort_priority
        TaskSort.DUE_DATE -> R.string.sort_due_date
    }
    val isCustomSort = activeSort != TaskSort.NEWEST

    Box {
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(12.dp))
                .background(
                    when {
                        isCustomSort -> FlowBlueSoft
                        isHovered -> Color.White
                        else -> MaterialTheme.colorScheme.surface
                    }
                )
                .border(
                    width = 1.dp,
                    color = if (isCustomSort) FlowBlue.copy(alpha = 0.4f) else FlowOutlineLight,
                    shape = RoundedCornerShape(12.dp),
                )
                .hoverable(interactionSource = interactionSource)
                .clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(color = FlowBlue.copy(alpha = 0.12f)),
                    onClick = { expanded = true },
                )
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .testTag("sort_menu_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Sort,
                contentDescription = stringResource(id = R.string.cd_sort_tasks),
                tint = if (isCustomSort) FlowBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = stringResource(id = sortLabelRes),
                style = MaterialTheme.typography.labelMedium,
                color = if (isCustomSort) FlowBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
        ) {
            TaskSort.entries.forEach { option ->
                val selected = option == activeSort
                val labelRes = when (option) {
                    TaskSort.NEWEST -> R.string.sort_newest
                    TaskSort.PRIORITY -> R.string.sort_priority
                    TaskSort.DUE_DATE -> R.string.sort_due_date
                }
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(id = labelRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (selected) FlowBlue else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        )
                    },
                    trailingIcon = if (selected) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = FlowBlue,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else null,
                    onClick = {
                        onSelectSort(option)
                        expanded = false
                    },
                    modifier = Modifier.testTag("sort_option_${option.name.lowercase()}"),
                )
            }
        }
    }
}

@Composable
private fun SegmentedFilterPill(
    label: String,
    count: Int,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val bgColor by animateColorAsState(
        targetValue = when {
            selected -> Color.White
            isHovered -> Color.White.copy(alpha = 0.55f)
            else -> Color.Transparent
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "pill_bg_anim",
    )
    val elevation by animateDpAsState(
        targetValue = if (selected) 3.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "pill_elev_anim",
    )

    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .shadow(
                elevation = elevation,
                shape = RoundedCornerShape(12.dp),
                ambientColor = FlowShadowAmbient,
                spotColor = FlowShadowSpot,
            )
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .hoverable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = FlowBlue.copy(alpha = 0.10f)),
                onClick = onClick,
            )
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) FlowBlue else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(if (selected) FlowBlueSoft else Color.White.copy(alpha = 0.72f))
                .padding(horizontal = 7.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) FlowBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TaskEntity
import com.example.model.TaskPriority
import com.example.ui.theme.FlowBlue
import com.example.ui.theme.FlowBlueSoft
import com.example.ui.theme.FlowCoral
import com.example.ui.theme.FlowOutlineLight
import com.example.ui.theme.FlowOutlineStrongLight
import com.example.ui.theme.FlowPurple
import com.example.ui.theme.PriorityHighAccent
import com.example.ui.theme.PriorityHighBg
import com.example.ui.theme.PriorityHighText
import com.example.ui.theme.PriorityLowAccent
import com.example.ui.theme.PriorityLowBg
import com.example.ui.theme.PriorityLowText
import com.example.ui.theme.PriorityMedAccent
import com.example.ui.theme.PriorityMedBg
import com.example.ui.theme.PriorityMedText
import com.example.util.DueDateUtils

/**
 * Refined SaaS modal bottom sheet for creating a new task or editing an existing one,
 * including priority selection and optional due date presets or calendar picker.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditorSheet(
    editingTask: TaskEntity?,
    onDismiss: () -> Unit,
    onSave: (title: String, notes: String, priority: TaskPriority, dueDateMillis: Long?) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(editingTask) { mutableStateOf(editingTask?.title ?: "") }
    var notes by remember(editingTask) { mutableStateOf(editingTask?.notes ?: "") }
    var priority by remember(editingTask) {
        mutableStateOf(editingTask?.taskPriority ?: TaskPriority.MEDIUM)
    }
    var dueDateMillis by remember(editingTask) { mutableStateOf(editingTask?.dueDateMillis) }
    var showError by remember(editingTask) { mutableStateOf(false) }
    var showDatePicker by remember(editingTask) { mutableStateOf(false) }

    val todayMillis = remember { DueDateUtils.startOfDayMillis(0) }
    val tomorrowMillis = remember { DueDateUtils.startOfDayMillis(1) }
    val nextWeekMillis = remember { DueDateUtils.startOfDayMillis(7) }

    val formattedDueDate = dueDateMillis?.let {
        DueDateUtils.formatShort(
            dueDateMillis = it,
            todayLabel = stringResource(id = R.string.due_today),
            tomorrowLabel = stringResource(id = R.string.due_tomorrow),
            yesterdayLabel = stringResource(id = R.string.due_yesterday),
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(
                        id = if (editingTask == null) R.string.action_new_task else R.string.action_edit_task
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(
                        id = if (editingTask == null) R.string.editor_subtitle_add else R.string.editor_subtitle_edit
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (showError && it.isNotBlank()) showError = false
                },
                label = { Text(stringResource(id = R.string.field_title_label)) },
                placeholder = { Text(stringResource(id = R.string.field_title_placeholder)) },
                isError = showError,
                supportingText = if (showError) {
                    { Text(stringResource(id = R.string.error_title_required)) }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = FlowBlue,
                    unfocusedBorderColor = FlowOutlineStrongLight,
                    cursorColor = FlowBlue,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_title_input"),
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(stringResource(id = R.string.field_notes_label)) },
                placeholder = { Text(stringResource(id = R.string.field_notes_placeholder)) },
                minLines = 2,
                maxLines = 4,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = FlowPurple,
                    unfocusedBorderColor = FlowOutlineStrongLight,
                    cursorColor = FlowPurple,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_notes_input"),
            )

            // Priority Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(id = R.string.field_priority_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TaskPriority.entries.forEach { option ->
                        val selected = priority == option
                        val (bg, fg, dot, labelRes) = when (option) {
                            TaskPriority.HIGH -> EditorPriorityStyle(PriorityHighBg, PriorityHighText, PriorityHighAccent, R.string.priority_high)
                            TaskPriority.MEDIUM -> EditorPriorityStyle(PriorityMedBg, PriorityMedText, PriorityMedAccent, R.string.priority_medium)
                            TaskPriority.LOW -> EditorPriorityStyle(PriorityLowBg, PriorityLowText, PriorityLowAccent, R.string.priority_low)
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { priority = option },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(dot),
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(id = labelRes),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = bg,
                                selectedLabelColor = fg,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                selectedBorderColor = dot.copy(alpha = 0.55f),
                                borderColor = FlowOutlineStrongLight,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("editor_priority_${option.name.lowercase()}"),
                        )
                    }
                }
            }

            // Due Date Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(id = R.string.field_due_date_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (dueDateMillis != null) {
                        TextButton(
                            onClick = { dueDateMillis = null },
                            modifier = Modifier.testTag("editor_clear_date_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(id = R.string.cd_clear_due_date),
                                tint = FlowCoral,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = stringResource(id = R.string.action_clear_date),
                                style = MaterialTheme.typography.labelMedium,
                                color = FlowCoral,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val isToday = dueDateMillis != null && DueDateUtils.isSameLocalDay(dueDateMillis!!, todayMillis)
                    val isTomorrow = dueDateMillis != null && DueDateUtils.isSameLocalDay(dueDateMillis!!, tomorrowMillis)
                    val isNextWeek = dueDateMillis != null && DueDateUtils.isSameLocalDay(dueDateMillis!!, nextWeekMillis)
                    val isCustomDate = dueDateMillis != null && !isToday && !isTomorrow && !isNextWeek

                    DuePresetChip(
                        label = stringResource(id = R.string.due_today),
                        selected = isToday,
                        testTag = "editor_due_today",
                        onClick = { dueDateMillis = todayMillis },
                    )
                    DuePresetChip(
                        label = stringResource(id = R.string.due_tomorrow),
                        selected = isTomorrow,
                        testTag = "editor_due_tomorrow",
                        onClick = { dueDateMillis = tomorrowMillis },
                    )
                    DuePresetChip(
                        label = stringResource(id = R.string.due_next_week),
                        selected = isNextWeek,
                        testTag = "editor_due_next_week",
                        onClick = { dueDateMillis = nextWeekMillis },
                    )
                    FilterChip(
                        selected = isCustomDate,
                        onClick = { showDatePicker = true },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = if (isCustomDate) FlowBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        label = {
                            Text(
                                text = if (isCustomDate && formattedDueDate != null) {
                                    formattedDueDate
                                } else {
                                    stringResource(id = R.string.due_pick_date)
                                },
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FlowBlueSoft,
                            selectedLabelColor = FlowBlue,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isCustomDate,
                            selectedBorderColor = FlowBlue.copy(alpha = 0.55f),
                            borderColor = FlowOutlineStrongLight,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("editor_due_pick_date"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, FlowOutlineLight),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("editor_cancel_button"),
                ) {
                    Text(
                        text = stringResource(id = R.string.action_cancel),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                SaasGradientButton(
                    onClick = {
                        if (title.isBlank()) {
                            showError = true
                        } else {
                            onSave(title.trim(), notes.trim(), priority, dueDateMillis)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .testTag("editor_save_button"),
                ) {
                    Text(
                        text = stringResource(
                            id = if (editingTask == null) R.string.action_add_task else R.string.action_save_changes
                        ),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        TaskDueDatePickerDialog(
            initialDueDateMillis = dueDateMillis,
            onDismiss = { showDatePicker = false },
            onDateSelected = { selected ->
                dueDateMillis = selected
                showDatePicker = false
            },
        )
    }
}

@Composable
private fun DuePresetChip(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = FlowBlueSoft,
            selectedLabelColor = FlowBlue,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            selectedBorderColor = FlowBlue.copy(alpha = 0.55f),
            borderColor = FlowOutlineStrongLight,
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.testTag(testTag),
    )
}

/**
 * Reusable Material 3 DatePickerDialog converting safely between UTC picker millis and local day millis.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDueDatePickerDialog(
    initialDueDateMillis: Long?,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit,
) {
    val initialUtc = remember(initialDueDateMillis) {
        initialDueDateMillis?.let { DueDateUtils.localStartOfDayToUtcDatePickerMillis(it) }
    }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtc)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        colors = DatePickerDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp),
        confirmButton = {
            TextButton(
                onClick = {
                    val selectedUtc = datePickerState.selectedDateMillis
                    if (selectedUtc != null) {
                        onDateSelected(DueDateUtils.utcDatePickerMillisToLocalStartOfDay(selectedUtc))
                    } else {
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("date_picker_confirm"),
            ) {
                Text(
                    text = stringResource(id = R.string.action_confirm_date),
                    color = FlowBlue,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("date_picker_cancel"),
            ) {
                Text(
                    text = stringResource(id = R.string.action_cancel),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
    ) {
        DatePicker(
            state = datePickerState,
            colors = DatePickerDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surface,
                selectedDayContainerColor = FlowBlue,
                todayContentColor = FlowBlue,
                todayDateBorderColor = FlowBlue,
            ),
        )
    }
}

private data class EditorPriorityStyle(
    val bg: Color,
    val fg: Color,
    val dot: Color,
    val labelRes: Int,
)

/**
 * Confirmation dialog before clearing all completed tasks.
 */
@Composable
fun ClearCompletedConfirmDialog(
    completedCount: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 0.dp,
        title = {
            Text(
                text = stringResource(id = R.string.dialog_clear_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Text(
                text = stringResource(id = R.string.dialog_clear_message, completedCount),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = FlowCoral),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("confirm_clear_button"),
            ) {
                Text(
                    text = stringResource(id = R.string.action_clear_completed),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_clear_button"),
            ) {
                Text(
                    text = stringResource(id = R.string.action_cancel),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
    )
}

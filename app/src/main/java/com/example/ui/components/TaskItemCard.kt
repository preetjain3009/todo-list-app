package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TaskEntity
import com.example.model.TaskPriority
import com.example.ui.theme.FlowBlue
import com.example.ui.theme.FlowBlueBorderHover
import com.example.ui.theme.FlowBlueSoft
import com.example.ui.theme.FlowCoral
import com.example.ui.theme.FlowCoralSoft
import com.example.ui.theme.FlowInkMuted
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
import com.example.util.DueDateStatus
import com.example.util.DueDateUtils

/**
 * Elevated SaaS task card with indigo-tinted shadows, hover border/elevation lift,
 * priority accent strip, dot priority badge, due date pill, glowing checkbox hover state,
 * and tactile action icon buttons.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskItemCard(
    task: TaskEntity,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardAlpha by animateFloatAsState(
        targetValue = if (task.isCompleted) 0.72f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "task_card_alpha",
    )
    val checkScale by animateFloatAsState(
        targetValue = if (task.isCompleted) 1f else 0.94f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "task_check_scale",
    )

    val checkboxInteraction = remember { MutableInteractionSource() }
    val isCheckboxHovered by checkboxInteraction.collectIsHoveredAsState()

    val editInteraction = remember { MutableInteractionSource() }
    val isEditHovered by editInteraction.collectIsHoveredAsState()

    val deleteInteraction = remember { MutableInteractionSource() }
    val isDeleteHovered by deleteInteraction.collectIsHoveredAsState()

    val checkBorderColor by animateColorAsState(
        targetValue = if (isCheckboxHovered) FlowBlue else FlowOutlineStrongLight,
        label = "check_border_hover",
    )

    val priorityAccentColor = when (task.taskPriority) {
        TaskPriority.LOW -> PriorityLowAccent
        TaskPriority.MEDIUM -> PriorityMedAccent
        TaskPriority.HIGH -> PriorityHighAccent
    }

    val checkboxDesc = if (task.isCompleted) {
        stringResource(id = R.string.cd_mark_active)
    } else {
        stringResource(id = R.string.cd_mark_complete)
    }

    SaasInteractiveCard(
        onClick = onEdit,
        shape = RoundedCornerShape(18.dp),
        defaultBorderColor = FlowOutlineLight,
        hoverBorderColor = FlowBlueBorderHover,
        defaultElevation = 2.dp,
        hoverElevation = 8.dp,
        alpha = cardAlpha,
        modifier = modifier
            .fillMaxWidth()
            .testTag("task_item_${task.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Subtle vertical priority indicator strip on leading edge
            Box(
                modifier = Modifier
                    .padding(vertical = 14.dp)
                    .width(3.5.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                    .background(
                        if (task.isCompleted) FlowOutlineStrongLight else priorityAccentColor
                    ),
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 2.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // 48.dp accessible touch target wrapping the 24.dp custom gradient checkbox
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(CircleShape)
                        .hoverable(interactionSource = checkboxInteraction)
                        .clickable(
                            interactionSource = checkboxInteraction,
                            indication = androidx.compose.material3.ripple(
                                bounded = false,
                                radius = 22.dp,
                                color = FlowBlue.copy(alpha = 0.2f),
                            ),
                            onClick = onToggleComplete,
                        )
                        .semantics { contentDescription = checkboxDesc }
                        .testTag("task_checkbox_${task.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .scale(checkScale)
                            .clip(CircleShape)
                            .then(
                                if (task.isCompleted) {
                                    Modifier.background(
                                        Brush.linearGradient(listOf(FlowBlue, FlowPurple))
                                    )
                                } else {
                                    Modifier
                                        .background(
                                            if (isCheckboxHovered) FlowBlueSoft else Color.Transparent
                                        )
                                        .border(2.dp, checkBorderColor, CircleShape)
                                }
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (task.isCompleted) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 4.dp, horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (task.isCompleted) FlowInkMuted else MaterialTheme.colorScheme.onSurface,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (task.notes.isNotBlank()) {
                        Text(
                            text = task.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    FlowRow(
                        modifier = Modifier.padding(top = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        PriorityBadge(priority = task.taskPriority, isCompleted = task.isCompleted)
                        task.dueDateMillis?.let { dueMillis ->
                            DueDateBadge(
                                dueDateMillis = dueMillis,
                                isCompleted = task.isCompleted,
                                taskId = task.id,
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        interactionSource = editInteraction,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (isEditHovered) FlowBlueSoft else Color.Transparent,
                            contentColor = if (isEditHovered) FlowBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        modifier = Modifier.testTag("task_edit_${task.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(id = R.string.cd_edit_task),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        interactionSource = deleteInteraction,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (isDeleteHovered) FlowCoralSoft else Color.Transparent,
                            contentColor = if (isDeleteHovered) FlowCoral else FlowCoral.copy(alpha = 0.78f),
                        ),
                        modifier = Modifier.testTag("task_delete_${task.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(id = R.string.cd_delete_task),
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PriorityBadge(
    priority: TaskPriority,
    isCompleted: Boolean,
) {
    val (bg, fg, dot, labelRes) = when (priority) {
        TaskPriority.LOW -> Quadruple(PriorityLowBg, PriorityLowText, PriorityLowAccent, R.string.priority_low)
        TaskPriority.MEDIUM -> Quadruple(PriorityMedBg, PriorityMedText, PriorityMedAccent, R.string.priority_medium)
        TaskPriority.HIGH -> Quadruple(PriorityHighBg, PriorityHighText, PriorityHighAccent, R.string.priority_high)
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isCompleted) MaterialTheme.colorScheme.surfaceVariant else bg)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (isCompleted) FlowInkMuted else dot),
        )
        Text(
            text = stringResource(id = labelRes),
            style = MaterialTheme.typography.labelSmall,
            color = if (isCompleted) FlowInkMuted else fg,
        )
    }
}

@Composable
private fun DueDateBadge(
    dueDateMillis: Long,
    isCompleted: Boolean,
    taskId: Long,
) {
    val status = DueDateUtils.statusFor(dueDateMillis, isCompleted)
    val shortLabel = DueDateUtils.formatShort(
        dueDateMillis = dueDateMillis,
        todayLabel = stringResource(id = R.string.due_today),
        tomorrowLabel = stringResource(id = R.string.due_tomorrow),
        yesterdayLabel = stringResource(id = R.string.due_yesterday),
    )
    val displayText = if (status == DueDateStatus.OVERDUE) {
        stringResource(id = R.string.due_overdue_prefix, shortLabel)
    } else {
        shortLabel
    }

    val (bg, fg, icon) = when {
        isCompleted -> Triple(
            MaterialTheme.colorScheme.surfaceVariant,
            FlowInkMuted,
            Icons.Rounded.CalendarToday,
        )
        status == DueDateStatus.OVERDUE -> Triple(
            FlowCoralSoft,
            FlowCoral,
            Icons.Rounded.WarningAmber,
        )
        status == DueDateStatus.TODAY -> Triple(
            FlowBlueSoft,
            FlowBlue,
            Icons.Rounded.CalendarToday,
        )
        else -> Triple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Rounded.CalendarToday,
        )
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .testTag("task_due_$taskId"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(11.dp),
        )
        Text(
            text = displayText,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
        )
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
)

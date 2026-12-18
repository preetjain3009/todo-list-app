package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.TaskFilter
import com.example.model.TaskPriority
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
import com.example.ui.theme.FlowBlue
import com.example.ui.theme.FlowBlueDeep
import com.example.ui.theme.FlowBlueSoft
import com.example.ui.theme.FlowIndigo
import com.example.ui.theme.FlowInkMuted
import com.example.ui.theme.FlowOutlineLight
import com.example.ui.theme.FlowPurple
import com.example.ui.theme.FlowPurpleSoft
import com.example.ui.theme.FlowShadowAmbient
import com.example.ui.theme.FlowShadowSpot
import com.example.ui.theme.FlowTeal
import com.example.ui.theme.FlowTealSoft
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Premium SaaS hero banner with layered ambient glow orbs, frosted date pill,
 * and an animated completion progress ring.
 */
@Composable
fun WelcomeBannerCard(
    totalCount: Int,
    completedCount: Int,
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val greetingRes = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> R.string.greeting_morning
            in 12..17 -> R.string.greeting_afternoon
            else -> R.string.greeting_evening
        }
    }
    val todayLabel = remember {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "completion_progress",
    )
    val percent = kotlin.math.round(animatedProgress * 100f).toInt()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = FlowBlue.copy(alpha = 0.28f),
                spotColor = FlowPurple.copy(alpha = 0.34f),
            )
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(FlowBlueDeep, FlowBlue, FlowIndigo, FlowPurple),
                )
            )
            .drawBehind {
                // Soft ambient SaaS light orbs for depth
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(size.width * 0.92f, size.height * 0.12f),
                        radius = size.width * 0.42f,
                    ),
                    radius = size.width * 0.42f,
                    center = Offset(size.width * 0.92f, size.height * 0.12f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFC4B5FD).copy(alpha = 0.25f), Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.95f),
                        radius = size.width * 0.36f,
                    ),
                    radius = size.width * 0.36f,
                    center = Offset(size.width * 0.12f, size.height * 0.95f),
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.34f),
                        Color.White.copy(alpha = 0.08f),
                    )
                ),
                shape = RoundedCornerShape(24.dp),
            )
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.24f),
                            shape = RoundedCornerShape(999.dp),
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.92f),
                        modifier = Modifier.size(11.dp),
                    )
                    Text(
                        text = todayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = stringResource(id = greetingRes),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )

                Text(
                    text = if (totalCount == 0) {
                        stringResource(id = R.string.welcome_subtitle)
                    } else {
                        stringResource(id = R.string.progress_summary, completedCount, totalCount)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.88f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Frosted completion ring gauge
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(66.dp)) {
                    val strokeWidth = 6.dp.toPx()
                    val inset = strokeWidth / 2f
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    val topLeft = Offset(inset, inset)

                    drawArc(
                        color = Color.White.copy(alpha = 0.22f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = Color.White,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$percent%",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

/**
 * Row of three elevated, hover-responsive statistic cards synced with the active filter.
 */
@Composable
fun StatsSummaryRow(
    totalCount: Int,
    activeCount: Int,
    completedCount: Int,
    activeFilter: TaskFilter,
    onFilterClick: (TaskFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        StatMetricCard(
            label = stringResource(id = R.string.stat_total_label),
            count = totalCount,
            icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
            accentColor = FlowBlue,
            accentBg = FlowBlueSoft,
            selected = activeFilter == TaskFilter.ALL,
            testTag = "stat_card_total",
            onClick = { onFilterClick(TaskFilter.ALL) },
            modifier = Modifier.weight(1f),
        )
        StatMetricCard(
            label = stringResource(id = R.string.stat_active_label),
            count = activeCount,
            icon = Icons.Rounded.Schedule,
            accentColor = FlowPurple,
            accentBg = FlowPurpleSoft,
            selected = activeFilter == TaskFilter.ACTIVE,
            testTag = "stat_card_active",
            onClick = { onFilterClick(TaskFilter.ACTIVE) },
            modifier = Modifier.weight(1f),
        )
        StatMetricCard(
            label = stringResource(id = R.string.stat_completed_label),
            count = completedCount,
            icon = Icons.Rounded.CheckCircle,
            accentColor = FlowTeal,
            accentBg = FlowTealSoft,
            selected = activeFilter == TaskFilter.COMPLETED,
            testTag = "stat_card_completed",
            onClick = { onFilterClick(TaskFilter.COMPLETED) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun StatMetricCard(
    label: String,
    count: Int,
    icon: ImageVector,
    accentColor: Color,
    accentBg: Color,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SaasInteractiveCard(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        selected = selected,
        selectedBorderColor = accentColor.copy(alpha = 0.55f),
        hoverBorderColor = accentColor.copy(alpha = 0.36f),
        defaultElevation = 2.dp,
        hoverElevation = 9.dp,
        modifier = modifier.testTag(testTag),
    ) {
        Column {
            // Subtle colored active top accent bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(if (selected) accentColor else Color.Transparent),
            )
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accentBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Command-bar inspired quick-add input with animated focus glow ring, gradient action button,
 * and compact 1-tap priority and due date selectors.
 */
@Composable
fun QuickAddTaskBar(
    value: String,
    selectedPriority: TaskPriority,
    selectedDueDateMillis: Long?,
    onValueChange: (String) -> Unit,
    onPriorityChange: (TaskPriority) -> Unit,
    onPickDueDateClick: () -> Unit,
    onClearDueDate: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFocused by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = if (isFocused) FlowBlue.copy(alpha = 0.72f) else FlowOutlineLight,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "quick_add_border",
    )
    val elevation by animateDpAsState(
        targetValue = if (isFocused) 10.dp else 3.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "quick_add_elevation",
    )

    val dueLabel = selectedDueDateMillis?.let {
        DueDateUtils.formatShort(
            dueDateMillis = it,
            todayLabel = stringResource(id = R.string.due_today),
            tomorrowLabel = stringResource(id = R.string.due_tomorrow),
            yesterdayLabel = stringResource(id = R.string.due_yesterday),
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = elevation,
                shape = RoundedCornerShape(18.dp),
                ambientColor = if (isFocused) FlowBlue.copy(alpha = 0.16f) else FlowShadowAmbient,
                spotColor = if (isFocused) FlowBlue.copy(alpha = 0.22f) else FlowShadowSpot,
            )
            .border(
                width = if (isFocused) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(18.dp),
            ),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isFocused) FlowBlueSoft else MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = if (isFocused) FlowBlue else FlowInkMuted,
                        modifier = Modifier.size(16.dp),
                    )
                }

                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    placeholder = {
                        Text(
                            text = stringResource(id = R.string.quick_add_placeholder),
                            style = MaterialTheme.typography.bodyLarge,
                            color = FlowInkMuted,
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        cursorColor = FlowBlue,
                    ),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { isFocused = it.isFocused }
                        .testTag("quick_add_input"),
                )

                SaasGradientButton(
                    onClick = onSubmit,
                    enabled = value.isNotBlank(),
                    shape = RoundedCornerShape(13.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("quick_add_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(id = R.string.action_add),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            HorizontalDivider(color = FlowOutlineLight.copy(alpha = 0.7f), thickness = 1.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(TaskPriority.HIGH, TaskPriority.MEDIUM, TaskPriority.LOW).forEach { priority ->
                    val selected = selectedPriority == priority
                    val (bg, fg, dot, labelRes) = when (priority) {
                        TaskPriority.HIGH -> QuickPriorityVisual(PriorityHighBg, PriorityHighText, PriorityHighAccent, R.string.priority_high)
                        TaskPriority.MEDIUM -> QuickPriorityVisual(PriorityMedBg, PriorityMedText, PriorityMedAccent, R.string.priority_medium)
                        TaskPriority.LOW -> QuickPriorityVisual(PriorityLowBg, PriorityLowText, PriorityLowAccent, R.string.priority_low)
                    }
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) bg else Color.Transparent)
                            .border(
                                width = 1.dp,
                                color = if (selected) dot.copy(alpha = 0.45f) else FlowOutlineLight,
                                shape = RoundedCornerShape(10.dp),
                            )
                            .clickable { onPriorityChange(priority) }
                            .padding(horizontal = 9.dp, vertical = 6.dp)
                            .testTag("quick_priority_${priority.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(dot),
                        )
                        Text(
                            text = stringResource(id = labelRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) fg else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(2.dp))

                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (dueLabel != null) FlowBlueSoft else Color.Transparent)
                        .border(
                            width = 1.dp,
                            color = if (dueLabel != null) FlowBlue.copy(alpha = 0.4f) else FlowOutlineLight,
                            shape = RoundedCornerShape(10.dp),
                        )
                        .clickable(onClick = onPickDueDateClick)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("quick_due_date_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = if (dueLabel != null) FlowBlue else FlowInkMuted,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = dueLabel ?: stringResource(id = R.string.due_set_date),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (dueLabel != null) FlowBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (dueLabel != null) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(FlowBlueSoft)
                            .clickable(onClick = onClearDueDate)
                            .testTag("quick_due_date_clear"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(id = R.string.cd_clear_due_date),
                            tint = FlowBlue,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}

private data class QuickPriorityVisual(
    val bg: Color,
    val fg: Color,
    val dot: Color,
    val labelRes: Int,
)

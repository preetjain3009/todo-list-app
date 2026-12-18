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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.PendingActions
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.TaskFilter
import com.example.ui.theme.FlowBlue
import com.example.ui.theme.FlowBlueInk
import com.example.ui.theme.FlowBlueSoft
import com.example.ui.theme.FlowCoral
import com.example.ui.theme.FlowCoralSoft
import com.example.ui.theme.FlowInkMuted
import com.example.ui.theme.FlowOutlineLight
import com.example.ui.theme.FlowPurple
import com.example.ui.theme.FlowPurpleSoft
import com.example.ui.theme.FlowShadowAmbient
import com.example.ui.theme.FlowSurfaceHoverLight
import com.example.ui.theme.FlowTeal

/**
 * Premium SaaS sidebar navigation used in both PermanentNavigationDrawer (wide screens)
 * and ModalNavigationDrawer (compact phone screens), complete with hover highlights,
 * active pill indicator, tabular counts, and a live progress meter.
 */
@Composable
fun SidebarContent(
    activeFilter: TaskFilter,
    totalCount: Int,
    activeCount: Int,
    completedCount: Int,
    onSelectFilter: (TaskFilter) -> Unit,
    onClearCompleted: () -> Unit,
    onCloseDrawer: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val progress = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "sidebar_progress",
    )

    Surface(
        modifier = modifier
            .width(280.dp)
            .fillMaxHeight(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        Row(modifier = Modifier.fillMaxHeight()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 16.dp, vertical = 22.dp),
            ) {
                // Brand header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .shadow(
                                    elevation = 8.dp,
                                    shape = RoundedCornerShape(13.dp),
                                    ambientColor = FlowBlue.copy(alpha = 0.28f),
                                    spotColor = FlowPurple.copy(alpha = 0.34f),
                                )
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    Brush.linearGradient(colors = listOf(FlowBlue, FlowPurple))
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DoneAll,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(id = R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(id = R.string.sidebar_tagline),
                                style = MaterialTheme.typography.bodySmall,
                                color = FlowInkMuted,
                            )
                        }
                    }

                    if (onCloseDrawer != null) {
                        IconButton(
                            onClick = onCloseDrawer,
                            modifier = Modifier.testTag("sidebar_close_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(id = R.string.cd_close_menu),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = stringResource(id = R.string.sidebar_section_views).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = FlowInkMuted,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )

                Spacer(modifier = Modifier.height(4.dp))

                SidebarNavItem(
                    label = stringResource(id = R.string.nav_all_tasks),
                    count = totalCount,
                    selected = activeFilter == TaskFilter.ALL,
                    selectedIcon = Icons.Rounded.Inbox,
                    unselectedIcon = Icons.Outlined.Inbox,
                    accentColor = FlowBlue,
                    accentContainer = FlowBlueSoft,
                    testTag = "sidebar_filter_all",
                    onClick = { onSelectFilter(TaskFilter.ALL) },
                )

                Spacer(modifier = Modifier.height(6.dp))

                SidebarNavItem(
                    label = stringResource(id = R.string.nav_active_tasks),
                    count = activeCount,
                    selected = activeFilter == TaskFilter.ACTIVE,
                    selectedIcon = Icons.Rounded.PendingActions,
                    unselectedIcon = Icons.Outlined.PendingActions,
                    accentColor = FlowPurple,
                    accentContainer = FlowPurpleSoft,
                    testTag = "sidebar_filter_active",
                    onClick = { onSelectFilter(TaskFilter.ACTIVE) },
                )

                Spacer(modifier = Modifier.height(6.dp))

                SidebarNavItem(
                    label = stringResource(id = R.string.nav_completed_tasks),
                    count = completedCount,
                    selected = activeFilter == TaskFilter.COMPLETED,
                    selectedIcon = Icons.Rounded.CheckCircle,
                    unselectedIcon = Icons.Outlined.CheckCircle,
                    accentColor = FlowTeal,
                    accentContainer = MaterialTheme.colorScheme.tertiaryContainer,
                    testTag = "sidebar_filter_completed",
                    onClick = { onSelectFilter(TaskFilter.COMPLETED) },
                )

                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = FlowOutlineLight, thickness = 1.dp)
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(id = R.string.sidebar_section_manage).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = FlowInkMuted,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )

                Spacer(modifier = Modifier.height(6.dp))

                val clearEnabled = completedCount > 0
                val clearInteraction = remember { MutableInteractionSource() }
                val isClearHovered by clearInteraction.collectIsHoveredAsState()
                val clearBg by animateColorAsState(
                    targetValue = when {
                        !clearEnabled -> Color.Transparent
                        isClearHovered -> FlowCoralSoft
                        else -> FlowCoralSoft.copy(alpha = 0.62f)
                    },
                    label = "clear_bg_anim",
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(clearBg)
                        .border(
                            width = 1.dp,
                            color = if (clearEnabled && isClearHovered) {
                                FlowCoral.copy(alpha = 0.35f)
                            } else {
                                Color.Transparent
                            },
                            shape = RoundedCornerShape(14.dp),
                        )
                        .hoverable(interactionSource = clearInteraction)
                        .clickable(
                            interactionSource = clearInteraction,
                            indication = androidx.compose.material3.ripple(color = FlowCoral.copy(alpha = 0.16f)),
                            enabled = clearEnabled,
                            onClick = onClearCompleted,
                        )
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                        .testTag("sidebar_clear_completed_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteSweep,
                            contentDescription = null,
                            tint = if (clearEnabled) FlowCoral else FlowInkMuted.copy(alpha = 0.55f),
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(id = R.string.action_clear_completed),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (clearEnabled) FlowCoral else FlowInkMuted.copy(alpha = 0.55f),
                        )
                    }

                    if (clearEnabled) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(FlowCoral.copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = completedCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = FlowCoral,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Footer progress overview card with mini gradient bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 3.dp,
                            shape = RoundedCornerShape(18.dp),
                            ambientColor = FlowShadowAmbient,
                            spotColor = FlowShadowAmbient,
                        )
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(colors = listOf(FlowBlueSoft, FlowPurpleSoft))
                        )
                        .border(
                            width = 1.dp,
                            color = FlowOutlineLight,
                            shape = RoundedCornerShape(18.dp),
                        )
                        .padding(15.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(id = R.string.progress_title),
                                style = MaterialTheme.typography.labelMedium,
                                color = FlowBlueInk,
                            )
                            Text(
                                text = "${(animatedProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = FlowBlue,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.72f)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction = animatedProgress)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        Brush.horizontalGradient(listOf(FlowBlue, FlowPurple))
                                    ),
                            )
                        }

                        Text(
                            text = if (totalCount == 0) {
                                stringResource(id = R.string.progress_empty_hint)
                            } else {
                                stringResource(id = R.string.progress_summary, completedCount, totalCount)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Crisp hairline edge separator between permanent sidebar and main workspace
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(FlowOutlineLight),
            )
        }
    }
}

@Composable
private fun SidebarNavItem(
    label: String,
    count: Int,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    accentColor: Color,
    accentContainer: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val bgColor by animateColorAsState(
        targetValue = when {
            selected -> accentContainer
            isHovered -> FlowSurfaceHoverLight
            else -> Color.Transparent
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "nav_bg_anim",
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            selected -> accentColor.copy(alpha = 0.24f)
            isHovered -> FlowOutlineLight
            else -> Color.Transparent
        },
        label = "nav_border_anim",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(14.dp))
            .hoverable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = accentColor.copy(alpha = 0.14f)),
                onClick = onClick,
            )
            .semantics { this.selected = selected }
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Subtle active vertical pill marker
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (selected) accentColor else Color.Transparent),
            )
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = null,
                tint = if (selected || isHovered) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected || isHovered) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(if (selected) accentColor else MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 9.dp, vertical = 3.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.TaskFilter
import com.example.ui.theme.FlowBlueSoft
import com.example.ui.theme.FlowOutlineLight
import com.example.ui.theme.FlowPurple
import com.example.ui.theme.FlowPurpleSoft
import com.example.ui.theme.FlowShadowAmbient
import com.example.ui.theme.FlowShadowSpot
import com.example.ui.theme.FlowTeal
import com.example.ui.theme.FlowTealSoft

/**
 * Friendly empty state tailored to whichever task filter is currently active.
 */
@Composable
fun EmptyTasksState(
    filter: TaskFilter,
    onCreateFirstTask: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val titleRes = when (filter) {
        TaskFilter.ALL -> R.string.empty_all_title
        TaskFilter.ACTIVE -> R.string.empty_active_title
        TaskFilter.COMPLETED -> R.string.empty_completed_title
    }
    val bodyRes = when (filter) {
        TaskFilter.ALL -> R.string.empty_all_body
        TaskFilter.ACTIVE -> R.string.empty_active_body
        TaskFilter.COMPLETED -> R.string.empty_completed_body
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 14.dp)
            .testTag("empty_state_${filter.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (filter == TaskFilter.ALL) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_tasks),
                contentDescription = stringResource(id = R.string.cd_empty_illustration),
                modifier = Modifier
                    .widthIn(max = 196.dp)
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, FlowOutlineLight.copy(alpha = 0.7f), RoundedCornerShape(22.dp)),
                contentScale = ContentScale.Crop,
            )
        } else {
            val iconBgBrush = if (filter == TaskFilter.ACTIVE) {
                Brush.linearGradient(listOf(FlowTealSoft, FlowBlueSoft))
            } else {
                Brush.linearGradient(listOf(FlowPurpleSoft, FlowBlueSoft))
            }
            val iconTint = if (filter == TaskFilter.ACTIVE) FlowTeal else FlowPurple
            val icon = if (filter == TaskFilter.ACTIVE) Icons.Rounded.TaskAlt else Icons.Rounded.CheckCircle

            Box(
                modifier = Modifier
                    .size(76.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = CircleShape,
                        ambientColor = FlowShadowAmbient,
                        spotColor = FlowShadowSpot,
                    )
                    .clip(CircleShape)
                    .background(iconBgBrush)
                    .border(1.dp, FlowOutlineLight, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(34.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = stringResource(id = titleRes),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(id = bodyRes),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 310.dp),
        )

        if (filter == TaskFilter.ALL) {
            Spacer(modifier = Modifier.height(18.dp))
            SaasGradientButton(
                onClick = onCreateFirstTask,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 13.dp),
                modifier = Modifier.testTag("empty_create_task_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(id = R.string.action_add_first_task),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

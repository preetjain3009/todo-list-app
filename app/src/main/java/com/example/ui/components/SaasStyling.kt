package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.FlowBlue
import com.example.ui.theme.FlowBlueDeep
import com.example.ui.theme.FlowBlueSoft
import com.example.ui.theme.FlowOutlineLight
import com.example.ui.theme.FlowPurple
import com.example.ui.theme.FlowShadowAmbient
import com.example.ui.theme.FlowShadowSpot

/**
 * Reusable SaaS gradient primary button with hover brightening, press spring scale,
 * subtle top sheen highlight, and tinted indigo elevation shadow.
 */
@Composable
fun SaasGradientButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(14.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            !enabled -> 1f
            isPressed -> 0.965f
            isHovered -> 1.015f
            else -> 1f
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "saas_btn_scale",
    )
    val shadowElevation by animateDpAsState(
        targetValue = when {
            !enabled -> 0.dp
            isPressed -> 2.dp
            isHovered -> 12.dp
            else -> 6.dp
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "saas_btn_elevation",
    )

    val gradientColors = when {
        !enabled -> listOf(FlowBlueSoft, FlowBlueSoft)
        isPressed -> listOf(FlowBlueDeep, FlowBlueDeep)
        isHovered -> listOf(Color(0xFF446BFF), Color(0xFF8366FF))
        else -> listOf(FlowBlue, FlowPurple)
    }

    val contentColor = if (enabled) Color.White else FlowBlue.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .scale(scale)
            .heightIn(min = 48.dp)
            .shadow(
                elevation = shadowElevation,
                shape = shape,
                ambientColor = FlowBlue.copy(alpha = 0.30f),
                spotColor = FlowPurple.copy(alpha = 0.34f),
            )
            .clip(shape)
            .background(Brush.linearGradient(gradientColors))
            .drawWithContent {
                drawContent()
                if (enabled) {
                    drawLine(
                        color = Color.White.copy(alpha = if (isHovered) 0.34f else 0.22f),
                        start = Offset(0f, 1f),
                        end = Offset(size.width, 1f),
                        strokeWidth = 1.5.dp.toPx(),
                    )
                }
            }
            .hoverable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = Color.White.copy(alpha = 0.28f)),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content,
            )
        }
    }
}

/**
 * Elevated SaaS card surface with indigo-tinted shadows and smooth hover border/elevation transitions.
 */
@Composable
fun SaasInteractiveCard(
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    hoverBorderColor: Color = FlowBlue.copy(alpha = 0.38f),
    defaultBorderColor: Color = FlowOutlineLight,
    selected: Boolean = false,
    selectedBorderColor: Color = FlowBlue.copy(alpha = 0.6f),
    defaultElevation: Dp = 2.dp,
    hoverElevation: Dp = 8.dp,
    alpha: Float = 1f,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()

    val borderColor by animateColorAsState(
        targetValue = when {
            selected -> selectedBorderColor
            isHovered || isPressed -> hoverBorderColor
            else -> defaultBorderColor
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "card_border_anim",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (selected) 1.5.dp else 1.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "card_border_width",
    )
    val elevation by animateDpAsState(
        targetValue = when {
            isPressed -> defaultElevation
            isHovered -> hoverElevation
            selected -> (defaultElevation + 2.dp)
            else -> defaultElevation
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "card_elevation_anim",
    )
    val cardScale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.992f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "card_scale_anim",
    )

    val cardModifier = modifier
        .scale(cardScale)
        .alpha(alpha)
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = if (selected) FlowBlue.copy(alpha = 0.14f) else FlowShadowAmbient,
            spotColor = if (selected) FlowBlue.copy(alpha = 0.16f) else FlowShadowSpot,
        )
        .hoverable(interactionSource = interactionSource)
        .then(
            if (onClick != null) {
                Modifier
                    .clip(shape)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(color = FlowBlue.copy(alpha = 0.08f)),
                        onClick = onClick,
                    )
            } else {
                Modifier
            }
        )

    Surface(
        modifier = cardModifier,
        shape = shape,
        color = containerColor,
        border = BorderStroke(borderWidth, borderColor),
        tonalElevation = 0.dp,
        content = content,
    )
}

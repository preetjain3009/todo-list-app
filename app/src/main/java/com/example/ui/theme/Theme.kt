package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val TaskFlowLightColorScheme = lightColorScheme(
    primary = FlowBlue,
    onPrimary = Color.White,
    primaryContainer = FlowBlueSoft,
    onPrimaryContainer = FlowBlueInk,
    secondary = FlowPurple,
    onSecondary = Color.White,
    secondaryContainer = FlowPurpleSoft,
    onSecondaryContainer = FlowPurpleInk,
    tertiary = FlowTeal,
    onTertiary = Color.White,
    tertiaryContainer = FlowTealSoft,
    onTertiaryContainer = PriorityLowText,
    background = FlowCanvasLight,
    onBackground = FlowInkPrimary,
    surface = FlowSurfaceLight,
    onSurface = FlowInkPrimary,
    surfaceVariant = FlowSurfaceSubtleLight,
    onSurfaceVariant = FlowInkSecondary,
    surfaceContainerLowest = FlowSurfaceLight,
    surfaceContainerLow = FlowSurfaceElevatedLight,
    surfaceContainer = FlowSurfaceLight,
    surfaceContainerHigh = FlowSurfaceSubtleLight,
    surfaceContainerHighest = FlowOutlineLight,
    outline = FlowOutlineLight,
    outlineVariant = FlowOutlineStrongLight,
    error = FlowCoral,
    onError = Color.White,
    errorContainer = FlowCoralSoft,
    onErrorContainer = PriorityHighText,
)

private val TaskFlowDarkColorScheme = darkColorScheme(
    primary = FlowBlueDark,
    onPrimary = Color(0xFF0A1D66),
    primaryContainer = Color(0xFF1F327A),
    onPrimaryContainer = FlowBlueSoft,
    secondary = FlowPurpleDark,
    onSecondary = Color(0xFF281373),
    secondaryContainer = Color(0xFF392382),
    onSecondaryContainer = FlowPurpleSoft,
    tertiary = Color(0xFF5ADBC2),
    onTertiary = Color(0xFF00382D),
    background = FlowCanvasDark,
    onBackground = FlowInkDark,
    surface = FlowSurfaceDark,
    onSurface = FlowInkDark,
    surfaceVariant = FlowSurfaceSubtleDark,
    onSurfaceVariant = FlowInkMutedDark,
    outline = FlowOutlineDark,
    error = Color(0xFFFF8A9E),
    onError = Color(0xFF5C0C20),
)

val TaskFlowShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun TaskFlowTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) TaskFlowDarkColorScheme else TaskFlowLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TaskFlowTypography,
        shapes = TaskFlowShapes,
        content = content,
    )
}

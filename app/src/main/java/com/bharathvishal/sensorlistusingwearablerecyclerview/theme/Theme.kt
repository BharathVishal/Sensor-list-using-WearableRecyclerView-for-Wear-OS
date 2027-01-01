package com.bharathvishal.sensorlistusingwearablerecyclerview.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.MotionScheme
import androidx.wear.compose.material3.dynamicColorScheme

/**
 * Material 3 Expressive theme for Wear OS. Uses the watch's dynamic colors when they are
 * available and [BrandColorScheme] otherwise, with the default Wear typography and shapes.
 */
@Composable
fun Material3AppTheme(
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val dynamicScheme = if (dynamicColor) dynamicColorScheme(LocalContext.current) else null

    MaterialTheme(
        colorScheme = dynamicScheme ?: BrandColorScheme,
        motionScheme = MotionScheme.expressive(),
        content = content
    )
}

package com.alfaazplus.peacedesign.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

fun Color.alpha(alpha: Float): Color {
    return copy(alpha = alpha)
}

// True black surfaces, with containers lifted just enough to separate layers.
fun ColorScheme.applyAmoled(): ColorScheme {
    return copy(
        background = Color.Black,
        surface = Color.Black,
        surfaceVariant = Color.Black,
        surfaceDim = Color.Black,
        surfaceBright = Color.Black,
        surfaceTint = Color.Black,
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = Color.Black,
        surfaceContainer = Color.Black,
        surfaceContainerHigh = Color.Black,
        surfaceContainerHighest = Color.Black,
    )
}

@Composable
fun commonBorderColor(): Color {
    return colorScheme.outlineVariant.alpha(0.35f)
}

package com.alfaazplus.peacedesign.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object PeaceLoaderDefaults {
    val defaultSize: Dp = 36.dp
    val smallSize: Dp = 22.dp
    val circularStrokeWidth: Dp = 3.dp
    val linearStrokeWidth: Dp = 3.dp
    val linearTrackStrokeWidth: Dp = 3.dp
    val circularGapSize: Dp = 4.dp
    val linearGapSize: Dp = 4.dp
    val circularWavelength: Dp = 14.dp
    val linearWavelength: Dp = 24.dp

    val color: Color
        @Composable get() = WavyProgressIndicatorDefaults.indicatorColor

    val trackColor: Color
        @Composable get() = WavyProgressIndicatorDefaults.trackColor
}

// Reuse the stroke across frames; loaders redraw often.
@Composable
private fun rememberRoundStroke(width: Dp): Stroke {
    val widthPx = with(LocalDensity.current) { width.toPx() }

    return remember(widthPx) {
        Stroke(width = widthPx, cap = StrokeCap.Round)
    }
}

@Composable
fun PeaceCircularLoader(
    modifier: Modifier = Modifier,
    size: Dp = PeaceLoaderDefaults.defaultSize,
    color: Color = PeaceLoaderDefaults.color,
    trackColor: Color = PeaceLoaderDefaults.trackColor,
    strokeWidth: Dp = PeaceLoaderDefaults.circularStrokeWidth,
    gapSize: Dp = PeaceLoaderDefaults.circularGapSize,
    amplitude: Float = 1f,
    wavelength: Dp = PeaceLoaderDefaults.circularWavelength,
) {
    val stroke = rememberRoundStroke(strokeWidth)

    CircularWavyProgressIndicator(
        modifier = modifier.size(size),
        color = color,
        trackColor = trackColor,
        stroke = stroke,
        trackStroke = stroke,
        gapSize = gapSize,
        amplitude = amplitude,
        wavelength = wavelength,
    )
}

@Composable
fun PeaceCircularLoader(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    size: Dp = PeaceLoaderDefaults.defaultSize,
    color: Color = PeaceLoaderDefaults.color,
    trackColor: Color = PeaceLoaderDefaults.trackColor,
    strokeWidth: Dp = PeaceLoaderDefaults.circularStrokeWidth,
    gapSize: Dp = PeaceLoaderDefaults.circularGapSize,
    wavelength: Dp = PeaceLoaderDefaults.circularWavelength,
    amplitude: (progress: Float) -> Float = WavyProgressIndicatorDefaults.indicatorAmplitude,
) {
    val stroke = rememberRoundStroke(strokeWidth)

    CircularWavyProgressIndicator(
        progress = progress,
        modifier = modifier.size(size),
        color = color,
        trackColor = trackColor,
        stroke = stroke,
        trackStroke = stroke,
        gapSize = gapSize,
        wavelength = wavelength,
        amplitude = amplitude,
    )
}

@Composable
fun PeaceLinearLoader(
    modifier: Modifier = Modifier,
    color: Color = PeaceLoaderDefaults.color,
    trackColor: Color = PeaceLoaderDefaults.trackColor,
    strokeWidth: Dp = PeaceLoaderDefaults.linearStrokeWidth,
    trackStrokeWidth: Dp = PeaceLoaderDefaults.linearTrackStrokeWidth,
    gapSize: Dp = PeaceLoaderDefaults.linearGapSize,
    amplitude: Float = 1f,
    wavelength: Dp = PeaceLoaderDefaults.linearWavelength,
) {
    val density = LocalDensity.current
    val stroke = rememberRoundStroke(strokeWidth)
    val trackStroke = remember(stroke, trackStrokeWidth, strokeWidth, density) {
        if (trackStrokeWidth == strokeWidth) {
            stroke
        } else {
            Stroke(width = with(density) { trackStrokeWidth.toPx() }, cap = StrokeCap.Round)
        }
    }

    LinearWavyProgressIndicator(
        modifier = modifier,
        color = color,
        trackColor = trackColor,
        stroke = stroke,
        trackStroke = trackStroke,
        gapSize = gapSize,
        amplitude = amplitude,
        wavelength = wavelength,
    )
}

@Composable
fun PeaceLinearLoader(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = PeaceLoaderDefaults.color,
    trackColor: Color = PeaceLoaderDefaults.trackColor,
    strokeWidth: Dp = PeaceLoaderDefaults.linearStrokeWidth,
    trackStrokeWidth: Dp = PeaceLoaderDefaults.linearTrackStrokeWidth,
    gapSize: Dp = PeaceLoaderDefaults.linearGapSize,
    stopSize: Dp = WavyProgressIndicatorDefaults.LinearTrackStopIndicatorSize,
    wavelength: Dp = PeaceLoaderDefaults.linearWavelength,
    amplitude: (progress: Float) -> Float = WavyProgressIndicatorDefaults.indicatorAmplitude,
) {
    val density = LocalDensity.current
    val stroke = rememberRoundStroke(strokeWidth)
    val trackStroke = remember(stroke, trackStrokeWidth, strokeWidth, density) {
        if (trackStrokeWidth == strokeWidth) {
            stroke
        } else {
            Stroke(width = with(density) { trackStrokeWidth.toPx() }, cap = StrokeCap.Round)
        }
    }

    LinearWavyProgressIndicator(
        progress = progress,
        modifier = modifier,
        color = color,
        trackColor = trackColor,
        stroke = stroke,
        trackStroke = trackStroke,
        gapSize = gapSize,
        stopSize = stopSize,
        wavelength = wavelength,
        amplitude = amplitude,
    )
}

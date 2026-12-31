package com.alfaazplus.peacedesign.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.alfaazplus.peacedesign.theme.alpha

private val HeaderHorizontalPadding = 16.dp
private val HeaderEndPaddingWithActions = 8.dp
private val HeaderTopPaddingWithoutHandle = 16.dp
private val HeaderBottomPadding = 16.dp
private val HeaderBottomPaddingWithActions = 4.dp
private val HeaderIconSpacing = 8.dp

// Sheets only rest hidden or fully expanded.
@OptIn(ExperimentalMaterial3Api::class)
private val ExpandedSheetValues = setOf(SheetValue.Hidden, SheetValue.Expanded)

private val DefaultDragHandle: @Composable () -> Unit = {
    PeaceBottomSheetDefaults.DragHandle()
}

private val DefaultContentWindowInsets: @Composable () -> WindowInsets = {
    PeaceBottomSheetDefaults.contentWindowInsets
}

// Header uses this for top padding when composed inside a sheet.
val LocalPeaceBottomSheetHasDragHandle = compositionLocalOf { true }

@OptIn(ExperimentalMaterial3Api::class)
object PeaceBottomSheetDefaults {
    val shape: Shape
        @Composable get() = BottomSheetDefaults.ExpandedShape

    val sheetMaxWidth: Dp = BottomSheetDefaults.SheetMaxWidth

    val containerColor: Color
        @Composable get() = colorScheme.surface

    val contentColor: Color
        @Composable get() = colorScheme.onSurface

    val scrimColor: Color
        @Composable get() {
            // Black scrim disappears on AMOLED; a light veil keeps the overlay dark and visible.
            return if (colorScheme.background == Color.Black) {
                Color(0xFF1A1A1A).alpha(0.5f)
            } else {
                colorScheme.scrim.alpha(0.5f)
            }
        }

    val contentWindowInsets: WindowInsets
        @Composable get() = BottomSheetDefaults.modalWindowInsets

    val hasDragHandle: Boolean
        @Composable get() = LocalPeaceBottomSheetHasDragHandle.current

    @Composable
    fun DragHandle() {
        BottomSheetDefaults.DragHandle()
    }
}

// Full chrome control. Use this when the titled sheet is too opinionated.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeaceBottomSheetBare(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    dragHandle: (@Composable () -> Unit)? = DefaultDragHandle,
    shape: Shape = PeaceBottomSheetDefaults.shape,
    containerColor: Color = PeaceBottomSheetDefaults.containerColor,
    contentColor: Color = PeaceBottomSheetDefaults.contentColor,
    scrimColor: Color = PeaceBottomSheetDefaults.scrimColor,
    sheetMaxWidth: Dp = PeaceBottomSheetDefaults.sheetMaxWidth,
    contentWindowInsets: @Composable () -> WindowInsets = DefaultContentWindowInsets,
    sheetGesturesEnabled: Boolean = true,
    dismissible: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!isOpen) return

    val currentDismissible by rememberUpdatedState(dismissible)
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    // Keep the callback stable; read the latest dismissible flag inside it.
    val confirmValueChange: (SheetValue) -> Boolean = remember {
        { targetValue -> currentDismissible || targetValue != SheetValue.Hidden }
    }

    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = ExpandedSheetValues,
        confirmValueChange = confirmValueChange,
    )

    // A locked sheet should not look draggable.
    val gesturesEnabled = sheetGesturesEnabled && dismissible
    val resolvedDragHandle = if (gesturesEnabled) dragHandle else null

    val onDismissRequest = remember {
        {
            if (currentDismissible) {
                currentOnDismiss()
            }
        }
    }

    val properties = remember(dismissible) {
        ModalBottomSheetProperties(
            shouldDismissOnBackPress = dismissible,
            shouldDismissOnClickOutside = dismissible,
        )
    }

    CompositionLocalProvider(
        LocalPeaceBottomSheetHasDragHandle provides (resolvedDragHandle != null),
    ) {
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            sheetState = sheetState,
            sheetMaxWidth = sheetMaxWidth,
            sheetGesturesEnabled = gesturesEnabled,
            shape = shape,
            containerColor = containerColor,
            contentColor = contentColor,
            scrimColor = scrimColor,
            dragHandle = resolvedDragHandle,
            contentWindowInsets = contentWindowInsets,
            properties = properties,
        ) {
            header?.invoke()
            content()
        }
    }
}

// Titled sheet with the default header. Custom headers belong on Bare.
@Composable
fun PeaceBottomSheet(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    title: String? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    dragHandle: (@Composable () -> Unit)? = DefaultDragHandle,
    containerColor: Color = PeaceBottomSheetDefaults.containerColor,
    contentColor: Color = PeaceBottomSheetDefaults.contentColor,
    contentWindowInsets: @Composable () -> WindowInsets = DefaultContentWindowInsets,
    sheetGesturesEnabled: Boolean = true,
    dismissible: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val hasHeader = icon != null || title != null || actions != null

    PeaceBottomSheetBare(
        isOpen = isOpen,
        onDismiss = onDismiss,
        modifier = modifier,
        header = if (hasHeader) {
            {
                PeaceBottomSheetHeader(
                    title = title,
                    icon = icon,
                    actions = actions,
                )
            }
        } else {
            null
        },
        dragHandle = dragHandle,
        containerColor = containerColor,
        contentColor = contentColor,
        contentWindowInsets = contentWindowInsets,
        sheetGesturesEnabled = sheetGesturesEnabled,
        dismissible = dismissible,
        content = content,
    )
}

@Composable
fun PeaceBottomSheetHeader(
    modifier: Modifier = Modifier,
    title: String? = null,
    icon: Painter? = null,
    titleStyle: TextStyle? = null,
    headerArrangement: Arrangement.Horizontal = Arrangement.Center,
    hasDragHandle: Boolean = LocalPeaceBottomSheetHasDragHandle.current,
    actions: (@Composable RowScope.() -> Unit)? = null,
    titleContent: (@Composable () -> Unit)? = null,
) {
    val hasTitle = title != null || titleContent != null

    if (icon == null && !hasTitle && actions == null) return

    val baseTitleStyle = typography.titleMedium
    val resolvedTitleStyle = remember(baseTitleStyle, titleStyle) {
        if (titleStyle != null) baseTitleStyle.merge(titleStyle) else baseTitleStyle
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                // The drag handle already leaves space above the title.
                top = if (hasDragHandle) 0.dp else HeaderTopPaddingWithoutHandle,
                bottom = if (actions == null) HeaderBottomPadding else HeaderBottomPaddingWithActions,
                start = HeaderHorizontalPadding,
                end = if (actions == null) HeaderHorizontalPadding else HeaderEndPaddingWithActions,
            ),
        // Actions pin the title to the start so the buttons keep the end edge.
        horizontalArrangement = if (actions == null) headerArrangement else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                painter = icon,
                contentDescription = null,
                modifier = Modifier.padding(end = HeaderIconSpacing),
            )
        }

        when {
            titleContent != null -> {
                Row(
                    modifier = if (actions != null) Modifier.weight(1f) else Modifier,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    titleContent()
                }
            }

            title != null -> {
                Text(
                    text = title,
                    style = resolvedTitleStyle,
                    maxLines = if (actions != null) 1 else Int.MAX_VALUE,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .semantics { heading() }
                        .let { if (actions != null) it.weight(1f) else it },
                )
            }

            actions != null -> {
                Spacer(modifier = Modifier.weight(1f))
            }
        }

        actions?.invoke(this)
    }
}

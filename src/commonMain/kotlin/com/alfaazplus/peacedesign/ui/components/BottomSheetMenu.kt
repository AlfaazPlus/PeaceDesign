package com.alfaazplus.peacedesign.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.alfaazplus.peacedesign.theme.alpha

private val MenuHorizontalPadding = 12.dp
private val MenuBottomPadding = 20.dp
private val MenuItemHorizontalPadding = 20.dp
private val MenuItemVerticalPadding = 16.dp
private val MenuItemSpacing = 16.dp
private val MenuLoadingPadding = 24.dp
private val MenuBorderWidth = 1.dp
private const val DisabledAlpha = 0.5f

private val DefaultDragHandle: @Composable () -> Unit = {
    BottomSheetDefaults.DragHandle()
}

private val DefaultContentWindowInsets: @Composable () -> WindowInsets = {
    BottomSheetDefaults.contentWindowInsets
}

object BottomSheetMenuDefaults {
    val shape: CornerBasedShape
        @Composable get() = shapes.large

    val containerColor: Color
        @Composable get() = colorScheme.surfaceContainer

    val dividerColor: Color
        @Composable get() = colorScheme.outlineVariant.alpha(0.3f)

    val iconSize = 22.dp

    val labelStyle
        @Composable get() = typography.bodyLarge

    @Composable
    fun border(
        containerColor: Color = this.containerColor,
        sheetContainerColor: Color = colorScheme.background,
    ): BorderStroke? {
        // Same fill as the sheet, a sheet that matches the page, or AMOLED needs an edge.
        return if (
            containerColor == sheetContainerColor ||
            sheetContainerColor == colorScheme.background ||
            colorScheme.background == Color.Black
        ) {
            BorderStroke(MenuBorderWidth, colorScheme.outlineVariant.alpha(0.3f))
        } else {
            null
        }
    }
}

data class BottomSheetMenuItem(
    val text: String? = null,
    val icon: Painter? = null,
    val enabled: Boolean = true,
    val onDisabledClick: (() -> Unit)? = null,
    val trailing: (@Composable () -> Unit)? = null,
    // When set, this replaces the default icon + text row.
    val content: (@Composable RowScope.() -> Unit)? = null,
    val onClick: () -> Unit,
)

@Composable
fun BottomSheetMenu(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    title: String?,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    isLoading: Boolean = false,
    containerColor: Color = BottomSheetMenuDefaults.containerColor,
    dividerColor: Color = BottomSheetMenuDefaults.dividerColor,
    shape: Shape = BottomSheetMenuDefaults.shape,
    dragHandle: (@Composable () -> Unit)? = DefaultDragHandle,
    // Inner card color is containerColor; this is the sheet behind it.
    sheetContainerColor: Color = colorScheme.background,
    contentWindowInsets: @Composable () -> WindowInsets = DefaultContentWindowInsets,
    sheetGesturesEnabled: Boolean = true,
    dismissible: Boolean = true,
    items: @Composable () -> List<BottomSheetMenuItem>,
) {
    if (!isOpen) return

    BottomSheet(
        isOpen = true,
        onDismiss = onDismiss,
        modifier = modifier,
        icon = icon,
        title = title,
        actions = actions,
        dragHandle = dragHandle,
        containerColor = sheetContainerColor,
        contentWindowInsets = contentWindowInsets,
        sheetGesturesEnabled = sheetGesturesEnabled,
        dismissible = dismissible,
    ) {
        BottomSheetMenuContainer {
            if (isLoading) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = shape,
                    color = containerColor,
                    border = BottomSheetMenuDefaults.border(
                        containerColor,
                        sheetContainerColor
                    ),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(MenuLoadingPadding),
                        contentAlignment = Alignment.Center,
                    ) {
                        PeaceCircularLoader()
                    }
                }
            } else {
                BottomSheetMenuItems(
                    items = items(),
                    dividerColor = dividerColor,
                    containerColor = containerColor,
                    shape = shape,
                    border = BottomSheetMenuDefaults.border(
                        containerColor,
                        sheetContainerColor
                    ),
                )
            }
        }
    }
}

@Composable
fun BottomSheetMenuContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = MenuHorizontalPadding,
                end = MenuHorizontalPadding,
                bottom = MenuBottomPadding,
            )
            .verticalScroll(rememberScrollState()),
        content = content,
    )
}

@Composable
fun BottomSheetMenuItems(
    items: List<BottomSheetMenuItem>,
    modifier: Modifier = Modifier,
    dividerColor: Color = BottomSheetMenuDefaults.dividerColor,
    containerColor: Color = BottomSheetMenuDefaults.containerColor,
    shape: Shape = BottomSheetMenuDefaults.shape,
    border: BorderStroke? = BottomSheetMenuDefaults.border(containerColor),
) {
    Column(modifier = modifier.fillMaxWidth()) {
        items.forEachIndexed { index, item ->
            BottomSheetMenuItemCard(
                index = index,
                count = items.size,
                containerColor = containerColor,
                outerShape = shape as? CornerBasedShape ?: BottomSheetMenuDefaults.shape,
                border = border,
                dividerColor = dividerColor,
            ) {
                BottomSheetMenuItem(item)
            }
        }
    }
}

@Composable
private fun BottomSheetMenuItemCard(
    index: Int,
    count: Int,
    containerColor: Color,
    outerShape: CornerBasedShape,
    border: BorderStroke?,
    dividerColor: Color,
    content: @Composable ColumnScope.() -> Unit,
) {
    // Multi-item groups draw open side borders so the stack reads as one card.
    Surface(
        modifier = if (border != null && count > 1) {
            Modifier
                .fillMaxWidth()
                .groupedCardItemBorder(
                    isFirst = index == 0,
                    isLast = index == count - 1,
                    outerShape = outerShape,
                    border = border,
                )
        } else {
            Modifier.fillMaxWidth()
        },
        shape = groupedCardItemShape(index, count, outerShape),
        color = containerColor,
        border = if (count <= 1) border else null,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()

            if (index < count - 1) {
                BottomSheetMenuDivider(color = dividerColor)
            }
        }
    }
}

@Composable
fun BottomSheetMenuDivider(
    modifier: Modifier = Modifier,
    color: Color = BottomSheetMenuDefaults.dividerColor,
) {
    HorizontalDivider(
        modifier = modifier,
        color = color,
    )
}

@Composable
private fun BottomSheetMenuItem(
    item: BottomSheetMenuItem,
    modifier: Modifier = Modifier,
) {
    if (item.content != null) {
        BottomSheetMenuItem(
            onClick = item.onClick,
            modifier = modifier,
            enabled = item.enabled,
            onDisabledClick = item.onDisabledClick,
            content = item.content,
        )
    } else {
        BottomSheetMenuItem(
            onClick = item.onClick,
            modifier = modifier,
            enabled = item.enabled,
            onDisabledClick = item.onDisabledClick,
        ) {
            if (item.icon != null) {
                Icon(
                    painter = item.icon,
                    contentDescription = null,
                    modifier = Modifier.size(BottomSheetMenuDefaults.iconSize),
                )
            }

            item.text?.let { text ->
                Text(
                    text = text,
                    color = LocalContentColor.current,
                    style = BottomSheetMenuDefaults.labelStyle,
                    modifier = if (item.trailing != null) Modifier.weight(1f) else Modifier,
                )
            }

            item.trailing?.invoke()
        }
    }
}

@Composable
private fun BottomSheetMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    enabled: Boolean = true,
    onDisabledClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    BottomSheetMenuItem(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        onDisabledClick = onDisabledClick,
    ) {
        if (icon != null) {
            Icon(
                painter = icon,
                contentDescription = null,
                modifier = Modifier.size(BottomSheetMenuDefaults.iconSize),
            )
        }

        Text(
            text = text,
            color = LocalContentColor.current,
            style = BottomSheetMenuDefaults.labelStyle,
            modifier = if (trailing != null) Modifier.weight(1f) else Modifier,
        )

        trailing?.invoke()
    }
}

@Composable
private fun BottomSheetMenuItem(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onDisabledClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val contentColor = if (enabled) {
        LocalContentColor.current
    } else {
        LocalContentColor.current.alpha(DisabledAlpha)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                // Disabled rows can still handle taps, e.g. to explain why they are off
                enabled = enabled || onDisabledClick != null,
                role = Role.Button,
            ) {
                if (enabled) {
                    onClick()
                } else {
                    onDisabledClick?.invoke()
                }
            }
            .padding(
                horizontal = MenuItemHorizontalPadding,
                vertical = MenuItemVerticalPadding,
            ),
        horizontalArrangement = Arrangement.spacedBy(MenuItemSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides contentColor,
            LocalTextStyle provides BottomSheetMenuDefaults.labelStyle,
        ) {
            content()
        }
    }
}


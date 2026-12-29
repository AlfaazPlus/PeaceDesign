package com.alfaazplus.peacedesign.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.alfaazplus.peacedesign.theme.alpha

object GroupedCardDefaults {
    val horizontalPadding = 16.dp
    val verticalPadding = 10.dp
    val rowPadding = PaddingValues(horizontal = horizontalPadding, vertical = verticalPadding)
    val minRowHeight = 52.dp
    val controlSize = 20.dp
    val rowSpacing = 16.dp
    val titleSubtitleSpacing = 2.dp
    val disabledAlpha = 0.5f
    val unselectedControlAlpha = 0.45f

    val contentStart = horizontalPadding
    val contentStartWithLeading = horizontalPadding + controlSize + rowSpacing
    val dividerStartPadding = contentStartWithLeading
    val dividerEndPadding = horizontalPadding
    val dividerThickness = DividerDefaults.Thickness
    val borderWidth = 1.dp
    val categoryLabelPadding = PaddingValues(start = horizontalPadding, top = 16.dp, bottom = 8.dp)

    val lineHeightStyle = LineHeightStyle.Default.copy(
        mode = LineHeightStyle.Mode.Tight,
        alignment = LineHeightStyle.Alignment.Center,
    )

    val shape: CornerBasedShape
        @Composable get() = shapes.medium

    val containerColor: Color
        @Composable get() = colorScheme.surfaceContainerLow

    val selectedContainerColor: Color
        @Composable get() = Color.Transparent

    val titleColor: Color
        @Composable get() = colorScheme.onSurface

    val subtitleColor: Color
        @Composable get() = colorScheme.onSurfaceVariant

    val dividerColor: Color
        @Composable get() = colorScheme.outlineVariant.alpha(0.35f)

    val categoryLabelColor: Color
        @Composable get() = colorScheme.primary

    val borderColor: Color
        @Composable get() = colorScheme.outlineVariant.alpha(0.4f)

    @Composable
    fun border(containerColor: Color = this.containerColor): BorderStroke? {
        return if (containerColor == colorScheme.background) {
            BorderStroke(borderWidth, borderColor)
        } else {
            null
        }
    }
}

@Immutable
private class GroupedCardShapes(
    val single: Shape,
    val first: Shape,
    val last: Shape,
) {
    fun forPosition(index: Int, count: Int): Shape {
        if (count <= 1) return single

        return when (index) {
            0 -> first
            count - 1 -> last
            else -> RectangleShape
        }
    }
}

@Composable
private fun rememberGroupedCardShapes(outerShape: CornerBasedShape): GroupedCardShapes {
    return remember(outerShape) {
        GroupedCardShapes(
            single = outerShape,
            first = outerShape.copy(
                bottomStart = ZeroCornerSize,
                bottomEnd = ZeroCornerSize,
            ),
            last = outerShape.copy(
                topStart = ZeroCornerSize,
                topEnd = ZeroCornerSize,
            ),
        )
    }
}

@Composable
fun groupedCardItemShape(
    index: Int,
    count: Int,
    outerShape: CornerBasedShape = GroupedCardDefaults.shape,
): Shape {
    return rememberGroupedCardShapes(outerShape).forPosition(index, count)
}

@Composable
fun GroupedCard(
    modifier: Modifier = Modifier,
    shape: Shape = GroupedCardDefaults.shape,
    containerColor: Color = GroupedCardDefaults.containerColor,
    border: BorderStroke? = GroupedCardDefaults.border(containerColor),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor,
        border = border,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            content = content,
        )
    }
}

private fun Modifier.groupedCardItemBorder(
    index: Int,
    count: Int,
    outerShape: CornerBasedShape,
    border: BorderStroke,
): Modifier = drawWithCache {
    val strokePx = border.width.toPx()
    val halfStroke = strokePx / 2f
    val left = halfStroke
    val right = size.width - halfStroke
    val top = halfStroke
    val bottom = size.height - halfStroke
    val stroke = Stroke(width = strokePx)

    val path = Path().apply {
        when (index) {
            0 -> {
                val topLeft = outerShape.topStart.toPx(size, this@drawWithCache)
                val topRight = outerShape.topEnd.toPx(size, this@drawWithCache)
                val maxRadius = (size.width / 2f).coerceAtMost(size.height)
                val tl = (topLeft - halfStroke).coerceIn(0f, maxRadius)
                val tr = (topRight - halfStroke).coerceIn(0f, maxRadius)

                moveTo(left, size.height)
                lineTo(left, top + tl)

                if (tl > 0f) {
                    arcTo(
                        rect = Rect(left, top, left + tl * 2f, top + tl * 2f),
                        startAngleDegrees = 180f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false,
                    )
                }

                lineTo(right - tr, top)

                if (tr > 0f) {
                    arcTo(
                        rect = Rect(right - tr * 2f, top, right, top + tr * 2f),
                        startAngleDegrees = 270f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false,
                    )
                }

                lineTo(right, size.height)
            }

            count - 1 -> {
                val bottomLeft = outerShape.bottomStart.toPx(size, this@drawWithCache)
                val bottomRight = outerShape.bottomEnd.toPx(size, this@drawWithCache)
                val maxRadius = (size.width / 2f).coerceAtMost(size.height)
                val bl = (bottomLeft - halfStroke).coerceIn(0f, maxRadius)
                val br = (bottomRight - halfStroke).coerceIn(0f, maxRadius)

                moveTo(left, 0f)
                lineTo(left, bottom - bl)

                if (bl > 0f) {
                    arcTo(
                        rect = Rect(left, bottom - bl * 2f, left + bl * 2f, bottom),
                        startAngleDegrees = 180f,
                        sweepAngleDegrees = -90f,
                        forceMoveTo = false,
                    )
                }

                lineTo(right - br, bottom)

                if (br > 0f) {
                    arcTo(
                        rect = Rect(right - br * 2f, bottom - br * 2f, right, bottom),
                        startAngleDegrees = 90f,
                        sweepAngleDegrees = -90f,
                        forceMoveTo = false,
                    )
                }

                lineTo(right, 0f)
            }

            else -> Unit
        }
    }

    onDrawWithContent {
        drawContent()

        if (index == 0 || index == count - 1) {
            drawPath(path = path, brush = border.brush, style = stroke)
        } else {
            drawLine(
                brush = border.brush,
                start = Offset(left, 0f),
                end = Offset(left, size.height),
                strokeWidth = strokePx,
            )
            drawLine(
                brush = border.brush,
                start = Offset(right, 0f),
                end = Offset(right, size.height),
                strokeWidth = strokePx,
            )
        }
    }
}

@Composable
fun GroupedCardItem(
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    outerShape: CornerBasedShape = GroupedCardDefaults.shape,
    containerColor: Color = GroupedCardDefaults.containerColor,
    border: BorderStroke? = GroupedCardDefaults.border(containerColor),
    showDivider: Boolean = true,
    dividerStartPadding: Dp = GroupedCardDefaults.dividerStartPadding,
    dividerEndPadding: Dp = GroupedCardDefaults.dividerEndPadding,
    content: @Composable ColumnScope.() -> Unit,
) {
    val itemShape = rememberGroupedCardShapes(outerShape).forPosition(index, count)
    val isSingle = count <= 1
    val itemModifier = if (border != null && !isSingle) {
        modifier
            .fillMaxWidth()
            .groupedCardItemBorder(index, count, outerShape, border)
    } else {
        modifier.fillMaxWidth()
    }

    Surface(
        modifier = itemModifier,
        shape = itemShape,
        color = containerColor,
        border = if (isSingle) border else null,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()

            if (showDivider && index < count - 1) {
                GroupedCardDivider(
                    startPadding = dividerStartPadding,
                    endPadding = dividerEndPadding,
                )
            }
        }
    }
}

fun <T> LazyListScope.groupedCardItems(
    items: List<T>,
    key: ((index: Int, item: T) -> Any)? = null,
    contentType: (index: Int, item: T) -> Any? = { _, _ -> null },
    showDivider: Boolean = true,
    dividerStartPadding: Dp = GroupedCardDefaults.dividerStartPadding,
    dividerEndPadding: Dp = GroupedCardDefaults.dividerEndPadding,
    outerShape: CornerBasedShape? = null,
    containerColor: Color? = null,
    border: BorderStroke? = null,
    itemContent: @Composable LazyItemScope.(index: Int, item: T) -> Unit,
) {
    val count = items.size

    itemsIndexed(
        items = items,
        key = key,
        contentType = contentType,
    ) { index, item ->
        val resolvedColor = containerColor ?: GroupedCardDefaults.containerColor

        GroupedCardItem(
            index = index,
            count = count,
            outerShape = outerShape ?: GroupedCardDefaults.shape,
            containerColor = resolvedColor,
            border = border ?: GroupedCardDefaults.border(resolvedColor),
            showDivider = showDivider,
            dividerStartPadding = dividerStartPadding,
            dividerEndPadding = dividerEndPadding,
        ) {
            itemContent(index, item)
        }
    }
}

@Composable
fun GroupedCardCategoryLabel(
    title: String,
    modifier: Modifier = Modifier,
    color: Color = GroupedCardDefaults.categoryLabelColor,
    contentPadding: PaddingValues = GroupedCardDefaults.categoryLabelPadding,
) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        modifier = modifier.padding(contentPadding),
    )
}

@Composable
fun GroupedCardDivider(
    modifier: Modifier = Modifier,
    startPadding: Dp = GroupedCardDefaults.dividerStartPadding,
    endPadding: Dp = GroupedCardDefaults.dividerEndPadding,
    thickness: Dp = GroupedCardDefaults.dividerThickness,
    color: Color = GroupedCardDefaults.dividerColor,
) {
    HorizontalDivider(
        modifier = modifier.padding(start = startPadding, end = endPadding),
        thickness = thickness,
        color = color,
    )
}

@Composable
fun GroupedRadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    RadioButton(
        selected = selected,
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(GroupedCardDefaults.controlSize),
        colors = RadioButtonDefaults.colors(
            selectedColor = colorScheme.primary,
            unselectedColor = colorScheme.onSurfaceVariant.alpha(GroupedCardDefaults.unselectedControlAlpha),
        ),
    )
}

@Composable
fun GroupedCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Checkbox(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        modifier = modifier.size(GroupedCardDefaults.controlSize),
        colors = CheckboxDefaults.colors(
            checkedColor = colorScheme.primary,
            uncheckedColor = colorScheme.onSurfaceVariant.alpha(GroupedCardDefaults.unselectedControlAlpha),
        ),
    )
}

@Composable
fun GroupedCardRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    selected: Boolean = false,
    enabled: Boolean = true,
    role: Role? = null,
    titleColor: Color = GroupedCardDefaults.titleColor,
    selectedContainerColor: Color = GroupedCardDefaults.selectedContainerColor,
    contentPadding: PaddingValues = GroupedCardDefaults.rowPadding,
    titleMaxLines: Int = 2,
    subtitleMaxLines: Int = 2,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
) {
    val clickModifier = if (role != null) {
        Modifier.selectable(
            selected = selected,
            enabled = enabled,
            role = role,
            onClick = onClick,
        )
    } else {
        Modifier.clickable(
            enabled = enabled,
            onClick = onClick,
        )
    }

    val containerModifier = if (selected && selectedContainerColor != Color.Transparent) {
        modifier
            .fillMaxWidth()
            .background(selectedContainerColor)
    } else {
        modifier.fillMaxWidth()
    }

    val rowModifier = Modifier
        .fillMaxWidth()
        .heightIn(min = GroupedCardDefaults.minRowHeight)
        .then(clickModifier)
        .padding(contentPadding)
        .let { if (enabled) it else it.alpha(GroupedCardDefaults.disabledAlpha) }

    Column(modifier = containerModifier) {
        Row(
            modifier = rowModifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(GroupedCardDefaults.rowSpacing),
        ) {
            if (leading != null) {
                Box(
                    modifier = Modifier.widthIn(min = GroupedCardDefaults.controlSize),
                    contentAlignment = Alignment.Center,
                ) {
                    leading()
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(GroupedCardDefaults.titleSubtitleSpacing),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        lineHeightStyle = GroupedCardDefaults.lineHeightStyle,
                    ),
                    color = titleColor,
                    maxLines = titleMaxLines,
                    overflow = TextOverflow.Ellipsis,
                )

                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            lineHeightStyle = GroupedCardDefaults.lineHeightStyle,
                        ),
                        color = GroupedCardDefaults.subtitleColor,
                        maxLines = subtitleMaxLines,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (trailing != null) {
                Box(
                    modifier = Modifier.widthIn(min = GroupedCardDefaults.controlSize),
                    contentAlignment = Alignment.Center,
                ) {
                    trailing()
                }
            }
        }

        if (footer != null) {
            footer()
        }
    }
}

@Composable
fun GroupedRadioCard(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    shape: Shape = GroupedCardDefaults.shape,
    containerColor: Color = GroupedCardDefaults.containerColor,
    border: BorderStroke? = GroupedCardDefaults.border(containerColor),
    trailing: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
) {
    GroupedCard(
        modifier = modifier,
        shape = shape,
        containerColor = containerColor,
        border = border,
    ) {
        GroupedCardRow(
            title = title,
            subtitle = subtitle,
            selected = selected,
            enabled = enabled,
            role = Role.RadioButton,
            selectedContainerColor = Color.Transparent,
            contentPadding = GroupedCardDefaults.rowPadding,
            leading = {
                GroupedRadioButton(
                    selected = selected,
                    onClick = null,
                    enabled = enabled,
                )
            },
            trailing = trailing,
            footer = footer,
            onClick = onClick,
        )
    }
}

package com.alfaazplus.peacedesign.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.alfaazplus.peacedesign.theme.alpha
import com.alfaazplus.peacedesign.theme.commonBorderColor

private val HorizontalPadding = 16.dp
private val VerticalPadding = 10.dp
private val RowPadding = PaddingValues(horizontal = HorizontalPadding, vertical = VerticalPadding)
private val MinRowHeight = 52.dp
private val ControlSize = 20.dp
private val RowSpacing = 16.dp
private val TitleSubtitleSpacing = 2.dp
private val DividerStartWithLeading = HorizontalPadding + ControlSize + RowSpacing
private val BorderWidth = 1.dp
private val CategoryLabelPadding =
    PaddingValues(start = HorizontalPadding, top = 16.dp, bottom = 8.dp)
private const val DisabledAlpha = 0.5f
private const val UnselectedControlAlpha = 0.45f
private const val MaxRowLines = 2

private val TightLineHeightStyle = LineHeightStyle.Default.copy(
    mode = LineHeightStyle.Mode.Tight,
    alignment = LineHeightStyle.Alignment.Center,
)

object GroupedCardDefaults {
    val shape: CornerBasedShape
        @Composable get() = shapes.medium

    val containerColor: Color
        @Composable get() = colorScheme.surfaceContainerLow

    val borderColor: Color
        @Composable get() = commonBorderColor()

    @Composable
    fun border(containerColor: Color = this.containerColor): BorderStroke? {
        // Same fill as the page needs an edge; raised surfaces already separate.
        return if (containerColor == colorScheme.background) {
            BorderStroke(BorderWidth, borderColor)
        } else {
            null
        }
    }
}

@Composable
fun groupedCardItemShape(
    index: Int,
    count: Int,
    outerShape: CornerBasedShape = GroupedCardDefaults.shape,
): Shape {
    if (count <= 1) return outerShape

    return when (index) {
        0 -> remember(outerShape) {
            outerShape.copy(bottomStart = ZeroCornerSize, bottomEnd = ZeroCornerSize)
        }

        count - 1 -> remember(outerShape) {
            outerShape.copy(topStart = ZeroCornerSize, topEnd = ZeroCornerSize)
        }

        else -> RectangleShape
    }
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

internal fun Modifier.groupedCardItemBorder(
    isFirst: Boolean,
    isLast: Boolean,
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

    val path = if (isFirst || isLast) {
        val maxRadius = (size.width / 2f).coerceAtMost(size.height)

        Path().apply {
            if (isFirst) {
                val tl = (outerShape.topStart.toPx(size, this@drawWithCache) - halfStroke)
                    .coerceIn(0f, maxRadius)
                val tr = (outerShape.topEnd.toPx(size, this@drawWithCache) - halfStroke)
                    .coerceIn(0f, maxRadius)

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
            } else {
                val bl = (outerShape.bottomStart.toPx(size, this@drawWithCache) - halfStroke)
                    .coerceIn(0f, maxRadius)
                val br = (outerShape.bottomEnd.toPx(size, this@drawWithCache) - halfStroke)
                    .coerceIn(0f, maxRadius)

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
        }
    } else {
        null
    }

    onDrawWithContent {
        drawContent()

        if (path != null) {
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
    containerColor: Color = GroupedCardDefaults.containerColor,
    border: BorderStroke? = GroupedCardDefaults.border(containerColor),
    showDivider: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val outerShape = GroupedCardDefaults.shape
    val itemShape = groupedCardItemShape(index, count, outerShape)
    val isSingle = count <= 1
    // Multi-item groups draw open side borders so the stack reads as one card.
    val itemModifier = if (border != null && !isSingle) {
        modifier
            .fillMaxWidth()
            .groupedCardItemBorder(
                isFirst = index == 0,
                isLast = index == count - 1,
                outerShape = outerShape,
                border = border,
            )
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
                GroupedCardDivider(startPadding = DividerStartWithLeading)
            }
        }
    }
}

fun <T> LazyListScope.groupedCardItems(
    items: List<T>,
    key: ((index: Int, item: T) -> Any)? = null,
    contentType: (index: Int, item: T) -> Any? = { _, _ -> null },
    showDivider: Boolean = true,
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
            containerColor = resolvedColor,
            border = border ?: GroupedCardDefaults.border(resolvedColor),
            showDivider = showDivider,
        ) {
            itemContent(index, item)
        }
    }
}

@Composable
fun GroupedCardCategoryLabel(
    title: String,
    modifier: Modifier = Modifier,
    color: Color = colorScheme.primary,
) {
    Text(
        text = title,
        style = typography.labelMedium,
        color = color,
        modifier = modifier.padding(CategoryLabelPadding),
    )
}

@Composable
fun GroupedCardDivider(
    modifier: Modifier = Modifier,
    startPadding: Dp = HorizontalPadding,
) {
    HorizontalDivider(
        modifier = modifier.padding(start = startPadding, end = HorizontalPadding),
        thickness = DividerDefaults.Thickness,
        color = colorScheme.outlineVariant.alpha(0.35f),
    )
}

@Composable
fun GroupedRadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = RadioButtonDefaults.colors(
        selectedColor = colorScheme.primary,
        unselectedColor = colorScheme.onSurfaceVariant.alpha(UnselectedControlAlpha),
    )

    RadioButton(
        selected = selected,
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(ControlSize),
        colors = colors,
    )
}

@Composable
fun GroupedCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = CheckboxDefaults.colors(
        checkedColor = colorScheme.primary,
        uncheckedColor = colorScheme.onSurfaceVariant.alpha(UnselectedControlAlpha),
    )

    Checkbox(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        modifier = modifier.size(ControlSize),
        colors = colors,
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
    titleColor: Color = colorScheme.onSurface,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
) {
    val baseTitleStyle = typography.labelLarge
    val titleStyle = remember(baseTitleStyle) {
        baseTitleStyle.copy(lineHeightStyle = TightLineHeightStyle)
    }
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

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = MinRowHeight)
                .then(clickModifier)
                .padding(RowPadding)
                .let { if (enabled) it else it.alpha(DisabledAlpha) },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RowSpacing),
        ) {
            if (leading != null) {
                Box(
                    modifier = Modifier.widthIn(min = ControlSize),
                    contentAlignment = Alignment.Center,
                ) {
                    leading()
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(TitleSubtitleSpacing),
            ) {
                Text(
                    text = title,
                    style = titleStyle,
                    color = titleColor,
                    maxLines = MaxRowLines,
                    overflow = TextOverflow.Ellipsis,
                )

                if (!subtitle.isNullOrBlank()) {
                    val baseSubtitleStyle = typography.bodySmall
                    val subtitleStyle = remember(baseSubtitleStyle) {
                        baseSubtitleStyle.copy(lineHeightStyle = TightLineHeightStyle)
                    }

                    Text(
                        text = subtitle,
                        style = subtitleStyle,
                        color = colorScheme.onSurface.alpha(0.75f),
                        maxLines = MaxRowLines,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (trailing != null) {
                Box(
                    modifier = Modifier.widthIn(min = ControlSize),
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
    containerColor: Color = GroupedCardDefaults.containerColor,
    border: BorderStroke? = GroupedCardDefaults.border(containerColor),
    trailing: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
) {
    GroupedCard(
        modifier = modifier,
        containerColor = containerColor,
        border = border,
    ) {
        GroupedCardRow(
            title = title,
            subtitle = subtitle,
            selected = selected,
            enabled = enabled,
            role = Role.RadioButton,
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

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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alfaazplus.peacedesign.resources.Res
import com.alfaazplus.peacedesign.resources.ic_check
import com.alfaazplus.peacedesign.theme.alpha
import org.jetbrains.compose.resources.painterResource

private val MenuMinWidth = 180.dp
private val MenuMaxWidth = 280.dp
private val MenuMaxHeight = 360.dp
private val MenuContentPadding = PaddingValues(horizontal = 6.dp)
private val MenuItemPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
private val MenuItemSpacing = 0.dp
private val MenuMinItemHeight = 42.dp
private val MenuIconSpacing = 10.dp
private val MenuIconMinSize = 20.dp
private val MenuCheckSize = 16.dp
private val MenuShadowElevation = 4.dp
private val MenuContainerShape = RoundedCornerShape(12.dp)
private val MenuItemShape = RoundedCornerShape(8.dp)
private const val DisabledAlpha = 0.38f

object PeaceDropdownMenuDefaults {
    val offset = DpOffset(0.dp, 4.dp)

    val shape: Shape = MenuContainerShape

    val containerColor: Color
        @Composable get() = colorScheme.surface

    val borderColor: Color
        @Composable get() = colorScheme.outlineVariant.alpha(0.5f)

    @Composable
    fun border(color: Color = borderColor): BorderStroke = BorderStroke(1.dp, color)
}

@Composable
fun PeaceDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = PeaceDropdownMenuDefaults.offset,
    containerColor: Color = PeaceDropdownMenuDefaults.containerColor,
    border: BorderStroke? = PeaceDropdownMenuDefaults.border(),
    content: @Composable ColumnScope.() -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier
            .widthIn(min = MenuMinWidth, max = MenuMaxWidth)
            .heightIn(max = MenuMaxHeight),
        offset = offset,
        shape = PeaceDropdownMenuDefaults.shape,
        containerColor = containerColor,
        tonalElevation = 0.dp,
        shadowElevation = MenuShadowElevation,
        border = border,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MenuContentPadding),
            verticalArrangement = Arrangement.spacedBy(MenuItemSpacing),
            content = content,
        )
    }
}

@Composable
fun PeaceDropdownMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    selected: Boolean = false,
    enabled: Boolean = true,
    destructive: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val contentColor = when {
        destructive -> colorScheme.error
        selected -> colorScheme.primary
        else -> colorScheme.onSurface
    }
    val backgroundColor = if (selected && !destructive) {
        colorScheme.primary.alpha(0.08f)
    } else {
        Color.Transparent
    }

    // Selected rows announce as a radio choice; the rest are plain buttons.
    val clickModifier = if (selected) {
        Modifier.selectable(
            selected = true,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = onClick,
        )
    } else {
        Modifier.clickable(
            enabled = enabled,
            role = Role.Button,
            onClick = onClick,
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = MenuMinItemHeight)
            .clip(MenuItemShape)
            .background(backgroundColor)
            .then(clickModifier)
            .let { if (enabled) it else it.alpha(DisabledAlpha) }
            .padding(MenuItemPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MenuIconSpacing),
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            if (leadingIcon != null) {
                Box(
                    modifier = Modifier.sizeIn(
                        minWidth = MenuIconMinSize,
                        minHeight = MenuIconMinSize,
                    ),
                    contentAlignment = Alignment.Center,
                ) {
                    leadingIcon()
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = text,
                    style = typography.bodyMedium,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (trailingIcon != null) {
                Box(
                    modifier = Modifier.sizeIn(
                        minWidth = MenuIconMinSize,
                        minHeight = MenuIconMinSize,
                    ),
                    contentAlignment = Alignment.Center,
                ) {
                    trailingIcon()
                }
            } else if (selected && !destructive) {
                Icon(
                    painter = painterResource(Res.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(MenuCheckSize),
                    tint = contentColor,
                )
            }
        }
    }
}

@Composable
fun PeaceDropdownMenuDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        thickness = DividerDefaults.Thickness,
        color = colorScheme.outlineVariant.alpha(0.3f),
    )
}

@Composable
fun PeaceDropdownMenuLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    val baseLabelStyle = typography.labelSmall
    val labelStyle = remember(baseLabelStyle) {
        baseLabelStyle.copy(
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp,
        )
    }

    Text(
        text = text,
        style = labelStyle,
        color = colorScheme.onSurfaceVariant.alpha(0.8f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

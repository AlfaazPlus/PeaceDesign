package com.alfaazplus.peacedesign.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alfaazplus.peacedesign.theme.commonBorderColor

private val HeaderHorizontalPadding = 16.dp
private val HeaderVerticalPadding = 8.dp
private val HeaderIconSize = 25.dp
private val HeaderTitlePadding = 15.dp
private val CloseButtonSize = 40.dp
private val ItemHorizontalPadding = 20.dp
private val ItemVerticalPadding = 10.dp
private val ItemIconSize = 20.dp
private val ItemIconSpacing = 17.dp
private val ListTopPadding = 12.dp
private val ListBottomPadding = 20.dp
private val GroupDividerPadding = 6.dp
private val BorderWidth = 1.dp
private const val SheetWidthFraction = 0.95f
private const val SheetMaxHeightFraction = 0.8f

data class IndexMenuItem(
    val title: String,
    val icon: Painter,
    val iconTint: Color? = null,
    val textColor: Color? = null,
    val showBadge: Boolean = false,
    val onClick: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndexMenu(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    title: String,
    icon: Painter,
    closeIcon: Painter,
    closeContentDescription: String,
    groups: @Composable () -> List<List<IndexMenuItem>>,
) {
    val density = LocalDensity.current
    val containerSize = LocalWindowInfo.current.containerSize
    val windowWidth = with(density) { containerSize.width.toDp() }
    val windowHeight = with(density) { containerSize.height.toDp() }
    val sheetMaxWidth = windowWidth * SheetWidthFraction
    val borderColor = commonBorderColor()
    val scrollState = rememberScrollState()

    PeaceBottomSheetBare(
        isOpen = isOpen,
        onDismiss = onDismiss,
        modifier = Modifier.padding(bottom = (windowWidth - sheetMaxWidth) / 2),
        containerColor = Color.Transparent,
        dragHandle = null,
        sheetMaxWidth = minOf(sheetMaxWidth, BottomSheetDefaults.SheetMaxWidth),
        contentWindowInsets = {
            WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical)
        },
    ) {
        Column(
            modifier = Modifier
                .heightIn(max = windowHeight * SheetMaxHeightFraction)
                .background(colorScheme.surface, shapes.large)
                .border(BorderWidth, borderColor, shapes.large),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = HeaderHorizontalPadding,
                        vertical = HeaderVerticalPadding
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start,
            ) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    modifier = Modifier.size(HeaderIconSize),
                )

                Text(
                    text = title,
                    modifier = Modifier
                        .padding(horizontal = HeaderTitlePadding)
                        .weight(1f),
                    style = typography.titleLarge,
                )

                IconButton(
                    modifier = Modifier
                        .size(CloseButtonSize)
                        .clip(CircleShape),
                    onClick = onDismiss,
                ) {
                    Icon(
                        painter = closeIcon,
                        contentDescription = closeContentDescription,
                    )
                }
            }

            HorizontalDivider(
                thickness = BorderWidth,
                color = borderColor,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalFadingEdge(scrollState),
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(scrollState)
                        .padding(top = ListTopPadding, bottom = ListBottomPadding),
                ) {
                    val menuGroups = groups()

                    menuGroups.forEachIndexed { groupIndex, group ->
                        group.forEach { item ->
                            IndexMenuItemRow(item, onDismiss)
                        }

                        if (groupIndex < menuGroups.lastIndex) {
                            HorizontalDivider(
                                thickness = BorderWidth,
                                color = borderColor,
                                modifier = Modifier.padding(vertical = GroupDividerPadding),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IndexMenuItemRow(
    item: IndexMenuItem,
    onClose: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                item.onClick()
                onClose()
            }
            .padding(horizontal = ItemHorizontalPadding, vertical = ItemVerticalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = item.icon,
            contentDescription = null,
            modifier = Modifier.size(ItemIconSize),
            tint = item.iconTint ?: LocalContentColor.current,
        )

        Spacer(modifier = Modifier.width(ItemIconSpacing))

        Text(
            text = item.title,
            modifier = Modifier.weight(1f),
            color = item.textColor ?: colorScheme.onSurface,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )

        if (item.showBadge) {
            Badge(containerColor = colorScheme.primary)
        }
    }
}

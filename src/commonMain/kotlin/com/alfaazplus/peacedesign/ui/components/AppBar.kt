package com.alfaazplus.peacedesign.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.alfaazplus.peacedesign.platform.rememberBackInvoker
import com.alfaazplus.peacedesign.resources.Res
import com.alfaazplus.peacedesign.resources.ic_arrow_left
import com.alfaazplus.peacedesign.resources.ic_search
import com.alfaazplus.peacedesign.theme.commonBorderColor
import org.jetbrains.compose.resources.painterResource

private val AppBarShadowElevation = 4.dp
private val AppBarBorderStroke = 1.dp

// Shadow is invisible on AMOLED because the bar and page are both black.
@Composable
fun Modifier.amoledAppBarBottomBorder(): Modifier {
    if (colorScheme.background != Color.Black) {
        return this
    }

    val borderColor = commonBorderColor()

    return drawWithContent {
        drawContent()

        val strokeWidth = AppBarBorderStroke.toPx()
        val y = size.height - strokeWidth / 2f

        drawLine(
            color = borderColor,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = strokeWidth,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBar(
    title: String? = null,
    titleContent: (@Composable () -> Unit)? = null,
    bgColor: Color = colorScheme.surfaceContainer,
    color: Color = colorScheme.onSurface,
    searchQuery: String = "",
    onSearchQueryChange: ((String) -> Unit)? = null,
    searchPlaceholder: String? = null,
    shadowElevation: Dp = AppBarShadowElevation,
    showNavigationIcon: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val invokeBack = rememberBackInvoker()
    var searchExpanded by remember { mutableStateOf(false) }
    val searchFocusRequester = remember { FocusRequester() }
    val onSearch = onSearchQueryChange
    val searchEnabled = onSearch != null
    val backLabel = "Go back"
    val searchLabel = "Search"

    LaunchedEffect(searchExpanded) {
        if (searchExpanded) {
            searchFocusRequester.requestFocus()
        }
    }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = searchEnabled && searchExpanded,
        onBackCompleted = { searchExpanded = false },
    )

    TopAppBar(
        modifier = Modifier
            .shadow(shadowElevation)
            .amoledAppBarBottomBorder(),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = bgColor,
            scrolledContainerColor = bgColor,
            navigationIconContentColor = color,
            titleContentColor = color,
            actionIconContentColor = color,
        ),
        title = {
            if (searchEnabled && searchExpanded) {
                SearchTextField(
                    value = searchQuery,
                    onValueChange = onSearch,
                    placeholder = searchPlaceholder ?: searchLabel,
                    modifier = Modifier.focusRequester(searchFocusRequester),
                )
            } else if (titleContent != null) {
                titleContent()
            } else if (title != null) {
                Text(text = title)
            }
        },
        navigationIcon = {
            if (showNavigationIcon) {
                IconButton(
                    onClick = {
                        if (searchEnabled && searchExpanded) {
                            searchExpanded = false
                        } else {
                            invokeBack()
                        }
                    },
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_arrow_left),
                        contentDescription = backLabel,
                    )
                }
            }
        },
        actions = {
            if (!searchExpanded) {
                if (searchEnabled) {
                    SimpleTooltip(text = searchLabel) {
                        IconButton(
                            onClick = { searchExpanded = true },
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_search),
                                contentDescription = searchLabel,
                            )
                        }
                    }
                }

                actions()
            }
        },
    )
}

package com.alfaazplus.peacedesign.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.alfaazplus.peacedesign.theme.commonBorderColor

private val DialogMinWidth = 280.dp
private val DialogMinHeight = 72.dp
private val DialogMaxWidth = 610.dp
private val DialogMaxHeight = 560.dp
private const val DialogMaxFraction = 0.9f
private val DialogHorizontalPadding = 20.dp
private val DialogTitleTopPadding = 16.dp
private val DialogContentVerticalPadding = 16.dp
private val DialogActionsPadding = 10.dp
private val DialogActionSpacing = 10.dp
private val DialogBorderWidth = 1.dp
private val WaitingContentSpacing = 16.dp
private val WaitingContentVerticalPadding = 8.dp

enum class AlertDialogActionStyle {
    Default,
    Primary,
    Danger,
}

data class AlertDialogAction(
    val text: String,
    val style: AlertDialogActionStyle = AlertDialogActionStyle.Default,
    val dismissOnClick: Boolean = true,
    val onClick: () -> Unit = {},
)

object AlertDialogDefaults {
    val shape: Shape
        @Composable get() = shapes.large

    val containerColor: Color
        @Composable get() = colorScheme.surface

    val contentColor: Color
        @Composable get() = colorScheme.onSurface

    val properties = DialogProperties(
        dismissOnBackPress = true,
        dismissOnClickOutside = true,
        usePlatformDefaultWidth = false,
    )

    @Composable
    fun border(containerColor: Color = this.containerColor): BorderStroke? {
        // Same fill as the page, or AMOLED, needs an edge so the dialog still reads as a card.
        return if (
            containerColor == colorScheme.background ||
            colorScheme.background == Color.Black
        ) {
            BorderStroke(DialogBorderWidth, commonBorderColor())
        } else {
            null
        }
    }
}

@Composable
private fun AlertDialogAction.buttonColors() = ButtonDefaults.textButtonColors(
    containerColor = when (style) {
        AlertDialogActionStyle.Default -> colorScheme.surfaceVariant
        AlertDialogActionStyle.Primary -> colorScheme.primary
        AlertDialogActionStyle.Danger -> colorScheme.errorContainer
    },
    contentColor = when (style) {
        AlertDialogActionStyle.Default -> colorScheme.onSurfaceVariant
        AlertDialogActionStyle.Primary -> colorScheme.onPrimary
        AlertDialogActionStyle.Danger -> colorScheme.onErrorContainer
    },
    disabledContainerColor = Color.Unspecified,
    disabledContentColor = Color.Unspecified,
)

@Composable
private fun AlertDialogAction.buttonBorder(): BorderStroke? {
    // Default fill matches the dialog on AMOLED, so the button needs an edge.
    return if (
        style == AlertDialogActionStyle.Default &&
        colorScheme.background == Color.Black
    ) {
        BorderStroke(DialogBorderWidth, commonBorderColor())
    } else {
        null
    }
}

@Composable
fun AlertDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    properties: DialogProperties = AlertDialogDefaults.properties,
    actions: List<AlertDialogAction> = emptyList(),
    containerColor: Color = AlertDialogDefaults.containerColor,
    contentColor: Color = AlertDialogDefaults.contentColor,
    content: @Composable () -> Unit = {},
) {
    if (!isOpen) return

    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val containerSize = LocalWindowInfo.current.containerSize
    val windowWidth = with(density) { containerSize.width.toDp() }
    val windowHeight = with(density) { containerSize.height.toDp() }
    val maxDialogWidth = minOf(DialogMaxWidth, windowWidth * DialogMaxFraction)
    val maxDialogHeight = minOf(DialogMaxHeight, windowHeight * DialogMaxFraction)
    val dismissible = properties.dismissOnBackPress || properties.dismissOnClickOutside
    val hasTitle = title.isNotBlank()

    Dialog(
        onDismissRequest = {
            if (dismissible) onDismiss()
        },
        properties = properties,
    ) {
        Surface(
            modifier = modifier
                .wrapContentWidth()
                .wrapContentHeight()
                .widthIn(min = DialogMinWidth, max = maxDialogWidth)
                .heightIn(min = DialogMinHeight, max = maxDialogHeight),
            shape = AlertDialogDefaults.shape,
            color = containerColor,
            contentColor = contentColor,
            border = AlertDialogDefaults.border(containerColor),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (hasTitle) {
                    Text(
                        text = title,
                        style = typography.titleLarge,
                        modifier = Modifier
                            .align(Alignment.Start)
                            .padding(
                                start = DialogHorizontalPadding,
                                end = DialogHorizontalPadding,
                                top = DialogTitleTopPadding,
                            )
                            .semantics { heading() },
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalFadingEdge(scrollState),
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(scrollState)
                            .padding(
                                start = DialogHorizontalPadding,
                                end = DialogHorizontalPadding,
                                top = if (hasTitle) DialogContentVerticalPadding else DialogTitleTopPadding,
                                bottom = DialogContentVerticalPadding,
                            )
                            .fillMaxWidth(),
                    ) {
                        content()
                    }
                }

                if (actions.isNotEmpty()) {
                    PeaceDialogActions(
                        actions = actions,
                        onDismiss = onDismiss,
                    )
                }
            }
        }
    }
}

@Composable
private fun PeaceDialogActions(
    actions: List<AlertDialogAction>,
    onDismiss: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(DialogActionsPadding),
        horizontalArrangement = Arrangement.spacedBy(DialogActionSpacing),
    ) {
        actions.forEach { action ->
            TextButton(
                modifier = Modifier.weight(1f),
                colors = action.buttonColors(),
                border = action.buttonBorder(),
                onClick = {
                    if (action.dismissOnClick) {
                        onDismiss()
                    }

                    action.onClick()
                },
            ) {
                Text(action.text)
            }
        }
    }
}


@Composable
fun MessageDialog(
    title: String,
    message: String?,
    confirmText: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        isOpen = true,
        onDismiss = onDismiss,
        title = title,
        actions = listOf(
            AlertDialogAction(
                text = confirmText,
                style = AlertDialogActionStyle.Primary,
            ),
        ),
    ) {
        if (!message.isNullOrBlank()) {
            Text(
                text = message,
                style = typography.bodyMedium,
            )
        }
    }
}

@Composable
fun WaitingDialog(
    isOpen: Boolean,
    title: String,
    text: String = "",
    onDismiss: () -> Unit = {},
    actions: List<AlertDialogAction> = emptyList(),
) {
    AlertDialog(
        isOpen = isOpen,
        onDismiss = onDismiss,
        title = title,
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
        actions = actions,
    ) {
        Row(
            modifier = Modifier.padding(vertical = WaitingContentVerticalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(WaitingContentSpacing),
        ) {
            PeaceCircularLoader()

            if (text.isNotEmpty()) {
                Text(
                    text = text,
                    style = typography.bodyMedium,
                )
            }
        }
    }
}

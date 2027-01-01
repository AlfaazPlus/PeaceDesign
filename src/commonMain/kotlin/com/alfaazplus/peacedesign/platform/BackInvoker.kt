package com.alfaazplus.peacedesign.platform

import androidx.compose.runtime.Composable

@Composable
expect fun rememberBackInvoker(): () -> Unit

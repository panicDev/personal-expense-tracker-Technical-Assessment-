package com.neurogine.expensetracker.ui

import androidx.compose.runtime.Composable

@Composable
expect fun BackPressHandler(enabled: Boolean, onBack: () -> Unit)

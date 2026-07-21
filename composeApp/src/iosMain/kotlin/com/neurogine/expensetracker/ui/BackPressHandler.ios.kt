package com.neurogine.expensetracker.ui

import androidx.compose.runtime.Composable

@Composable
actual fun BackPressHandler(enabled: Boolean, onBack: () -> Unit) {
    // iOS tidak punya system back button — navigasi dikelola oleh UI TopAppBar
}

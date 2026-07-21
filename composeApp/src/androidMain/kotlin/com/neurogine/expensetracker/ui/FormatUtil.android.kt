package com.neurogine.expensetracker.ui

actual fun Double.formatAmount(): String {
    return "$ " + String.format("%,.0f", this)
}

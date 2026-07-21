package com.neurogine.expensetracker.ui

import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter

actual fun Double.formatAmount(): String {
    val formatter = NSNumberFormatter()
    formatter.numberStyle = NSNumberFormatterCurrencyStyle
    formatter.currencyCode = "USD"
    formatter.maximumFractionDigits = 0u
    return formatter.stringFromNumber(NSNumber(double = this)) ?: "$ $this"
}

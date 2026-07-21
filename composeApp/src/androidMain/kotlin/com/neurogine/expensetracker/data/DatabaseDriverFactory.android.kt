package com.neurogine.expensetracker.data

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.neurogine.expensetracker.db.ExpenseDatabase

actual class DatabaseDriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver {
        return AndroidSqliteDriver(ExpenseDatabase.Schema, context, "expense.db")
    }
}

package com.neurogine.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.neurogine.expensetracker.data.DatabaseDriverFactory
import com.neurogine.expensetracker.data.SqlExpenseRepository
import com.neurogine.expensetracker.db.ExpenseDatabase
import com.neurogine.expensetracker.ui.App
import com.neurogine.expensetracker.ui.ExpenseViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val driver = DatabaseDriverFactory(this).createDriver()
        val database = ExpenseDatabase(driver)
        val repository = SqlExpenseRepository(database)
        val viewModel = ExpenseViewModel(repository)

        setContent {
            App(viewModel = viewModel, onExitRequest = { finish() })
        }
    }
}

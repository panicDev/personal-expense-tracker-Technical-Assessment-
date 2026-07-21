package com.neurogine.expensetracker.data

import com.neurogine.expensetracker.domain.Expense

interface ExpenseRepository {
    suspend fun getAllExpenses(): List<Expense>
    suspend fun getExpenseById(id: Long): Expense?
    suspend fun addExpense(title: String, amount: Double, date: String, category: String)
    suspend fun deleteExpense(id: Long)
    suspend fun getTotalExpenses(): Double
}

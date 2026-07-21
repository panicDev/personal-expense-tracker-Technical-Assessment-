package com.neurogine.expensetracker.data

import com.neurogine.expensetracker.domain.Expense

class FakeExpenseRepository : ExpenseRepository {
    private val expenses = mutableListOf<Expense>()
    private var nextId = 1L

    // For testing error paths — throw once then reset
    var getAllExpensesError: String? = null
    var addExpenseError: String? = null
    var deleteExpenseError: String? = null
    var getTotalExpensesError: String? = null

    override suspend fun getAllExpenses(): List<Expense> {
        getAllExpensesError?.let { error ->
            getAllExpensesError = null
            throw RuntimeException(error)
        }
        return expenses.toList()
    }

    override suspend fun addExpense(
        title: String,
        amount: Double,
        date: String,
        category: String
    ) {
        addExpenseError?.let { error ->
            addExpenseError = null
            throw RuntimeException(error)
        }
        expenses.add(
            Expense(
                id = nextId++,
                title = title,
                amount = amount,
                date = date,
                category = category,
                createdAt = "2025-01-01T00:00:00Z"
            )
        )
    }

    override suspend fun deleteExpense(id: Long) {
        deleteExpenseError?.let { error ->
            deleteExpenseError = null
            throw RuntimeException(error)
        }
        expenses.removeAll { it.id == id }
    }

    override suspend fun getTotalExpenses(): Double {
        getTotalExpensesError?.let { error ->
            getTotalExpensesError = null
            throw RuntimeException(error)
        }
        return expenses.sumOf { it.amount }
    }

    override suspend fun getExpenseById(id: Long): Expense? =
        expenses.firstOrNull { it.id == id }
}

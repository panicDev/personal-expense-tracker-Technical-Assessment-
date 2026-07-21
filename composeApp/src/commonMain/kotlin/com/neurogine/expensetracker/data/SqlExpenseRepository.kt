package com.neurogine.expensetracker.data

import com.neurogine.expensetracker.db.ExpenseDatabase
import com.neurogine.expensetracker.domain.Expense
import kotlinx.datetime.Clock

class SqlExpenseRepository(private val db: ExpenseDatabase) : ExpenseRepository {

    override suspend fun getAllExpenses(): List<Expense> =
        db.expenseQueries.selectAll().executeAsList().map { entity ->
            Expense(
                id = entity.id,
                title = entity.title,
                amount = entity.amount,
                date = entity.date,
                category = entity.category,
                createdAt = entity.createdAt
            )
        }

    override suspend fun addExpense(
        title: String,
        amount: Double,
        date: String,
        category: String
    ) = db.expenseQueries.insert(
        title = title,
        amount = amount,
        date = date,
        category = category,
        createdAt = Clock.System.now().toString()
    )

    override suspend fun deleteExpense(id: Long) =
        db.expenseQueries.deleteById(id)

    override suspend fun getTotalExpenses(): Double =
        db.expenseQueries.getTotal().executeAsOne()

    override suspend fun getExpenseById(id: Long): Expense? =
        db.expenseQueries.selectById(id).executeAsOneOrNull()?.let { entity ->
            Expense(
                id = entity.id,
                title = entity.title,
                amount = entity.amount,
                date = entity.date,
                category = entity.category,
                createdAt = entity.createdAt
            )
        }
}

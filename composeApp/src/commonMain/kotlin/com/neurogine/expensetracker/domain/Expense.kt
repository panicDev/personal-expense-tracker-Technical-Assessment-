package com.neurogine.expensetracker.domain

data class Expense(
    val id: Long,
    val title: String,
    val amount: Double,
    val date: String,
    val category: String,
    val createdAt: String
)

val EXPENSE_CATEGORIES = listOf("Food", "Transport", "Shopping", "Bills", "Entertainment", "Health", "Education", "Other")

data class AddExpenseRequest(
    val title: String,
    val amount: String,
    val date: String,
    val category: String
) {
    fun validate(): ValidationResult {
        if (title.isBlank()) return ValidationResult("Title is required", "title")
        if (title.length > 100) return ValidationResult("Title must be under 100 characters", "title")
        if (amount.isBlank()) return ValidationResult("Amount is required", "amount")
        val amountValue = amount.toDoubleOrNull()
        if (amountValue == null || amountValue <= 0) return ValidationResult("Amount must be a positive number", "amount")
        if (date.isBlank()) return ValidationResult("Date is required", "date")
        return ValidationResult()
    }
}

data class ValidationResult(
    val errorMessage: String? = null,
    val fieldError: String? = null
) {
    val isValid get() = errorMessage == null
}

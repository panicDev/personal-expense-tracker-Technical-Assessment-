package com.neurogine.expensetracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neurogine.expensetracker.data.ExpenseRepository
import com.neurogine.expensetracker.domain.AddExpenseRequest
import com.neurogine.expensetracker.domain.Expense
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

data class ExpenseListUiState(
    val expenses: List<Expense> = emptyList(),
    val allExpenses: List<Expense> = emptyList(),
    val totalAmount: Double = 0.0,
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val showSwipeHint: Boolean = false
)

data class AddExpenseUiState(
    val title: String = "",
    val amount: String = "",
    val date: String = "",
    val category: String = "Other",
    val error: String? = null,
    val fieldError: String? = null,
    val isSuccess: Boolean = false
)

class ExpenseViewModel(private val repository: ExpenseRepository) : ViewModel() {

    private val _listState = MutableStateFlow(ExpenseListUiState())
    val listState: StateFlow<ExpenseListUiState> = _listState.asStateFlow()

    private val _addState = MutableStateFlow(AddExpenseUiState())
    val addState: StateFlow<AddExpenseUiState> = _addState.asStateFlow()

    init {
        loadExpenses()
    }

    private var hintDismissed = false

    fun loadExpenses() {
        viewModelScope.launch {
            _listState.value = _listState.value.copy(isLoading = true, error = null)
            try {
                val expenses = repository.getAllExpenses()
                val total = repository.getTotalExpenses()
                _listState.value = _listState.value.copy(
                    allExpenses = expenses,
                    expenses = applyFilters(expenses, _listState.value),
                    totalAmount = total,
                    isLoading = false,
                    showSwipeHint = expenses.isNotEmpty() && !hintDismissed
                )
            } catch (e: Exception) {
                _listState.value = _listState.value.copy(
                    isLoading = false,
                    error = "Failed to load expenses: ${e.message}"
                )
            }
        }
    }

    fun updateSearchQuery(query: String) {
        val state = _listState.value.copy(searchQuery = query)
        _listState.value = state.copy(expenses = applyFilters(state.allExpenses, state))
    }

    fun updateCategoryFilter(category: String?) {
        val state = _listState.value.copy(selectedCategory = category)
        _listState.value = state.copy(expenses = applyFilters(state.allExpenses, state))
    }

    private fun applyFilters(source: List<Expense>, state: ExpenseListUiState): List<Expense> {
        // TODO: debounce search for large lists
        return source.filter { expense ->
            val matchesQuery = state.searchQuery.isBlank() ||
                expense.title.contains(state.searchQuery, ignoreCase = true)
            val matchesCategory = state.selectedCategory == null ||
                expense.category == state.selectedCategory
            matchesQuery && matchesCategory
        }
    }

    fun updateTitle(value: String) {
        _addState.value = _addState.value.copy(title = value, error = null, fieldError = null)
    }

    fun updateAmount(value: String) {
        _addState.value = _addState.value.copy(amount = value, error = null, fieldError = null)
    }

    fun updateDate(value: String) {
        _addState.value = _addState.value.copy(date = value, error = null, fieldError = null)
    }

    fun updateCategory(value: String) {
        _addState.value = _addState.value.copy(category = value, error = null, fieldError = null)
    }

    fun submitExpense() {
        val state = _addState.value
        val request = AddExpenseRequest(
            title = state.title,
            amount = state.amount,
            date = state.date,
            category = state.category
        )
        val validation = request.validate()
        if (!validation.isValid) {
            _addState.value = state.copy(
                error = validation.errorMessage,
                fieldError = validation.fieldError
            )
            return
        }

        viewModelScope.launch {
            try {
                repository.addExpense(
                    title = state.title.trim(),
                    amount = state.amount.toDouble(),
                    date = state.date,
                    category = state.category
                )
                _addState.value = AddExpenseUiState(
                    date = state.date,
                    isSuccess = true
                )
                loadExpenses()
            } catch (e: Exception) {
                _addState.value = state.copy(error = "Failed to add expense: ${e.message}")
            }
        }
    }

    fun resetAddState() {
        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val defaultDate = "${today.year}-${today.monthNumber.toString().padStart(2, '0')}-${today.dayOfMonth.toString().padStart(2, '0')}"
        _addState.value = AddExpenseUiState(date = defaultDate)
    }

    fun deleteExpense(id: Long) {
        viewModelScope.launch {
            try {
                repository.deleteExpense(id)
                hintDismissed = true
                loadExpenses()
            } catch (e: Exception) {
                _listState.value = _listState.value.copy(error = "Failed to delete: ${e.message}")
            }
        }
    }

    fun clearError() {
        _listState.value = _listState.value.copy(error = null)
    }

    fun dismissSwipeHint() {
        hintDismissed = true
        _listState.value = _listState.value.copy(showSwipeHint = false)
    }
}

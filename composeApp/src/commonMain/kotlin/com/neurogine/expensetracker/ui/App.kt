package com.neurogine.expensetracker.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock

sealed class Screen {
    data object ExpenseList : Screen()
    data object AddExpense : Screen()
    data class ExpenseDetail(val expenseId: Long) : Screen()
}

@Composable
fun App(
    viewModel: ExpenseViewModel,
    onExitRequest: () -> Unit = {}
) {
    val listState by viewModel.listState.collectAsStateWithLifecycle()
    val addState by viewModel.addState.collectAsStateWithLifecycle()
    var currentScreen by remember { mutableStateOf<Screen>(Screen.ExpenseList) }

    var lastBackPressMs by remember { mutableStateOf(0L) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    ExpenseTrackerTheme {
        Box {
            when (val screen = currentScreen) {
                is Screen.ExpenseList -> {
                    BackPressHandler(enabled = true) {
                        val now = Clock.System.now().toEpochMilliseconds()
                        if (now - lastBackPressMs < 2000L) {
                            onExitRequest()
                        } else {
                            lastBackPressMs = now
                            scope.launch {
                                snackbarHostState.showSnackbar("Press back again to exit")
                            }
                        }
                    }
                    ExpenseListScreen(
                        state = listState,
                        onAddClick = {
                            viewModel.resetAddState()
                            currentScreen = Screen.AddExpense
                        },
                        onExpenseClick = { expenseId ->
                            currentScreen = Screen.ExpenseDetail(expenseId)
                        },
                        onDeleteExpense = { viewModel.deleteExpense(it) },
                        onRefresh = { viewModel.loadExpenses() },
                        onClearError = { viewModel.clearError() },
                        onDismissSwipeHint = { viewModel.dismissSwipeHint() },
                        onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                        onCategoryFilterChange = { viewModel.updateCategoryFilter(it) }
                    )
                }
                is Screen.AddExpense -> {
                    BackPressHandler(enabled = true) {
                        currentScreen = Screen.ExpenseList
                    }
                    AddExpenseScreen(
                        state = addState,
                        onTitleChange = { viewModel.updateTitle(it) },
                        onAmountChange = { viewModel.updateAmount(it) },
                        onDateChange = { viewModel.updateDate(it) },
                        onCategoryChange = { viewModel.updateCategory(it) },
                        onSubmit = { viewModel.submitExpense() },
                        onBack = { currentScreen = Screen.ExpenseList }
                    )
                }
                is Screen.ExpenseDetail -> {
                    val expense = listState.allExpenses.firstOrNull { it.id == screen.expenseId }
                    if (expense != null) {
                        BackPressHandler(enabled = true) {
                            currentScreen = Screen.ExpenseList
                        }
                        ExpenseDetailScreen(
                            expense = expense,
                            onBack = { currentScreen = Screen.ExpenseList },
                            onDelete = {
                                viewModel.deleteExpense(expense.id)
                                currentScreen = Screen.ExpenseList
                            }
                        )
                    } else {
                        currentScreen = Screen.ExpenseList
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

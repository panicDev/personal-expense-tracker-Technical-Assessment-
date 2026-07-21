package com.neurogine.expensetracker

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.window.ComposeUIViewController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neurogine.expensetracker.data.DatabaseDriverFactory
import com.neurogine.expensetracker.data.SqlExpenseRepository
import com.neurogine.expensetracker.db.ExpenseDatabase
import com.neurogine.expensetracker.ui.AddExpenseScreen
import com.neurogine.expensetracker.ui.ExpenseDetailScreen
import com.neurogine.expensetracker.ui.ExpenseListScreen
import com.neurogine.expensetracker.ui.ExpenseTrackerTheme
import com.neurogine.expensetracker.ui.ExpenseViewModel
import platform.UIKit.UINavigationController
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    val driver = DatabaseDriverFactory().createDriver()
    val database = ExpenseDatabase(driver)
    val repository = SqlExpenseRepository(database)
    val viewModel = ExpenseViewModel(repository)

    var navController: UINavigationController? = null

    // ── Add Expense screen ──────────────────────────────────

    fun makeAddViewController(): UIViewController = ComposeUIViewController {
        val addState by viewModel.addState.collectAsStateWithLifecycle()

        LaunchedEffect(addState.isSuccess) {
            if (addState.isSuccess) {
                navController?.popViewControllerAnimated(true)
            }
        }

        ExpenseTrackerTheme {
            AddExpenseScreen(
                state = addState,
                onTitleChange = { viewModel.updateTitle(it) },
                onAmountChange = { viewModel.updateAmount(it) },
                onDateChange = { viewModel.updateDate(it) },
                onCategoryChange = { viewModel.updateCategory(it) },
                onSubmit = { viewModel.submitExpense() },
                onBack = { navController?.popViewControllerAnimated(true) }
            )
        }
    }

    // ── Detail screen ────────────────────────────────────

    fun makeDetailViewController(expenseId: Long): UIViewController {
        val expense = viewModel.listState.value.allExpenses.firstOrNull { it.id == expenseId }
            ?: return listVC
        return ComposeUIViewController {
            ExpenseTrackerTheme {
                ExpenseDetailScreen(
                    expense = expense,
                    onBack = { navController?.popViewControllerAnimated(true) },
                    onDelete = {
                        viewModel.deleteExpense(expenseId)
                        navController?.popViewControllerAnimated(true)
                    }
                )
            }
        }
    }

    // ── List screen (root) ──────────────────────────────────

    val listVC = ComposeUIViewController {
        val listState by viewModel.listState.collectAsStateWithLifecycle()

        ExpenseTrackerTheme {
            ExpenseListScreen(
                state = listState,
                onAddClick = {
                    viewModel.resetAddState()
                    navController?.pushViewController(makeAddViewController(), true)
                },
                onExpenseClick = { expenseId ->
                    navController?.pushViewController(makeDetailViewController(expenseId), true)
                },
                onDeleteExpense = { viewModel.deleteExpense(it) },
                onRefresh = { viewModel.loadExpenses() },
                onClearError = { viewModel.clearError() },
                onDismissSwipeHint = { viewModel.dismissSwipeHint() },
                onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                onCategoryFilterChange = { viewModel.updateCategoryFilter(it) }
            )
        }
    }

    navController = UINavigationController(rootViewController = listVC)
    navController.setNavigationBarHidden(true)
    return navController
}

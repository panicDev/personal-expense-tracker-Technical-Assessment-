package com.neurogine.expensetracker.ui

import com.neurogine.expensetracker.data.FakeExpenseRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModelTest {

    private val fakeRepo = FakeExpenseRepository()
    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // Creates ViewModel and drains pending init coroutines
    private suspend fun TestScope.createViewModelAndWait() = ExpenseViewModel(fakeRepo).also {
        advanceUntilIdle()
    }

    private fun createViewModel() = ExpenseViewModel(fakeRepo)

    // ── loadExpenses ──────────────────────────────────────────

    @Test
    fun `loadExpenses sets list and total from repository`() = runTest {
        fakeRepo.addExpense("Lunch", 50000.0, "2025-01-15", "Food")
        fakeRepo.addExpense("Bus", 3500.0, "2025-01-16", "Transport")

        val vm = createViewModelAndWait()

        val state = vm.listState.value
        assertEquals(2, state.expenses.size)
        assertEquals(53500.0, state.totalAmount)
        assertFalse(state.isLoading)
        assertNull(state.error)
    }

    @Test
    fun `loadExpenses shows error when repository fails`() = runTest {
        fakeRepo.getAllExpensesError = "DB connection lost"

        val vm = createViewModelAndWait()

        val state = vm.listState.value
        assertNotNull(state.error)
        assertTrue(state.error!!.contains("DB connection lost"))
        assertFalse(state.isLoading)
    }

    // ── submitExpense (validation) ────────────────────────────

    @Test
    fun `submitExpense rejects blank title`() = runTest {
        val vm = createViewModel()
        vm.updateTitle("")
        vm.updateAmount("50000")
        vm.updateDate("2025-01-15")
        vm.submitExpense()

        assertNotNull(vm.addState.value.error)
        assertFalse(vm.addState.value.isSuccess)
    }

    @Test
    fun `submitExpense rejects non-positive amount`() = runTest {
        val vm = createViewModel()
        vm.updateTitle("Lunch")
        vm.updateAmount("0")
        vm.updateDate("2025-01-15")
        vm.submitExpense()

        assertNotNull(vm.addState.value.error)
        assertFalse(vm.addState.value.isSuccess)
    }

    @Test
    fun `submitExpense succeeds with valid data`() = runTest {
        val vm = createViewModel()
        advanceUntilIdle() // drain init
        vm.updateTitle("Lunch")
        vm.updateAmount("50000")
        vm.updateDate("2025-01-15")
        vm.updateCategory("Food")
        vm.submitExpense()
        advanceUntilIdle() // drain submit coroutine

        assertNull(vm.addState.value.error)
        assertTrue(vm.addState.value.isSuccess)
    }

    @Test
    fun `submitExpense shows error when repository fails`() = runTest {
        val vm = createViewModel()
        advanceUntilIdle() // drain init
        vm.updateTitle("Lunch")
        vm.updateAmount("50000")
        vm.updateDate("2025-01-15")
        fakeRepo.addExpenseError = "disk full"
        vm.submitExpense()
        advanceUntilIdle() // drain submit coroutine

        val state = vm.addState.value
        assertNotNull(state.error)
        assertTrue(state.error!!.contains("disk full"))
        assertFalse(state.isSuccess)
    }

    @Test
    fun `submitExpense clears error on re-typing`() = runTest {
        val vm = createViewModel()
        vm.submitExpense() // blank form → validation error
        assertNotNull(vm.addState.value.error)

        vm.updateTitle("Coffee")
        assertNull(vm.addState.value.error)
    }

    // ── deleteExpense ─────────────────────────────────────────

    @Test
    fun `deleteExpense removes item and refreshes list`() = runTest {
        fakeRepo.addExpense("Lunch", 50000.0, "2025-01-15", "Food")
        val expenses = fakeRepo.getAllExpenses()
        val id = expenses.first().id

        val vm = createViewModelAndWait()
        assertEquals(1, vm.listState.value.expenses.size)

        vm.deleteExpense(id)
        advanceUntilIdle() // drain delete coroutine
        assertEquals(0, vm.listState.value.expenses.size)
    }

    @Test
    fun `deleteExpense shows error when repository fails`() = runTest {
        val vm = createViewModelAndWait()
        fakeRepo.deleteExpenseError = "delete failed"

        vm.deleteExpense(99L)
        advanceUntilIdle()

        assertNotNull(vm.listState.value.error)
        assertTrue(vm.listState.value.error!!.contains("delete failed"))
    }

    // ── update fields ─────────────────────────────────────────

    @Test
    fun `updateTitle changes state and clears error`() {
        val vm = createViewModel()
        vm.updateTitle("Coffee")
        assertEquals("Coffee", vm.addState.value.title)
    }

    @Test
    fun `updateAmount changes state`() {
        val vm = createViewModel()
        vm.updateAmount("75000")
        assertEquals("75000", vm.addState.value.amount)
    }

    @Test
    fun `updateDate changes state`() {
        val vm = createViewModel()
        vm.updateDate("2025-03-10")
        assertEquals("2025-03-10", vm.addState.value.date)
    }

    @Test
    fun `updateCategory changes state`() {
        val vm = createViewModel()
        vm.updateCategory("Transport")
        assertEquals("Transport", vm.addState.value.category)
    }

    // ── resetAddState ─────────────────────────────────────────

    @Test
    fun `resetAddState clears form and defaults date to today`() {
        val vm = createViewModel()
        vm.updateTitle("Something")
        vm.updateAmount("999")
        vm.updateCategory("Bills")

        vm.resetAddState()

        val state = vm.addState.value
        assertEquals("", state.title)
        assertEquals("", state.amount)
        assertTrue(state.date.isNotBlank())
        assertEquals("Other", state.category)
        assertNull(state.error)
        assertFalse(state.isSuccess)
    }

    // ── clearError ────────────────────────────────────────────

    @Test
    fun `clearError clears list error`() = runTest {
        fakeRepo.getAllExpensesError = "fail"

        val vm = createViewModelAndWait()

        assertNotNull(vm.listState.value.error)

        vm.clearError()
        assertNull(vm.listState.value.error)
    }

    // ── search / filter ───────────────────────────────────────

    @Test
    fun `search filters expenses by title case-insensitive`() = runTest {
        fakeRepo.addExpense("Lunch", 50000.0, "2025-01-15", "Food")
        fakeRepo.addExpense("Bus fare", 3500.0, "2025-01-16", "Transport")

        val vm = createViewModelAndWait()
        vm.updateSearchQuery("lunch")

        val state = vm.listState.value
        assertEquals(1, state.expenses.size)
        assertEquals("Lunch", state.expenses.first().title)
    }

    @Test
    fun `category filter narrows list`() = runTest {
        fakeRepo.addExpense("Lunch", 50000.0, "2025-01-15", "Food")
        fakeRepo.addExpense("Bus", 3500.0, "2025-01-16", "Transport")

        val vm = createViewModelAndWait()
        vm.updateCategoryFilter("Transport")

        val state = vm.listState.value
        assertEquals(1, state.expenses.size)
        assertEquals("Bus", state.expenses.first().title)
    }

    @Test
    fun `search and category filter combine`() = runTest {
        fakeRepo.addExpense("Lunch at cafe", 50000.0, "2025-01-15", "Food")
        fakeRepo.addExpense("Dinner", 75000.0, "2025-01-15", "Food")
        fakeRepo.addExpense("Bus fare", 3500.0, "2025-01-16", "Transport")

        val vm = createViewModelAndWait()
        vm.updateCategoryFilter("Food")
        vm.updateSearchQuery("cafe")

        val state = vm.listState.value
        assertEquals(1, state.expenses.size)
        assertEquals("Lunch at cafe", state.expenses.first().title)
    }

    @Test
    fun `clearing search restores full list`() = runTest {
        fakeRepo.addExpense("Lunch", 50000.0, "2025-01-15", "Food")
        fakeRepo.addExpense("Bus", 3500.0, "2025-01-16", "Transport")

        val vm = createViewModelAndWait()
        vm.updateSearchQuery("lunch")
        assertEquals(1, vm.listState.value.expenses.size)

        vm.updateSearchQuery("")
        assertEquals(2, vm.listState.value.expenses.size)
    }

    @Test
    fun `resetting category shows all`() = runTest {
        fakeRepo.addExpense("Lunch", 50000.0, "2025-01-15", "Food")
        fakeRepo.addExpense("Bus", 3500.0, "2025-01-16", "Transport")

        val vm = createViewModelAndWait()
        vm.updateCategoryFilter("Food")
        assertEquals(1, vm.listState.value.expenses.size)

        vm.updateCategoryFilter(null)
        assertEquals(2, vm.listState.value.expenses.size)
    }
}

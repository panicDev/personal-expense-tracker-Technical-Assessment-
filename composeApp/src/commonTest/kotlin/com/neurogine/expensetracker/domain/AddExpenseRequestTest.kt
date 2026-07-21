package com.neurogine.expensetracker.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AddExpenseRequestTest {

    @Test
    fun `valid request passes validation`() {
        val request = AddExpenseRequest(
            title = "Lunch",
            amount = "50000",
            date = "2025-01-15",
            category = "Food"
        )
        val result = request.validate()
        assertTrue(result.isValid)
        assertEquals(null, result.errorMessage)
    }

    @Test
    fun `blank title fails validation`() {
        val result = AddExpenseRequest("", "50000", "2025-01-15", "Food").validate()
        assertFalse(result.isValid)
        assertEquals("Title is required", result.errorMessage)
    }

    @Test
    fun `whitespace-only title fails validation`() {
        val result = AddExpenseRequest("   ", "50000", "2025-01-15", "Food").validate()
        assertFalse(result.isValid)
        assertEquals("Title is required", result.errorMessage)
    }

    @Test
    fun `blank amount fails validation`() {
        val result = AddExpenseRequest("Lunch", "", "2025-01-15", "Food").validate()
        assertFalse(result.isValid)
        assertEquals("Amount is required", result.errorMessage)
    }

    @Test
    fun `non-numeric amount fails validation`() {
        val result = AddExpenseRequest("Lunch", "abc", "2025-01-15", "Food").validate()
        assertFalse(result.isValid)
        assertEquals("Amount must be a positive number", result.errorMessage)
    }

    @Test
    fun `zero amount fails validation`() {
        val result = AddExpenseRequest("Lunch", "0", "2025-01-15", "Food").validate()
        assertFalse(result.isValid)
    }

    @Test
    fun `negative amount fails validation`() {
        val result = AddExpenseRequest("Lunch", "-100", "2025-01-15", "Food").validate()
        assertFalse(result.isValid)
    }

    @Test
    fun `blank date fails validation`() {
        val result = AddExpenseRequest("Lunch", "50000", "", "Food").validate()
        assertFalse(result.isValid)
        assertEquals("Date is required", result.errorMessage)
    }

    @Test
    fun `title over 100 chars fails validation`() {
        val longTitle = "a".repeat(101)
        val result = AddExpenseRequest(longTitle, "50000", "2025-01-15", "Food").validate()
        assertFalse(result.isValid)
        assertEquals("Title must be under 100 characters", result.errorMessage)
    }
}

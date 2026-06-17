package com.smartexpense.utils

import com.smartexpense.domain.model.ExpenseCategory
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CategoryClassifierTest {

    private lateinit var classifier: CategoryClassifier

    @Before
    fun setUp() {
        classifier = CategoryClassifier()
    }

    @Test
    fun `uber maps to transport`() {
        assertEquals(ExpenseCategory.TRANSPORT, classifier.classify("Uber India"))
    }

    @Test
    fun `swiggy maps to food`() {
        assertEquals(ExpenseCategory.FOOD, classifier.classify("Swiggy"))
    }

    @Test
    fun `amazon maps to shopping`() {
        assertEquals(ExpenseCategory.SHOPPING, classifier.classify("AMAZON.IN"))
    }

    @Test
    fun `apollo pharmacy maps to health`() {
        assertEquals(ExpenseCategory.HEALTH, classifier.classify("Apollo Pharmacy"))
    }

    @Test
    fun `unknown merchant maps to other`() {
        assertEquals(ExpenseCategory.OTHER, classifier.classify("Local Kirana Store"))
    }

    @Test
    fun `blank merchant maps to other`() {
        assertEquals(ExpenseCategory.OTHER, classifier.classify("   "))
    }
}

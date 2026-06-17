package com.smartexpense.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class OcrParserTest {

    private lateinit var parser: OcrParser

    @Before
    fun setUp() {
        parser = OcrParser()
    }

    @Test
    fun `extracts total amount from keyword line`() {
        val text = """
            Swiggy
            Item 1   120.00
            Item 2   79.00
            Total: 199.00
        """.trimIndent()
        val result = parser.parse(text)
        assertEquals(199.0, result.amount!!, 0.001)
    }

    @Test
    fun `picks largest amount when total keyword present`() {
        val text = "Subtotal 450.00\nGrand Total 530.00"
        val result = parser.parse(text)
        assertEquals(530.0, result.amount!!, 0.001)
    }

    @Test
    fun `extracts merchant from first text line`() {
        val text = "Dominos Pizza\nOrder 1234\nTotal 560.00"
        val result = parser.parse(text)
        assertEquals("Dominos Pizza", result.merchant)
    }

    @Test
    fun `parses date in dd-MM-yyyy format`() {
        val text = "Store\n15/06/2026\nTotal 99.00"
        val result = parser.parse(text)
        assertNotNull(result.date)
    }

    @Test
    fun `blank text returns empty receipt`() {
        val result = parser.parse("")
        assertNull(result.amount)
        assertNull(result.merchant)
        assertTrue(result.rawText.isEmpty())
    }
}

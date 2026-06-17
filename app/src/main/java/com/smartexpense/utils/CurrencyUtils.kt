package com.smartexpense.utils

import java.text.NumberFormat
import java.util.Locale

/**
 * Formats amounts using the Indian Rupee locale by default.
 */
object CurrencyUtils {

    private val formatter: NumberFormat =
        NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    fun format(amount: Double): String = formatter.format(amount)
}

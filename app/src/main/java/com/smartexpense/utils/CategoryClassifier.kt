package com.smartexpense.utils

import com.smartexpense.domain.model.ExpenseCategory
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Rule-based auto-categorization. Maps known merchant keywords to a category,
 * falling back to [ExpenseCategory.OTHER] when nothing matches.
 */
@Singleton
class CategoryClassifier @Inject constructor() {

    private val rules: Map<ExpenseCategory, List<String>> = mapOf(
        ExpenseCategory.TRANSPORT to listOf("uber", "ola", "rapido", "metro", "irctc", "redbus"),
        ExpenseCategory.FOOD to listOf("swiggy", "zomato", "mcdonalds", "dominos", "kfc", "starbucks", "cafe"),
        ExpenseCategory.SHOPPING to listOf("amazon", "flipkart", "myntra", "ajio", "nykaa"),
        ExpenseCategory.HEALTH to listOf("apollo", "pharmacy", "medplus", "1mg", "hospital", "clinic"),
        ExpenseCategory.GROCERIES to listOf("bigbasket", "blinkit", "zepto", "dmart", "grofers"),
        ExpenseCategory.ENTERTAINMENT to listOf("netflix", "spotify", "pvr", "inox", "bookmyshow", "hotstar"),
        ExpenseCategory.BILLS to listOf("electricity", "jio", "airtel", "vodafone", "broadband", "gas")
    )

    fun classify(merchant: String): ExpenseCategory {
        val normalized = merchant.lowercase().trim()
        if (normalized.isEmpty()) return ExpenseCategory.OTHER
        for ((category, keywords) in rules) {
            if (keywords.any { normalized.contains(it) }) return category
        }
        return ExpenseCategory.OTHER
    }
}

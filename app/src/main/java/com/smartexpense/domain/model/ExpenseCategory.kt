package com.smartexpense.domain.model

/**
 * The fixed set of categories an expense can belong to.
 * [label] is the user-facing name, [emoji] is used as a lightweight icon in the UI.
 */
enum class ExpenseCategory(val label: String, val emoji: String) {
    FOOD("Food", "🍔"),
    TRANSPORT("Transport", "🚕"),
    SHOPPING("Shopping", "🛍️"),
    HEALTH("Health", "💊"),
    ENTERTAINMENT("Entertainment", "🎬"),
    BILLS("Bills", "🧾"),
    GROCERIES("Groceries", "🛒"),
    OTHER("Other", "📦");

    companion object {
        fun fromLabel(label: String): ExpenseCategory =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: OTHER
    }
}

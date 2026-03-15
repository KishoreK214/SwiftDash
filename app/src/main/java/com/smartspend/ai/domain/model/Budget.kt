package com.smartspend.ai.domain.model

data class Budget(
    val id: String = "",
    val category: ExpenseCategory = ExpenseCategory.OTHER,
    val limit: Double = 0.0,
    val spent: Double = 0.0
) {
    val remaining: Double get() = limit - spent
    val percentage: Float get() = if (limit > 0) (spent / limit).toFloat() else 0f
    val isOverBudget: Boolean get() = spent > limit
}

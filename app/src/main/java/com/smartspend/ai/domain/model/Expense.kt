package com.smartspend.ai.domain.model

import java.util.Date

enum class ExpenseCategory {
    FOOD, TRANSPORT, SHOPPING, ENTERTAINMENT, HEALTH, EDUCATION,
    UTILITIES, HOUSING, TRAVEL, PERSONAL, BUSINESS, SAVINGS, OTHER
}

enum class PaymentMethod { CASH, UPI, CARD, NET_BANKING, OTHER }

data class Expense(
    val id: String = "",
    val title: String = "",
    val amount: Double = 0.0,
    val category: ExpenseCategory = ExpenseCategory.OTHER,
    val paymentMethod: PaymentMethod = PaymentMethod.UPI,
    val date: Date = Date(),
    val note: String = "",
    val isAutoDetected: Boolean = false,
    val merchant: String = ""
)

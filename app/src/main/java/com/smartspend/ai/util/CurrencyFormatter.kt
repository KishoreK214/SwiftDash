package com.smartspend.ai.util

import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {
    fun format(amount: Double): String {
        return when {
            amount >= 10_00_000 -> "₹${String.format("%.1f", amount / 10_00_000)}L"
            amount >= 1_000 -> "₹${String.format("%.1f", amount / 1_000)}K"
            else -> "₹${String.format("%.0f", amount)}"
        }
    }
    fun formatFull(amount: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
        return "₹${formatter.format(amount)}"
    }
}

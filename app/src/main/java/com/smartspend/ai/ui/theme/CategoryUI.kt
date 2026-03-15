package com.smartspend.ai.ui.theme

import androidx.compose.ui.graphics.Color
import com.smartspend.ai.domain.model.ExpenseCategory

data class CategoryStyle(
    val emoji: String,
    val color: Color
)

fun ExpenseCategory.getStyle(): CategoryStyle {
    return when (this) {
        ExpenseCategory.FOOD -> CategoryStyle("🍔", Color(0xFFFF9800))
        ExpenseCategory.TRANSPORT -> CategoryStyle("🚗", Color(0xFF2196F3))
        ExpenseCategory.SHOPPING -> CategoryStyle("🛍", Color(0xFFE91E63))
        ExpenseCategory.ENTERTAINMENT -> CategoryStyle("🎬", Color(0xFF9C27B0))
        ExpenseCategory.HEALTH -> CategoryStyle("🏥", Color(0xFFF44336))
        ExpenseCategory.EDUCATION -> CategoryStyle("📚", Color(0xFF3F51B5))
        ExpenseCategory.UTILITIES -> CategoryStyle("⚡", Color(0xFF00BCD4))
        ExpenseCategory.HOUSING -> CategoryStyle("🏠", Color(0xFF795548))
        ExpenseCategory.TRAVEL -> CategoryStyle("✈️", Color(0xFF009688))
        ExpenseCategory.PERSONAL -> CategoryStyle("👤", Color(0xFF673AB7))
        ExpenseCategory.BUSINESS -> CategoryStyle("💼", Color(0xFF607D8B))
        ExpenseCategory.SAVINGS -> CategoryStyle("💰", Color(0xFF4CAF50))
        ExpenseCategory.OTHER -> CategoryStyle("📦", Color(0xFF9E9E9E))
    }
}

package com.smartspend.ai.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val title: String,
    val amount: Double,
    val category: String,
    val paymentMethod: String,
    val date: Long,
    val note: String,
    val isAutoDetected: Boolean,
    val merchant: String
)

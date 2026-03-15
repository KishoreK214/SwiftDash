package com.smartspend.ai.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ExpenseEntity::class, BudgetEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SmartSpendDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun budgetDao(): BudgetDao
}

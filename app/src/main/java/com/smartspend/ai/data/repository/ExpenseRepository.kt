package com.smartspend.ai.data.repository

import com.smartspend.ai.data.local.ExpenseDao
import com.smartspend.ai.data.local.ExpenseEntity
import com.smartspend.ai.domain.model.Expense
import com.smartspend.ai.domain.model.ExpenseCategory
import com.smartspend.ai.domain.model.PaymentMethod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepository @Inject constructor(private val dao: ExpenseDao) {

    fun getAllExpenses(): Flow<List<Expense>> = dao.getAllExpenses().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun addExpense(expense: Expense) = dao.insertExpense(expense.toEntity())
    suspend fun deleteExpense(expense: Expense) = dao.deleteExpense(expense.toEntity())
    suspend fun getTotalSince(date: Date): Double = dao.getTotalSince(date.time) ?: 0.0

    private fun ExpenseEntity.toDomain() = Expense(
        id = id, title = title, amount = amount,
        category = runCatching { ExpenseCategory.valueOf(category) }.getOrDefault(ExpenseCategory.OTHER),
        paymentMethod = runCatching { PaymentMethod.valueOf(paymentMethod) }.getOrDefault(PaymentMethod.UPI),
        date = Date(date), note = note, isAutoDetected = isAutoDetected, merchant = merchant
    )

    private fun Expense.toEntity() = ExpenseEntity(
        id = id.ifEmpty { System.currentTimeMillis().toString() },
        title = title, amount = amount, category = category.name,
        paymentMethod = paymentMethod.name, date = date.time,
        note = note, isAutoDetected = isAutoDetected, merchant = merchant
    )
}

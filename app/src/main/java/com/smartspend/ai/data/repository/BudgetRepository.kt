package com.smartspend.ai.data.repository

import com.smartspend.ai.data.local.BudgetDao
import com.smartspend.ai.data.local.BudgetEntity
import com.smartspend.ai.domain.model.Budget
import com.smartspend.ai.domain.model.ExpenseCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepository @Inject constructor(private val dao: BudgetDao) {

    fun getAllBudgets(): Flow<List<Budget>> = dao.getAllBudgets().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun addBudget(budget: Budget) = dao.insertBudget(budget.toEntity())
    suspend fun deleteBudget(budget: Budget) = dao.deleteBudget(budget.toEntity())
    suspend fun updateSpent(id: String, spent: Double) = dao.updateSpent(id, spent)

    private fun BudgetEntity.toDomain() = Budget(
        id = id, spent = spent, limit = limitAmount,
        category = runCatching { ExpenseCategory.valueOf(category) }.getOrDefault(ExpenseCategory.OTHER)
    )

    private fun Budget.toEntity() = BudgetEntity(
        id = id.ifEmpty { System.currentTimeMillis().toString() },
        category = category.name, limitAmount = limit, spent = spent
    )
}

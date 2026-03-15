package com.smartspend.ai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartspend.ai.data.repository.ExpenseRepository
import com.smartspend.ai.domain.model.ExpenseCategory
import com.smartspend.ai.util.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class CategorySpending(
    val category: ExpenseCategory,
    val spent: Double,
    val percentageOfTotal: Float
)

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val expenseRepo: ExpenseRepository,
    private val prefs: UserPreferences
) : ViewModel() {

    val totalMonthlyBudget: StateFlow<Double> = prefs.totalMonthlyBudget.stateIn(
        viewModelScope, SharingStarted.Eagerly, 0.0
    )

    val categorySpending = combine(
        expenseRepo.getAllExpenses(),
        totalMonthlyBudget
    ) { expenses, totalBudget ->
        val startOfMonth = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time

        val currentMonthExpenses = expenses.filter { it.date.after(startOfMonth) }
        
        currentMonthExpenses
            .groupBy { it.category }
            .map { (category, list) ->
                val spent = list.sumOf { it.amount }
                CategorySpending(
                    category = category,
                    spent = spent,
                    percentageOfTotal = if (totalBudget > 0) (spent / totalBudget).toFloat() else 0f
                )
            }
            .sortedByDescending { it.spent }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun setTotalBudget(amount: Double) = viewModelScope.launch { 
        prefs.setTotalMonthlyBudget(amount) 
    }
}

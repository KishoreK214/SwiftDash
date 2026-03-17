package com.smartspend.ai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartspend.ai.data.repository.ExpenseRepository
import com.smartspend.ai.domain.model.Expense
import com.smartspend.ai.domain.model.ExpenseCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class ExpenseViewModel @Inject constructor(private val repo: ExpenseRepository) : ViewModel() {
    val expenses = repo.getAllExpenses().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val todayTotal = expenses.map { list ->
        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
        }.time
        list.filter { it.date.after(startOfDay) }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    val monthTotal = expenses.map { list ->
        val startOfMonth = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0)
        }.time
        list.filter { it.date.after(startOfMonth) }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    val categoryBreakdown = expenses.map { list ->
        ExpenseCategory.entries.associateWith { cat -> list.filter { it.category == cat }.sumOf { it.amount } }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyMap())

    fun addExpense(expense: Expense) = viewModelScope.launch { repo.addExpense(expense) }
    fun updateExpense(expense: Expense) = viewModelScope.launch { repo.addExpense(expense) } // repo uses REPLACE onConflict
    fun deleteExpense(expense: Expense) = viewModelScope.launch { repo.deleteExpense(expense) }
}

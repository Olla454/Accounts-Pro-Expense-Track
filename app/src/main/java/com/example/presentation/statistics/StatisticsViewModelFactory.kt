package com.example.presentation.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.domain.repository.CategoryRepository
import com.example.domain.repository.FinancialRepository
import com.example.domain.repository.TransactionRepository

class StatisticsViewModelFactory(
    private val transactionRepository: TransactionRepository,
    private val financialRepository: FinancialRepository,
    private val categoryRepository: CategoryRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StatisticsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StatisticsViewModel(transactionRepository, financialRepository, categoryRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

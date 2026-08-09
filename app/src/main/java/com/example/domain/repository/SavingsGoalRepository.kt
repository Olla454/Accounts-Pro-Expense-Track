package com.example.domain.repository

import com.example.domain.model.SavingsGoal
import kotlinx.coroutines.flow.Flow

interface SavingsGoalRepository {
    fun observeSavingsGoals(): Flow<List<SavingsGoal>>
    fun observeSavingsGoal(goalId: String): Flow<SavingsGoal?>
    suspend fun createSavingsGoal(goal: SavingsGoal): Result<Unit>
    suspend fun updateSavingsGoal(goal: SavingsGoal): Result<Unit>
    suspend fun deleteSavingsGoal(goalId: String): Result<Unit>
}

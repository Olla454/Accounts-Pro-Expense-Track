package com.example.data.repository

import android.database.sqlite.SQLiteException
import com.example.data.local.dao.SavingsGoalDao
import com.example.data.mapper.toDomain
import com.example.data.mapper.toEntity
import com.example.domain.model.SavingsGoal
import com.example.domain.repository.SavingsGoalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SavingsGoalRepositoryImpl(
    private val savingsGoalDao: SavingsGoalDao
) : SavingsGoalRepository {

    override fun observeSavingsGoals(): Flow<List<SavingsGoal>> {
        return savingsGoalDao.observeAllSavingsGoals().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeSavingsGoal(goalId: String): Flow<SavingsGoal?> {
        return savingsGoalDao.observeSavingsGoalById(goalId).map { it?.toDomain() }
    }

    override suspend fun createSavingsGoal(goal: SavingsGoal): Result<Unit> {
        return try {
            savingsGoalDao.insertSavingsGoal(goal.toEntity())
            Result.success(Unit)
        } catch (e: SQLiteException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateSavingsGoal(goal: SavingsGoal): Result<Unit> {
        return try {
            savingsGoalDao.updateSavingsGoal(goal.toEntity())
            Result.success(Unit)
        } catch (e: SQLiteException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteSavingsGoal(goalId: String): Result<Unit> {
        return try {
            savingsGoalDao.deleteSavingsGoal(goalId)
            Result.success(Unit)
        } catch (e: SQLiteException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

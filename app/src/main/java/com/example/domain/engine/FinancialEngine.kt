package com.example.domain.engine

import com.example.domain.model.Transaction

interface FinancialEngine {
    suspend fun addExpense(command: FinancialCommand.AddExpense): FinancialResult<Transaction>
    suspend fun addIncome(command: FinancialCommand.AddIncome): FinancialResult<Transaction>
    suspend fun addBalance(command: FinancialCommand.AddBalance): FinancialResult<Transaction>
    suspend fun sendMoney(command: FinancialCommand.SendMoney): FinancialResult<Transaction>
    suspend fun recordLost(command: FinancialCommand.RecordLost): FinancialResult<Transaction>
    suspend fun transferMoney(command: FinancialCommand.TransferMoney): FinancialResult<Transaction>
    suspend fun transferToSavings(command: FinancialCommand.TransferToSavings): FinancialResult<Transaction>
    
    suspend fun editTransaction(command: FinancialCommand.EditTransaction): FinancialResult<Transaction>
    suspend fun deleteTransaction(transactionId: String): FinancialResult<Unit>
}

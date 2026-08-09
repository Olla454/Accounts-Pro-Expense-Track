package com.example.domain.engine

import com.example.domain.model.Category
import com.example.domain.model.CategoryType
import com.example.domain.model.Transaction
import com.example.domain.model.TransactionType
import com.example.domain.model.Wallet
import com.example.domain.model.WalletType
import com.example.domain.repository.CategoryRepository
import com.example.domain.repository.FinancialRepository
import com.example.domain.repository.TransactionRepository
import com.example.domain.repository.WalletRepository
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FinancialEngineTest {

    private lateinit var engine: FinancialEngine
    
    private val wallets = mutableMapOf<String, Wallet>()
    private val categories = mutableMapOf<String, Category>()
    private val transactions = mutableListOf<Transaction>()
    private val balances = mutableMapOf<String, Long>()
    
    private val walletRepository = object : WalletRepository {
        override fun observeActiveWallets() = flowOf(wallets.values.filter { it.isActive })
        override fun observeWallet(walletId: String) = flowOf(wallets[walletId])
        override suspend fun createWallet(wallet: Wallet) = Result.success(Unit)
        override suspend fun updateWallet(wallet: Wallet) = Result.success(Unit)
        override suspend fun archiveWallet(walletId: String, timestamp: Long) = Result.success(Unit)
    }
    
    private val categoryRepository = object : CategoryRepository {
        override fun observeCategories() = flowOf(categories.values.toList())
        override fun observeCategory(categoryId: String) = flowOf(categories[categoryId])
        override suspend fun createCategory(category: Category) = Result.success(Unit)
        override suspend fun updateCategory(category: Category) = Result.success(Unit)
        override suspend fun deleteCategory(categoryId: String) = Result.success(Unit)
    }
    
    private val transactionRepository = object : TransactionRepository {
        override fun observeRecentTransactions(limit: Int) = flowOf(transactions)
        override fun observeTransaction(transactionId: String) = flowOf(transactions.find { it.id == transactionId })
        override fun observeTransactionsByDateRange(startTimestamp: Long, endTimestamp: Long) = flowOf(transactions)
        override fun observeTransactionsByWallet(walletId: String) = flowOf(transactions)
        
        override suspend fun addTransaction(transaction: Transaction): Result<Unit> {
            transactions.add(transaction)
            if (transaction.fromWalletId != null) balances[transaction.fromWalletId!!] = (balances[transaction.fromWalletId!!] ?: 0) - transaction.amount
            if (transaction.toWalletId != null) balances[transaction.toWalletId!!] = (balances[transaction.toWalletId!!] ?: 0) + transaction.amount
            return Result.success(Unit)
        }
        override suspend fun updateTransaction(transaction: Transaction): Result<Unit> {
            val idx = transactions.indexOfFirst { it.id == transaction.id }
            if (idx != -1) {
                val old = transactions[idx]
                if (old.fromWalletId != null) balances[old.fromWalletId!!] = (balances[old.fromWalletId!!] ?: 0) + old.amount
                if (old.toWalletId != null) balances[old.toWalletId!!] = (balances[old.toWalletId!!] ?: 0) - old.amount
                transactions[idx] = transaction
                if (transaction.fromWalletId != null) balances[transaction.fromWalletId!!] = (balances[transaction.fromWalletId!!] ?: 0) - transaction.amount
                if (transaction.toWalletId != null) balances[transaction.toWalletId!!] = (balances[transaction.toWalletId!!] ?: 0) + transaction.amount
            }
            return Result.success(Unit)
        }
        override suspend fun deleteTransaction(transactionId: String): Result<Unit> {
            val idx = transactions.indexOfFirst { it.id == transactionId }
            if (idx != -1) {
                val old = transactions[idx]
                if (old.fromWalletId != null) balances[old.fromWalletId!!] = (balances[old.fromWalletId!!] ?: 0) + old.amount
                if (old.toWalletId != null) balances[old.toWalletId!!] = (balances[old.toWalletId!!] ?: 0) - old.amount
                transactions.removeAt(idx)
            }
            return Result.success(Unit)
        }
    }
    
    private val financialRepository = object : FinancialRepository {
        override fun observeWalletBalance(walletId: String) = flowOf(balances[walletId] ?: 0L)
        override fun observeTotalAssets() = flowOf(balances.values.sum())
        override fun observeSavingsBalance() = flowOf(balances["w_savings"] ?: 0L)
        override fun observeExpenseTotal(startTimestamp: Long, endTimestamp: Long) = flowOf(0L)
        override fun observeIncomeTotal(startTimestamp: Long, endTimestamp: Long) = flowOf(0L)
        override fun observeSentTotal(startTimestamp: Long, endTimestamp: Long) = flowOf(0L)
        override fun observeBalanceAdditionTotal(startTimestamp: Long, endTimestamp: Long) = flowOf(0L)
        override fun observeExpenseByCategory(startTimestamp: Long, endTimestamp: Long) = flowOf(emptyList<com.example.domain.repository.CategoryExpense>())
        override fun observeIncomeByCategory(startTimestamp: Long, endTimestamp: Long) = flowOf(emptyList<com.example.domain.repository.CategoryExpense>())
    }

    @Before
    fun setup() {
        engine = FinancialEngineImpl(walletRepository, categoryRepository, transactionRepository, financialRepository)
        wallets.clear()
        categories.clear()
        transactions.clear()
        balances.clear()
        
        wallets["w1"] = Wallet("w1", "Main", WalletType.BANK, "BDT", true, 0L, 0L)
        wallets["w2"] = Wallet("w2", "Inactive", WalletType.CASH, "BDT", false, 0L, 0L)
        wallets["w_savings"] = Wallet("w_savings", "Savings", WalletType.SAVINGS, "BDT", true, 0L, 0L)
        
        categories["c_exp"] = Category("c_exp", "Food", CategoryType.EXPENSE, "icon", "#000", false, 0L, 0L)
        categories["c_inc"] = Category("c_inc", "Salary", CategoryType.INCOME, "icon", "#000", false, 0L, 0L)
        
        balances["w1"] = 30000L
        balances["w2"] = 0L
        balances["w_savings"] = 0L
    }
    
    @Test
    fun `Financial Integrity Test scenario`() = runBlocking {
        engine.addExpense(FinancialCommand.AddExpense(500L, "w1", "c_exp", null, null, 100L))
        engine.addIncome(FinancialCommand.AddIncome(2000L, "w1", "c_inc", null, null, 100L))
        engine.sendMoney(FinancialCommand.SendMoney(1000L, "w1", "Friend", null, 100L))
        assertEquals(30500L, balances["w1"])
        
        engine.transferToSavings(FinancialCommand.TransferToSavings(5000L, "w1", "w_savings", null, 100L))
        assertEquals(25500L, balances["w1"])
        assertEquals(5000L, balances["w_savings"])
        assertEquals(30500L, balances.values.sum())
    }

    @Test
    fun `Edit Expense and Delete Test`() = runBlocking {
        val result = engine.addExpense(FinancialCommand.AddExpense(500L, "w1", "c_exp", null, null, 100L))
        assertTrue(result is FinancialResult.Success)
        val t = (result as FinancialResult.Success).data
        assertEquals(29500L, balances["w1"])
        
        val editCmd = FinancialCommand.EditTransaction(t.id, TransactionType.EXPENSE, 700L, "w1", null, "c_exp", null, null, null, 100L)
        val editResult = engine.editTransaction(editCmd)
        assertTrue(editResult is FinancialResult.Success)
        assertEquals(29300L, balances["w1"])
        
        val delResult = engine.deleteTransaction(t.id)
        assertTrue(delResult is FinancialResult.Success)
        assertEquals(30000L, balances["w1"])
    }

    @Test
    fun `Add Balance Increases Wallet Balance`() = runBlocking {
        val result = engine.addBalance(FinancialCommand.AddBalance(5000L, "w1", "Deposit", "Bonus", 100L))
        assertTrue(result is FinancialResult.Success)
        assertEquals(35000L, balances["w1"])
    }

    @Test
    fun `Transfer is Asset Neutral`() = runBlocking {
        wallets["w3"] = Wallet("w3", "Second", WalletType.BANK, "BDT", true, 0L, 0L)
        balances["w3"] = 1000L
        
        val initialTotal = balances.values.sum()
        assertEquals(31000L, initialTotal)
        
        val result = engine.transferMoney(FinancialCommand.TransferMoney(5000L, "w1", "w3", "Monthly Transfer", 100L))
        assertTrue(result is FinancialResult.Success)
        
        assertEquals(25000L, balances["w1"])
        assertEquals(6000L, balances["w3"])
        assertEquals(initialTotal, balances.values.sum())
    }

    @Test
    fun `Insufficient Balance Fails`() = runBlocking {
        val result = engine.addExpense(FinancialCommand.AddExpense(40000L, "w1", "c_exp", null, null, 100L))
        assertTrue(result is FinancialResult.Failure)
        assertEquals(FinancialError.InsufficientBalance, (result as FinancialResult.Failure).error)
    }

    @Test
    fun `Invalid Amount Fails`() = runBlocking {
        val result = engine.addExpense(FinancialCommand.AddExpense(0L, "w1", "c_exp", null, null, 100L))
        assertTrue(result is FinancialResult.Failure)
        assertEquals(FinancialError.InvalidAmount, (result as FinancialResult.Failure).error)
    }

    @Test
    fun `Missing Wallet Fails`() = runBlocking {
        val result = engine.addExpense(FinancialCommand.AddExpense(100L, "nonexistent_wallet", "c_exp", null, null, 100L))
        assertTrue(result is FinancialResult.Failure)
        assertEquals(FinancialError.WalletNotFound, (result as FinancialResult.Failure).error)
    }

    @Test
    fun `Missing Category Fails`() = runBlocking {
        val result = engine.addExpense(FinancialCommand.AddExpense(100L, "w1", "nonexistent_category", null, null, 100L))
        assertTrue(result is FinancialResult.Failure)
        assertEquals(FinancialError.CategoryNotFound, (result as FinancialResult.Failure).error)
    }

    @Test
    fun `Missing Recipient Fails`() = runBlocking {
        val result = engine.sendMoney(FinancialCommand.SendMoney(100L, "w1", "", null, 100L))
        assertTrue(result is FinancialResult.Failure)
        assertEquals(FinancialError.RecipientRequired, (result as FinancialResult.Failure).error)
    }

    @Test
    fun `Display currency conversion does not modify ledger`() = runBlocking {
        val initialWallet1 = balances["w1"] ?: 0L
        
        // Let's format and verify display without mutating wallet
        val formatted = com.example.domain.MoneyFormatter.formatDisplayConversion(
            bdtAmount = com.example.domain.Money(initialWallet1),
            exchangeRate = 1.0 / 120.0,
            currencySymbol = "$"
        )
        assertEquals("≈ $2.50", formatted)
        assertEquals(initialWallet1, balances["w1"]) // unchanged!
    }
}

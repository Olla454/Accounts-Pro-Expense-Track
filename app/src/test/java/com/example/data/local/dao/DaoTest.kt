package com.example.data.local.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.CategoryType
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionType
import com.example.data.local.entity.WalletEntity
import com.example.data.local.entity.WalletType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
class DaoTest {
    private lateinit var db: AppDatabase
    private lateinit var walletDao: WalletDao
    private lateinit var transactionDao: TransactionDao
    private lateinit var categoryDao: CategoryDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        walletDao = db.walletDao()
        transactionDao = db.transactionDao()
        categoryDao = db.categoryDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    private suspend fun createWallet(id: String, name: String): WalletEntity {
        val wallet = WalletEntity(
            id = id,
            name = name,
            type = WalletType.BANK,
            createdAt = 1000L,
            updatedAt = 1000L
        )
        walletDao.insertWallet(wallet)
        return wallet
    }

    private suspend fun createCategory(id: String, type: CategoryType): CategoryEntity {
        val category = CategoryEntity(
            id = id,
            name = "Test Category",
            type = type,
            iconName = "ic_test",
            colorHex = "#000000",
            isDefault = false,
            createdAt = 1000L,
            updatedAt = 1000L
        )
        categoryDao.insertCategory(category)
        return category
    }

    @Test
    fun testEmptyWalletBalanceReturnsZero() = runBlocking {
        val wallet = createWallet("w1", "Main")
        val balance = transactionDao.observeWalletBalance(wallet.id).first()
        assertEquals(0L, balance)
    }

    @Test
    fun testTransactionOperationsUpdateBalance() = runBlocking {
        val w1 = createWallet("w1", "Main")
        
        // 1. Balance Addition +30,000
        val t1 = TransactionEntity(
            id = "t1", type = TransactionType.BALANCE_ADDITION, amount = 30000,
            fromWalletId = null, toWalletId = w1.id, categoryId = null,
            title = null, recipient = null, note = null, timestamp = 1000L, createdAt = 1000L, updatedAt = 1000L
        )
        transactionDao.insertTransaction(t1)
        assertEquals(30000L, transactionDao.observeWalletBalance(w1.id).first())
        
        // 2. Expense -500 -> 29,500
        val catExp = createCategory("c1", CategoryType.EXPENSE)
        val t2 = TransactionEntity(
            id = "t2", type = TransactionType.EXPENSE, amount = 500,
            fromWalletId = w1.id, toWalletId = null, categoryId = catExp.id,
            title = null, recipient = null, note = null, timestamp = 1000L, createdAt = 1000L, updatedAt = 1000L
        )
        transactionDao.insertTransaction(t2)
        assertEquals(29500L, transactionDao.observeWalletBalance(w1.id).first())
        
        // 3. Income +2,000 -> 31,500
        val catInc = createCategory("c2", CategoryType.INCOME)
        val t3 = TransactionEntity(
            id = "t3", type = TransactionType.INCOME, amount = 2000,
            fromWalletId = null, toWalletId = w1.id, categoryId = catInc.id,
            title = null, recipient = null, note = null, timestamp = 1000L, createdAt = 1000L, updatedAt = 1000L
        )
        transactionDao.insertTransaction(t3)
        assertEquals(31500L, transactionDao.observeWalletBalance(w1.id).first())
        
        // 4. Sent Money -1000 -> 30,500
        val t4 = TransactionEntity(
            id = "t4", type = TransactionType.SENT_MONEY, amount = 1000,
            fromWalletId = w1.id, toWalletId = null, categoryId = null,
            title = null, recipient = "Friend", note = null, timestamp = 1000L, createdAt = 1000L, updatedAt = 1000L
        )
        transactionDao.insertTransaction(t4)
        assertEquals(30500L, transactionDao.observeWalletBalance(w1.id).first())
        
        // 5. Transfer to Savings: Main 30000, Savings 10000, Transfer 5000 -> Main 25000, Savings 15000. Total 40000
        // Wait, to simulate this perfectly:
        val w2 = createWallet("w2", "Savings")
        transactionDao.insertTransaction(TransactionEntity(
            id = "t_sav_init", type = TransactionType.BALANCE_ADDITION, amount = 10000,
            fromWalletId = null, toWalletId = w2.id, categoryId = null,
            title = null, recipient = null, note = null, timestamp = 1000L, createdAt = 1000L, updatedAt = 1000L
        ))
        
        // So currently Main is 30,500 and Savings is 10,000. Wait, prompt says: "Main 30,000, Savings 10,000".
        // Let's create independent wallets for the transfer test to match exactly.
    }
    
    @Test
    fun testTransferAndTotalAssets() = runBlocking {
        val wMain = createWallet("wMain", "Main")
        val wSavings = createWallet("wSavings", "Savings")
        
        transactionDao.insertTransaction(TransactionEntity(
            id = "t_main_init", type = TransactionType.BALANCE_ADDITION, amount = 30000,
            fromWalletId = null, toWalletId = wMain.id, categoryId = null,
            title = null, recipient = null, note = null, timestamp = 1000L, createdAt = 1000L, updatedAt = 1000L
        ))
        transactionDao.insertTransaction(TransactionEntity(
            id = "t_sav_init", type = TransactionType.BALANCE_ADDITION, amount = 10000,
            fromWalletId = null, toWalletId = wSavings.id, categoryId = null,
            title = null, recipient = null, note = null, timestamp = 1000L, createdAt = 1000L, updatedAt = 1000L
        ))
        
        assertEquals(40000L, transactionDao.observeTotalAssets().first())
        
        // Transfer 5000
        transactionDao.insertTransaction(TransactionEntity(
            id = "t_transfer", type = TransactionType.TRANSFER, amount = 5000,
            fromWalletId = wMain.id, toWalletId = wSavings.id, categoryId = null,
            title = null, recipient = null, note = null, timestamp = 1000L, createdAt = 1000L, updatedAt = 1000L
        ))
        
        assertEquals(25000L, transactionDao.observeWalletBalance(wMain.id).first())
        assertEquals(15000L, transactionDao.observeWalletBalance(wSavings.id).first())
        assertEquals(40000L, transactionDao.observeTotalAssets().first())
        
        // Savings Transfer 2000
        transactionDao.insertTransaction(TransactionEntity(
            id = "t_sav_transfer", type = TransactionType.SAVINGS_TRANSFER, amount = 2000,
            fromWalletId = wMain.id, toWalletId = wSavings.id, categoryId = null,
            title = null, recipient = null, note = null, timestamp = 1000L, createdAt = 1000L, updatedAt = 1000L
        ))
        
        assertEquals(40000L, transactionDao.observeTotalAssets().first())
    }

    @Test
    fun testTransactionAggregationsExcludeOtherTypes() = runBlocking {
        val w1 = createWallet("w1", "Main")
        val catExp = createCategory("c1", CategoryType.EXPENSE)
        val catInc = createCategory("c2", CategoryType.INCOME)
        
        transactionDao.insertTransaction(TransactionEntity(
            id = "t1", type = TransactionType.EXPENSE, amount = 1000,
            fromWalletId = w1.id, toWalletId = null, categoryId = catExp.id,
            title = null, recipient = null, note = null, timestamp = 1000L, createdAt = 1000L, updatedAt = 1000L
        ))
        transactionDao.insertTransaction(TransactionEntity(
            id = "t2", type = TransactionType.SENT_MONEY, amount = 500,
            fromWalletId = w1.id, toWalletId = null, categoryId = null,
            title = null, recipient = "Friend", note = null, timestamp = 1000L, createdAt = 1000L, updatedAt = 1000L
        ))
        transactionDao.insertTransaction(TransactionEntity(
            id = "t3", type = TransactionType.INCOME, amount = 2000,
            fromWalletId = null, toWalletId = w1.id, categoryId = catInc.id,
            title = null, recipient = null, note = null, timestamp = 1000L, createdAt = 1000L, updatedAt = 1000L
        ))
        transactionDao.insertTransaction(TransactionEntity(
            id = "t4", type = TransactionType.BALANCE_ADDITION, amount = 10000,
            fromWalletId = null, toWalletId = w1.id, categoryId = null,
            title = null, recipient = null, note = null, timestamp = 1000L, createdAt = 1000L, updatedAt = 1000L
        ))
        
        val w2 = createWallet("w2", "Savings")
        transactionDao.insertTransaction(TransactionEntity(
            id = "t5", type = TransactionType.TRANSFER, amount = 300,
            fromWalletId = w1.id, toWalletId = w2.id, categoryId = null,
            title = null, recipient = null, note = null, timestamp = 1000L, createdAt = 1000L, updatedAt = 1000L
        ))
        
        val expenses = transactionDao.observeAggregationByType(TransactionType.EXPENSE.name, 0, 2000L).first()
        val incomes = transactionDao.observeAggregationByType(TransactionType.INCOME.name, 0, 2000L).first()
        val sent = transactionDao.observeAggregationByType(TransactionType.SENT_MONEY.name, 0, 2000L).first()
        
        assertEquals(1000L, expenses) // excludes SENT_MONEY and TRANSFER
        assertEquals(2000L, incomes) // excludes BALANCE_ADDITION
        assertEquals(500L, sent)
    }

    @Test
    fun testDateRangeExclusions() = runBlocking {
        val w1 = createWallet("w1", "Main")
        val catExp = createCategory("c1", CategoryType.EXPENSE)
        
        // Before range
        transactionDao.insertTransaction(TransactionEntity(
            id = "t1", type = TransactionType.EXPENSE, amount = 100,
            fromWalletId = w1.id, toWalletId = null, categoryId = catExp.id,
            title = null, recipient = null, note = null, timestamp = 999L, createdAt = 1000L, updatedAt = 1000L
        ))
        
        // Exact start (inclusive)
        transactionDao.insertTransaction(TransactionEntity(
            id = "t2", type = TransactionType.EXPENSE, amount = 200,
            fromWalletId = w1.id, toWalletId = null, categoryId = catExp.id,
            title = null, recipient = null, note = null, timestamp = 1000L, createdAt = 1000L, updatedAt = 1000L
        ))
        
        // Inside
        transactionDao.insertTransaction(TransactionEntity(
            id = "t3", type = TransactionType.EXPENSE, amount = 300,
            fromWalletId = w1.id, toWalletId = null, categoryId = catExp.id,
            title = null, recipient = null, note = null, timestamp = 1500L, createdAt = 1000L, updatedAt = 1000L
        ))
        
        // Exact end (exclusive)
        transactionDao.insertTransaction(TransactionEntity(
            id = "t4", type = TransactionType.EXPENSE, amount = 400,
            fromWalletId = w1.id, toWalletId = null, categoryId = catExp.id,
            title = null, recipient = null, note = null, timestamp = 2000L, createdAt = 1000L, updatedAt = 1000L
        ))
        
        val transactions = transactionDao.observeTransactionsWithinRange(1000L, 2000L).first()
        assertEquals(2, transactions.size) // Should only include t2 and t3
        assertEquals(500L, transactions.sumOf { it.amount })
    }

    @Test
    fun testTransactionEditAndDeleteChangesBalance() = runBlocking {
        val w1 = createWallet("w1", "Main")
        val t1 = TransactionEntity(
            id = "t1", type = TransactionType.BALANCE_ADDITION, amount = 1000,
            fromWalletId = null, toWalletId = w1.id, categoryId = null,
            title = null, recipient = null, note = null, timestamp = 1000L, createdAt = 1000L, updatedAt = 1000L
        )
        transactionDao.insertTransaction(t1)
        assertEquals(1000L, transactionDao.observeWalletBalance(w1.id).first())
        
        // Update amount
        transactionDao.updateTransaction(t1.copy(amount = 1500))
        assertEquals(1500L, transactionDao.observeWalletBalance(w1.id).first())
        
        // Delete
        transactionDao.deleteTransactionById(t1.id)
        assertEquals(0L, transactionDao.observeWalletBalance(w1.id).first())
    }
}

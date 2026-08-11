package com.example.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.domain.model.Category
import com.example.domain.model.CategoryType
import com.example.domain.model.Transaction
import com.example.domain.model.TransactionType
import com.example.domain.model.Wallet
import com.example.domain.model.WalletType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
class RepositoryIntegrationTest {

    private lateinit var db: AppDatabase
    private lateinit var walletRepo: WalletRepositoryImpl
    private lateinit var transactionRepo: TransactionRepositoryImpl
    private lateinit var financialRepo: FinancialRepositoryImpl
    private lateinit var categoryRepo: CategoryRepositoryImpl
    
    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
            
        walletRepo = WalletRepositoryImpl(db.walletDao())
        transactionRepo = TransactionRepositoryImpl(db.transactionDao())
        financialRepo = FinancialRepositoryImpl(db.transactionDao())
        categoryRepo = CategoryRepositoryImpl(db.categoryDao())
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    fun testWalletArchive() = runBlocking {
        val w1 = Wallet("w1", "Main", WalletType.BANK, "BDT", true, 100L, 100L)
        walletRepo.createWallet(w1)
        
        var activeWallets = walletRepo.observeActiveWallets().first()
        assertEquals(1, activeWallets.size)
        
        walletRepo.archiveWallet("w1", 200L)
        
        activeWallets = walletRepo.observeActiveWallets().first()
        assertEquals(0, activeWallets.size)
        
        val archivedWallet = walletRepo.observeWallet("w1").first()
        assertEquals(false, archivedWallet?.isActive)
        assertEquals(200L, archivedWallet?.updatedAt)
    }

    @Test
    fun testTransactionCRUDAndFinancialProjections() = runBlocking {
        val w1 = Wallet("w1", "Main", WalletType.BANK, "BDT", true, 100L, 100L)
        walletRepo.createWallet(w1)
        
        val cat = Category("c1", "Salary", CategoryType.INCOME, "icon", "#000000", false, true, 100L, 100L)
        categoryRepo.createCategory(cat)
        
        val t1 = Transaction(
            id = "t1", type = TransactionType.BALANCE_ADDITION, amount = 10000L,
            fromWalletId = null, toWalletId = "w1", categoryId = null,
            title = null, recipient = null, note = null, timestamp = 1000L, createdAt = 1000L, updatedAt = 1000L
        )
        transactionRepo.addTransaction(t1)
        
        assertEquals(10000L, financialRepo.observeWalletBalance("w1").first())
        assertEquals(10000L, financialRepo.observeTotalAssets().first())
        
        val t2 = Transaction(
            id = "t2", type = TransactionType.EXPENSE, amount = 2000L,
            fromWalletId = "w1", toWalletId = null, categoryId = "c1",
            title = null, recipient = null, note = null, timestamp = 1500L, createdAt = 1500L, updatedAt = 1500L
        )
        transactionRepo.addTransaction(t2)
        
        assertEquals(8000L, financialRepo.observeWalletBalance("w1").first())
        assertEquals(8000L, financialRepo.observeTotalAssets().first())
        
        // Update transaction
        transactionRepo.updateTransaction(t2.copy(amount = 3000L))
        assertEquals(7000L, financialRepo.observeWalletBalance("w1").first())
        
        // Aggregations
        assertEquals(3000L, financialRepo.observeExpenseTotal(0L, 2000L).first())
        assertEquals(10000L, financialRepo.observeBalanceAdditionTotal(0L, 2000L).first())
        
        // Delete transaction
        transactionRepo.deleteTransaction("t2")
        assertEquals(10000L, financialRepo.observeWalletBalance("w1").first())
    }
}

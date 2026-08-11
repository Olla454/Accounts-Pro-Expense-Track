package com.example.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.CategoryType
import com.example.data.local.entity.SavingsGoalEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionType
import com.example.data.local.entity.WalletEntity
import com.example.data.local.entity.WalletType
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
class AppDatabaseTest {
    private lateinit var db: AppDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(
            context, AppDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    fun testDatabaseInitialization() {
        // Just checking if database initializes properly by querying
        val cursor = db.query("SELECT 1", null)
        cursor.moveToFirst()
        assert(cursor.getInt(0) == 1)
        cursor.close()
    }

    @Test
    fun testMigration1To2() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getDatabasePath("test_migration.db").delete()
        
        val openHelper = androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory().create(
            androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
                .name("test_migration.db")
                .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(1) {
                    override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE IF NOT EXISTS wallets (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, type TEXT NOT NULL, currency TEXT NOT NULL, isActive INTEGER NOT NULL, createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS categories (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, type TEXT NOT NULL, iconName TEXT NOT NULL, colorHex TEXT NOT NULL, isDefault INTEGER NOT NULL, createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS transactions (id TEXT NOT NULL PRIMARY KEY, type TEXT NOT NULL, amount INTEGER NOT NULL, fromWalletId TEXT, toWalletId TEXT, categoryId TEXT, title TEXT, recipient TEXT, note TEXT, timestamp INTEGER NOT NULL, createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS savings_goals (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, targetAmount INTEGER NOT NULL, deadline INTEGER, linkedWalletId TEXT NOT NULL, createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL)")
                    }
                    override fun onUpgrade(db: androidx.sqlite.db.SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                })
                .build()
        )
        val db = openHelper.writableDatabase
        
        // 2. Insert some pre-migration data
        db.execSQL("INSERT INTO wallets VALUES ('w1', 'Main Wallet', 'BANK', 'BDT', 1, 1000, 1000)")
        db.execSQL("INSERT INTO categories VALUES ('c1', 'Food', 'EXPENSE', 'ic_food', '#FF0000', 0, 1000, 1000)")
        db.execSQL("INSERT INTO transactions VALUES ('t1', 'EXPENSE', 500, 'w1', NULL, 'c1', 'Lunch', NULL, 'Tasty', 1500, 1000, 1000)")
        db.execSQL("INSERT INTO savings_goals VALUES ('sg1', 'New Bike', 50000, NULL, 'w1', 1000, 1000)")
        
        // 3. Execute Migration
        AppDatabase.MIGRATION_1_2.migrate(db)
        
        // 4. Verify category isActive column added with default value 1
        val categoryCursor = db.query("SELECT * FROM categories WHERE id = 'c1'")
        assert(categoryCursor.moveToFirst())
        val isActiveColIndex = categoryCursor.getColumnIndex("isActive")
        assert(isActiveColIndex != -1)
        assert(categoryCursor.getInt(isActiveColIndex) == 1) // default value is 1 (true)
        categoryCursor.close()
        
        // 5. Verify settings table exists and has correct columns
        val settingsCursor = db.query("SELECT count(*) FROM sqlite_master WHERE type='table' AND name='settings'")
        assert(settingsCursor.moveToFirst())
        assert(settingsCursor.getInt(0) == 1)
        settingsCursor.close()
        
        // 6. Verify existing data is preserved
        val walletCursor = db.query("SELECT * FROM wallets WHERE id = 'w1'")
        assert(walletCursor.moveToFirst())
        assert(walletCursor.getString(walletCursor.getColumnIndexOrThrow("name")) == "Main Wallet")
        walletCursor.close()
        
        val transCursor = db.query("SELECT * FROM transactions WHERE id = 't1'")
        assert(transCursor.moveToFirst())
        assert(transCursor.getLong(transCursor.getColumnIndexOrThrow("amount")) == 500L)
        transCursor.close()

        val goalCursor = db.query("SELECT * FROM savings_goals WHERE id = 'sg1'")
        assert(goalCursor.moveToFirst())
        assert(goalCursor.getString(goalCursor.getColumnIndexOrThrow("title")) == "New Bike")
        goalCursor.close()
        
        db.close()
        context.getDatabasePath("test_migration.db").delete()
    }
}


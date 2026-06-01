package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        User::class,
        Income::class,
        RecurringTransaction::class,
        FinancialGoal::class,
        CustomCategory::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun financeDao(): FinanceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "warohathun_finance_db"
                )
                .addCallback(DatabasePrepopulateCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabasePrepopulateCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    val dao = database.financeDao()

                    // Prepopulate users
                    dao.insertUser(User(1, "Warohathun Ni'mah", "bobo.gatels@gmail.com", "Owner"))
                    dao.insertUser(User(2, "Ahmad Ahfani", "ahfani@bossaa.id", "Admin"))
                    dao.insertUser(User(3, "Wigasmada Ibrahim", "wigasmada@gmail.com", "Member"))
                    dao.insertUser(User(4, "Nim Luxlabel", "nim@luxlabel.com", "Viewer"))

                    // Default system categories
                    val systemCats = listOf(
                        "Photo Editing", "Shopee Affiliate", "TikTok Affiliate", "Lynk.id",
                        "Super Grook", "Chat GPT", "CapCut Pro", "Netflix", "Video Editing",
                        "API Key", "Affiliate Vivi", "Others"
                    )
                    systemCats.forEach { cat ->
                        dao.insertCategory(CustomCategory(name = cat, isSystem = true))
                    }

                    // Prepopulate luxury, realistic incomes
                    dao.insertIncome(
                        Income(
                            amount = 45000000.0,
                            source = "Shopee Affiliate",
                            buyer = "Shopee SG",
                            notes = "Monthly affiliate commission (Premium Payout)",
                            date = "2026-05-28",
                            time = "14:30",
                            status = "Success",
                            userId = 1
                        )
                    )
                    dao.insertIncome(
                        Income(
                            amount = 15000000.0,
                            source = "TikTok Affiliate",
                            buyer = "ByteDance Ltd",
                            notes = "Viral video payout for fintech tutorials",
                            date = "2026-05-30",
                            time = "09:12",
                            status = "Success",
                            userId = 1
                        )
                    )
                    dao.insertIncome(
                        Income(
                            amount = 7500000.0,
                            source = "Chat GPT",
                            buyer = "AI Integrations Inc",
                            notes = "Custom prompt engineering consultation for bossaa.id",
                            date = "2026-06-01",
                            time = "11:00",
                            status = "Success",
                            userId = 1
                        )
                    )
                    dao.insertIncome(
                        Income(
                            amount = 22000000.0,
                            source = "Photo Editing",
                            buyer = "NIM LUXLABEL",
                            notes = "Premium product photo retouching project (Luxlabel Edition)",
                            date = "2026-05-25",
                            time = "16:45",
                            status = "Success",
                            userId = 1
                        )
                    )

                    // Prepopulate recurring transactions
                    dao.insertRecurring(
                        RecurringTransaction(
                            amount = 186000.0,
                            source = "Netflix",
                            notes = "Ultra HD Household account auto-renew",
                            period = "Monthly",
                            nextDueDate = "2026-06-15",
                            status = "Active",
                            userId = 1
                        )
                    )
                    dao.insertRecurring(
                        RecurringTransaction(
                            amount = 49000.0,
                            source = "CapCut Pro",
                            notes = "Weekly short video template generation tools",
                            period = "Weekly",
                            nextDueDate = "2026-06-05",
                            status = "Active",
                            userId = 1
                        )
                    )
                    dao.insertRecurring(
                        RecurringTransaction(
                            amount = 99000.0,
                            source = "Lynk.id",
                            notes = "Monthly premium links page traffic dashboard",
                            period = "Monthly",
                            nextDueDate = "2026-06-20",
                            status = "Active",
                            userId = 1
                        )
                    )

                    // Prepopulate financial goals
                    dao.insertGoal(
                        FinancialGoal(
                            title = "Tesla Model S Fund",
                            targetAmount = 1800000000.0,
                            currentAmount = 420000000.0,
                            deadline = "2027-12-31",
                            userId = 1
                        )
                    )
                    dao.insertGoal(
                        FinancialGoal(
                            title = "Luxlabel Dubai Expansion",
                            targetAmount = 250000000.0,
                            currentAmount = 150000000.0,
                            deadline = "2026-09-30",
                            userId = 1
                        )
                    )
                    dao.insertGoal(
                        FinancialGoal(
                            title = "Sponsor Bossaa.id Launch",
                            targetAmount = 50000000.0,
                            currentAmount = 35000000.0,
                            deadline = "2026-07-15",
                            userId = 1
                        )
                    )
                }
            }
        }
    }
}

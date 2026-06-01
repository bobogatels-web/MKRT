package com.example.data.local

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {

    // --- Users ---
    @Query("SELECT * FROM users ORDER BY id ASC")
    fun getAllUsers(): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Delete
    suspend fun deleteUser(user: User)

    // --- Incomes ---
    @Query("SELECT * FROM incomes WHERE userId = :userId ORDER BY timestamp DESC")
    fun getIncomesForUser(userId: Int): Flow<List<Income>>

    @Query("SELECT * FROM incomes ORDER BY timestamp DESC")
    fun getAllIncomes(): Flow<List<Income>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncome(income: Income): Long

    @Update
    suspend fun updateIncome(income: Income)

    @Delete
    suspend fun deleteIncome(income: Income)

    @Query("DELETE FROM incomes WHERE id = :id")
    suspend fun deleteIncomeById(id: Int)

    // --- Recurring ---
    @Query("SELECT * FROM recurring_transactions WHERE userId = :userId ORDER BY id DESC")
    fun getRecurringForUser(userId: Int): Flow<List<RecurringTransaction>>

    @Query("SELECT * FROM recurring_transactions ORDER BY id DESC")
    fun getAllRecurring(): Flow<List<RecurringTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecurring(recurring: RecurringTransaction): Long

    @Update
    suspend fun updateRecurring(recurring: RecurringTransaction)

    @Delete
    suspend fun deleteRecurring(recurring: RecurringTransaction)

    // --- Financial Goals ---
    @Query("SELECT * FROM financial_goals WHERE userId = :userId ORDER BY id DESC")
    fun getGoalsForUser(userId: Int): Flow<List<FinancialGoal>>

    @Query("SELECT * FROM financial_goals ORDER BY id DESC")
    fun getAllGoals(): Flow<List<FinancialGoal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: FinancialGoal): Long

    @Update
    suspend fun updateGoal(goal: FinancialGoal)

    @Delete
    suspend fun deleteGoal(goal: FinancialGoal)

    // --- Categories ---
    @Query("SELECT * FROM custom_categories ORDER BY id ASC")
    fun getAllCategories(): Flow<List<CustomCategory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CustomCategory): Long

    @Delete
    suspend fun deleteCategory(category: CustomCategory)
}

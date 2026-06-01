package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val role: String, // "Owner", "Admin", "Member", "Viewer"
    val avatarResName: String = "" // local helper avatar pointer
)

@Entity(tableName = "incomes")
data class Income(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Double,
    val source: String, // Category / Source
    val buyer: String,
    val notes: String,
    val date: String, // "YYYY-MM-DD"
    val time: String, // "HH:mm"
    val proofImage: String? = null, // URI or path
    val status: String = "Success", // "Success", "Pending"
    val userId: Int = 1, // Multi User binding
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "recurring_transactions")
data class RecurringTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Double,
    val source: String,
    val notes: String,
    val period: String, // "Daily", "Weekly", "Monthly", "Yearly"
    val nextDueDate: String, // "YYYY-MM-DD"
    val status: String = "Active", // "Active", "Paused"
    val userId: Int = 1
)

@Entity(tableName = "financial_goals")
data class FinancialGoal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val targetAmount: Double,
    val currentAmount: Double,
    val deadline: String, // "YYYY-MM-DD"
    val userId: Int = 1
)

@Entity(tableName = "custom_categories")
data class CustomCategory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val isSystem: Boolean = false
)

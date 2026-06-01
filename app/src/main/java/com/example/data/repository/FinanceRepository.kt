package com.example.data.repository

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.example.data.local.FinanceDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

class FinanceRepository(
    private val context: Context,
    private val dao: FinanceDao
) {

    // --- Users ---
    val allUsers: Flow<List<User>> = dao.getAllUsers()
    suspend fun insertUser(user: User) = dao.insertUser(user)
    suspend fun deleteUser(user: User) = dao.deleteUser(user)

    // --- Incomes ---
    fun getIncomesForUser(userId: Int): Flow<List<Income>> = dao.getIncomesForUser(userId)
    val allIncomes: Flow<List<Income>> = dao.getAllIncomes()
    suspend fun insertIncome(income: Income) = dao.insertIncome(income)
    suspend fun updateIncome(income: Income) = dao.updateIncome(income)
    suspend fun deleteIncome(income: Income) = dao.deleteIncome(income)
    suspend fun deleteIncomeById(id: Int) = dao.deleteIncomeById(id)

    // --- Recurring ---
    fun getRecurringForUser(userId: Int): Flow<List<RecurringTransaction>> = dao.getRecurringForUser(userId)
    val allRecurring: Flow<List<RecurringTransaction>> = dao.getAllRecurring()
    suspend fun insertRecurring(recurring: RecurringTransaction) = dao.insertRecurring(recurring)
    suspend fun updateRecurring(recurring: RecurringTransaction) = dao.updateRecurring(recurring)
    suspend fun deleteRecurring(recurring: RecurringTransaction) = dao.deleteRecurring(recurring)

    // --- Goals ---
    fun getGoalsForUser(userId: Int): Flow<List<FinancialGoal>> = dao.getGoalsForUser(userId)
    val allGoals: Flow<List<FinancialGoal>> = dao.getAllGoals()
    suspend fun insertGoal(goal: FinancialGoal) = dao.insertGoal(goal)
    suspend fun updateGoal(goal: FinancialGoal) = dao.updateGoal(goal)
    suspend fun deleteGoal(goal: FinancialGoal) = dao.deleteGoal(goal)

    // --- Custom Categories ---
    val allCategories: Flow<List<CustomCategory>> = dao.getAllCategories()
    suspend fun insertCategory(category: CustomCategory) = dao.insertCategory(category)
    suspend fun deleteCategory(category: CustomCategory) = dao.deleteCategory(category)

    // --- Backup & Restore Engine ---
    fun backupDatabase(): File? {
        return try {
            val dbFile = context.getDatabasePath("warohathun_finance_db")
            if (dbFile.exists()) {
                val backupFile = File(context.cacheDir, "warohathun_db_backup.sqlite")
                FileInputStream(dbFile).use { input ->
                    FileOutputStream(backupFile).use { output ->
                        input.copyTo(output)
                    }
                }
                backupFile
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun restoreDatabase(backupFile: File): Boolean {
        return try {
            val dbFile = context.getDatabasePath("warohathun_finance_db")
            if (backupFile.exists()) {
                // We copy the backup back into the active database path
                FileInputStream(backupFile).use { input ->
                    FileOutputStream(dbFile).use { output ->
                        input.copyTo(output)
                    }
                }
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // --- Export Center Engines ---
    fun generateCSV(incomes: List<Income>): String {
        val builder = java.lang.StringBuilder()
        builder.append("Date,Type,Category,Notes,Amount,Status\n")
        incomes.forEach { item ->
            // Escaping notes to prevent CSV injection or formatting break
            val safeNotes = item.notes.replace("\"", "\"\"")
            builder.append("${item.date},Income,${item.source},\"$safeNotes\",${item.amount},${item.status}\n")
        }
        return builder.toString()
    }

    fun generateXLSXString(incomes: List<Income>): String {
        // Generating readable XML/Spreadsheet representation or tabular Excel-compliant format
        val builder = java.lang.StringBuilder()
        builder.append("=== WAROHATHUN NI'MAH EXCEL EXPORT ===\n")
        builder.append("Sheet: Income Entries\n\n")
        builder.append("ID\tDate & Time\tCategory/Source\tBuyer\tAmount (IDR)\tNotes\tStatus\n")
        incomes.forEach { item ->
            builder.append("${item.id}\t${item.date} ${item.time}\t${item.source}\t${item.buyer}\t${item.amount}\t${item.notes}\t${item.status}\n")
        }
        builder.append("\nSummary statistics:\n")
        builder.append("Total Income: ${incomes.sumOf { it.amount }} IDR\n")
        builder.append("Total Transactions: ${incomes.size}\n")
        return builder.toString()
    }

    fun generatePDF(incomes: List<Income>, fileName: String): File? {
        return try {
            val file = File(context.cacheDir, fileName)
            val document = PdfDocument()

            // Page 1: Premium luxury invoice summary (A4 size: 595 x 842 pt)
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            val paint = Paint()

            // Header Background (Neon Deep Dark / Cyberpunk Black)
            paint.color = Color.parseColor("#050505")
            canvas.drawRect(0f, 0f, 595f, 150f, paint)

            // Neon cyan divider lines
            paint.color = Color.parseColor("#00F5FF")
            paint.strokeWidth = 3f
            canvas.drawLine(0f, 150f, 595f, 150f, paint)

            // Brand Titles
            paint.color = Color.WHITE
            paint.textSize = 24f
            paint.isFakeBoldText = true
            canvas.drawText("WAROHATHUN NI'MAH", 30f, 55f, paint)

            paint.color = Color.parseColor("#8A2BE2") // Purple Accent
            paint.textSize = 12f
            paint.isFakeBoldText = true
            canvas.drawText("MENTERI KEUANGAN RUMAH TANGGA", 30f, 75f, paint)

            paint.color = Color.GRAY
            paint.textSize = 9f
            paint.isFakeBoldText = false
            canvas.drawText("Production Release v1.0.0 -- Design by AHMAD AHFANI", 30f, 95f, paint)

            // Watermark (background text)
            paint.color = Color.parseColor("#15FF2DAF") // Semi-transparent Neon Pink
            paint.textSize = 45f
            paint.isFakeBoldText = true
            canvas.save()
            canvas.rotate(-30f, 250f, 500f)
            canvas.drawText("WAROHATHUN NIMAH", 100f, 500f, paint)
            canvas.restore()

            // Summary Info Block
            paint.color = Color.BLACK
            paint.textSize = 14f
            paint.isFakeBoldText = true
            canvas.drawText("LAPORAN TRANSAKSI KEUANGAN", 30f, 190f, paint)

            paint.textSize = 11f
            paint.isFakeBoldText = false
            canvas.drawText("Total Terdata: ${incomes.size} Transaksi", 30f, 215f, paint)
            canvas.drawText(
                "Total Pemasukan: Rp ${String.format("%,.2f", incomes.sumOf { it.amount })}",
                30f,
                232f,
                paint
            )

            // Luxury Table Layout
            paint.color = Color.parseColor("#330066") // Royal Dark Purple table header
            canvas.drawRect(30f, 260f, 565f, 285f, paint)

            paint.color = Color.WHITE
            paint.textSize = 10f
            paint.isFakeBoldText = true
            canvas.drawText("Date & Time", 35f, 277f, paint)
            canvas.drawText("Source / Category", 140f, 277f, paint)
            canvas.drawText("Notes", 290f, 277f, paint)
            canvas.drawText("Amount (Rp)", 460f, 277f, paint)

            // Render up to 20 income entries in standard pages
            paint.isFakeBoldText = false
            var currentY = 305f
            incomes.take(18).forEachIndexed { index, item ->
                paint.color = if (index % 2 == 0) Color.parseColor("#F5F5FA") else Color.WHITE
                canvas.drawRect(30f, currentY - 15f, 565f, currentY + 10f, paint)

                paint.color = Color.BLACK
                canvas.drawText("${item.date} ${item.time}", 35f, currentY, paint)

                paint.color = Color.parseColor("#8A2BE2") // Purple for Source category
                canvas.drawText(item.source, 140f, currentY, paint)

                paint.color = Color.DKGRAY
                val trimmedNotes = if (item.notes.length > 25) item.notes.substring(0, 22) + "..." else item.notes
                canvas.drawText(trimmedNotes, 290f, currentY, paint)

                paint.color = Color.parseColor("#008F00") // Green for Positive numbers
                canvas.drawText(String.format("%,.2f", item.amount), 460f, currentY, paint)

                currentY += 25f
            }

            // Sponsors Banner Footer
            paint.color = Color.parseColor("#121212")
            canvas.drawRect(30f, 750f, 565f, 800f, paint)

            paint.color = Color.parseColor("#FF2DAF") // Pink Glow
            paint.textSize = 9f
            paint.isFakeBoldText = true
            canvas.drawText("SPONSORED BY: WIGASMADA IBRAHIM | BOSSAA.ID | NIM LUXLABEL", 50f, 778f, paint)

            document.finishPage(page)
            FileOutputStream(file).use { out ->
                document.writeTo(out)
            }
            document.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

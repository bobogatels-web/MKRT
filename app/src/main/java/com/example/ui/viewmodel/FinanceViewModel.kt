package com.example.ui.viewmodel

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.FinanceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class FinanceViewModel(
    private val application: Application,
    private val repository: FinanceRepository
) : AndroidViewModel(application) {

    // --- Language State ---
    private val _currentLanguage = MutableStateFlow("Indonesian") // "Indonesian", "English", "Jawa"
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    fun setLanguage(lang: String) {
        _currentLanguage.value = lang
    }

    // --- Active User / Role State ---
    private val _activeUser = MutableStateFlow<User>(
        User(1, "Warohathun Ni'mah", "bobo.gatels@gmail.com", "Owner")
    )
    val activeUser: StateFlow<User> = _activeUser.asStateFlow()

    fun switchActiveUser(user: User) {
        _activeUser.value = user
    }

    // --- Flows from DB ---
    val allUsers: StateFlow<List<User>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories: StateFlow<List<CustomCategory>> = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allIncomes: StateFlow<List<Income>> = repository.allIncomes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recurringTransactions: StateFlow<List<RecurringTransaction>> = repository.allRecurring
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val financialGoals: StateFlow<List<FinancialGoal>> = repository.allGoals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- UI UI State Filters ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow<String?>(null)
    val selectedCategoryFilter: StateFlow<String?> = _selectedCategoryFilter.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryFilter(category: String?) {
        _selectedCategoryFilter.value = category
    }

    // --- Active UI Notification Queue ---
    private val _activeNotification = MutableStateFlow<String?>(null)
    val activeNotification: StateFlow<String?> = _activeNotification.asStateFlow()

    fun dismissNotification() {
        _activeNotification.value = null
    }

    fun triggerNotification(message: String) {
        _activeNotification.value = message
    }

    // --- Filtered Incomes Source ---
    val filteredIncomes: StateFlow<List<Income>> = combine(
        allIncomes,
        _searchQuery,
        _selectedCategoryFilter,
        _activeUser
    ) { incomes, query, catFilter, activeUser ->
        incomes.filter { income ->
            // Filter by active userId if we wants to check personal space, but for home dashboard let's allow all familial shared view for better transparency
            val matchesUser = true // Shared household system
            val matchesQuery = if (query.isEmpty()) {
                true
            } else {
                income.notes.contains(query, ignoreCase = true) ||
                income.buyer.contains(query, ignoreCase = true) ||
                income.source.contains(query, ignoreCase = true)
            }
            val matchesCategory = if (catFilter == null) {
                true
            } else {
                income.source.equals(catFilter, ignoreCase = true)
            }
            matchesUser && matchesQuery && matchesCategory
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Actions ---

    fun insertIncome(amount: Double, source: String, buyer: String, notes: String, date: String, time: String, proofImage: String? = null) {
        // Validation check for permissions based on active roles
        val role = _activeUser.value.role
        if (role == "Viewer") {
            triggerNotification(getTranslatedText("action_denied", "Akses Ditolak -- Peran Viewer hanya dapat membaca data!"))
            return
        }

        viewModelScope.launch {
            val income = Income(
                amount = amount,
                source = source,
                buyer = buyer,
                notes = notes,
                date = date,
                time = time,
                proofImage = proofImage,
                status = "Success",
                userId = _activeUser.value.id
            )
            repository.insertIncome(income)
            triggerNotification(getTranslatedText("income_saved", "Transaksi pemasukan dari $buyer seharga Rp $amount telah berhasil disimpan!"))
        }
    }

    fun updateIncome(income: Income) {
        val role = _activeUser.value.role
        if (role == "Viewer" || role == "Member") {
            triggerNotification(getTranslatedText("action_denied", "Akses Ditolak -- Hanya Admin & Owner yang dapat mengubah data!"))
            return
        }
        viewModelScope.launch {
            repository.updateIncome(income)
            triggerNotification(getTranslatedText("income_updated", "Transaksi #${income.id} berhasil diperbarui!"))
        }
    }

    fun deleteIncome(income: Income) {
        val role = _activeUser.value.role
        if (role != "Owner" && role != "Admin") {
            triggerNotification(getTranslatedText("action_denied", "Akses Ditolak -- Hanya Admin & Owner yang dapat menghapus transaksi!"))
            return
        }
        viewModelScope.launch {
            repository.deleteIncome(income)
            triggerNotification(getTranslatedText("income_deleted", "Laporan transaksi Rp ${income.amount} berhasil dihapus."))
        }
    }

    fun insertCategory(name: String) {
        val role = _activeUser.value.role
        if (role == "Viewer") {
            triggerNotification(getTranslatedText("action_denied", "Akses Ditolak!"))
            return
        }
        viewModelScope.launch {
            repository.insertCategory(CustomCategory(name = name, isSystem = false))
            triggerNotification(getTranslatedText("category_added", "Kategori baru '$name' sukses ditambahkan."))
        }
    }

    fun insertGoal(title: String, targetAmount: Double, currentAmount: Double, deadline: String) {
        val role = _activeUser.value.role
        if (role == "Viewer") {
            triggerNotification(getTranslatedText("action_denied", "Akses Ditolak!"))
            return
        }
        viewModelScope.launch {
            val goal = FinancialGoal(title = title, targetAmount = targetAmount, currentAmount = currentAmount, deadline = deadline, userId = _activeUser.value.id)
            repository.insertGoal(goal)
            triggerNotification(getTranslatedText("goal_added", "Target Finansial '$title' berhasil dicanangkan!"))
        }
    }

    fun updateGoal(goal: FinancialGoal) {
        val role = _activeUser.value.role
        if (role == "Viewer") {
            triggerNotification(getTranslatedText("action_denied", "Akses Ditolak!"))
            return
        }
        viewModelScope.launch {
            repository.updateGoal(goal)
            triggerNotification(getTranslatedText("goal_updated", "Target Finansial diperbarui."))
        }
    }

    fun deleteGoal(goal: FinancialGoal) {
        val role = _activeUser.value.role
        if (role != "Owner" && role != "Admin") {
            triggerNotification(getTranslatedText("action_denied", "Akses Ditolak!"))
            return
        }
        viewModelScope.launch {
            repository.deleteGoal(goal)
            triggerNotification(getTranslatedText("goal_deleted", "Target Finansial dihapus."))
        }
    }

    fun insertRecurring(amount: Double, source: String, notes: String, period: String, nextDueDate: String) {
        val role = _activeUser.value.role
        if (role == "Viewer") {
            triggerNotification(getTranslatedText("action_denied", "Akses Ditolak!"))
            return
        }
        viewModelScope.launch {
            val rec = RecurringTransaction(amount = amount, source = source, notes = notes, period = period, nextDueDate = nextDueDate, userId = _activeUser.value.id)
            repository.insertRecurring(rec)
            triggerNotification(getTranslatedText("recurring_added", "Tagihan berulang baru dari $source dibuat."))
        }
    }

    fun updateRecurring(rec: RecurringTransaction) {
        viewModelScope.launch {
            repository.updateRecurring(rec)
            triggerNotification("Recurring status updated.")
        }
    }

    fun skipRecurring(rec: RecurringTransaction) {
        // Skip changes date based on frequency period
        viewModelScope.launch {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            try {
                val date = sdf.parse(rec.nextDueDate) ?: Date()
                val cal = Calendar.getInstance()
                cal.time = date
                when (rec.period) {
                    "Daily" -> cal.add(Calendar.DAY_OF_YEAR, 1)
                    "Weekly" -> cal.add(Calendar.WEEK_OF_YEAR, 1)
                    "Monthly" -> cal.add(Calendar.MONTH, 1)
                    "Yearly" -> cal.add(Calendar.YEAR, 1)
                }
                val newDate = sdf.format(cal.time)
                repository.updateRecurring(rec.copy(nextDueDate = newDate))
                triggerNotification(getTranslatedText("recurring_skipped", "Tagihan ${rec.source} dilompati ke tanggal $newDate."))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteRecurring(rec: RecurringTransaction) {
        val role = _activeUser.value.role
        if (role != "Owner" && role != "Admin") {
            triggerNotification(getTranslatedText("action_denied", "Akses Ditolak!"))
            return
        }
        viewModelScope.launch {
            repository.deleteRecurring(rec)
            triggerNotification("Recurring transaction deleted.")
        }
    }

    // --- Exports Execution ---

    fun triggerBackup() {
        viewModelScope.launch {
            val file = repository.backupDatabase()
            if (file != null && file.exists()) {
                triggerNotification(getTranslatedText("backup_success", "Pencadangan SQLite Berhasil! File tersimpan di cache lokal."))
            } else {
                triggerNotification(getTranslatedText("backup_error", "Terdapat kesalahan saat pencadangan."))
            }
        }
    }

    fun triggerRestore() {
        viewModelScope.launch {
            val file = File(application.cacheDir, "warohathun_db_backup.sqlite")
            if (file.exists()) {
                val success = repository.restoreDatabase(file)
                if (success) {
                    triggerNotification(getTranslatedText("restore_success", "Pulihkan Data SQLite Berhasil! Mulai ulang aplikasi."))
                } else {
                    triggerNotification("Gagal memulihkan database.")
                }
            } else {
                triggerNotification(getTranslatedText("no_backup", "Berkas pencadangan tidak ditemukan. Lakukan backup terlebih dahulu!"))
            }
        }
    }

    fun exportCSV() {
        viewModelScope.launch {
            val records = allIncomes.value
            val csv = repository.generateCSV(records)
            val file = File(application.cacheDir, "warohathun_report.csv")
            file.writeText(csv)
            triggerNotification(getTranslatedText("export_csv_success", "Berhasil mengekspor CSV ke ${file.absolutePath}"))
        }
    }

    fun exportXLSX() {
        viewModelScope.launch {
            val records = allIncomes.value
            val xlsx = repository.generateXLSXString(records)
            val file = File(application.cacheDir, "warohathun_report.xlsx")
            file.writeText(xlsx)
            triggerNotification(getTranslatedText("export_xlsx_success", "Berhasil mengekspor XLSX ke ${file.absolutePath}"))
        }
    }

    fun exportPDF() {
        viewModelScope.launch {
            val records = allIncomes.value
            val file = repository.generatePDF(records, "warohathun_report.pdf")
            if (file != null && file.exists()) {
                triggerNotification(getTranslatedText("export_pdf_success", "Berhasil mengekspor PDF bersertifikasi ke ${file.absolutePath}"))
            } else {
                triggerNotification("Kesalahan saat mengekspor laporan PDF.")
            }
        }
    }

    // --- Simple Translation Map ---
    fun getTranslatedText(key: String, default: String): String {
        val lang = _currentLanguage.value
        return translations[lang]?.get(key) ?: default
    }

    private val translations = mapOf(
        "Indonesian" to mapOf(
            "app_purpose" to "WAROHATHUN NI'MAH merupakan aplikasi manajemen keuangan rumah tangga modern yang membantu pengguna mengelola pemasukan, transaksi berulang, analitik keuangan, laporan profesional, target finansial, sinkronisasi data, serta pencadangan data secara aman.\n\nMendukung penggunaan personal maupun multi pengguna keluarga dengan pendekatan Offline First dan sinkronisasi cloud.",
            "action_denied" to "Akses Ditolak -- Peran Viewer hanya dapat membaca data!",
            "income_saved" to "Transaksi berhasil disimpan!",
            "income_updated" to "Transaksi berhasil diperbarui!",
            "income_deleted" to "Transaksi berhasil dihapus.",
            "category_added" to "Kategori sukses ditambahkan.",
            "goal_added" to "Target finansial baru ditambahkan!",
            "goal_deleted" to "Target berhasil dihapus.",
            "recurring_added" to "Transaksi otomatis berulang dibuat.",
            "backup_success" to "Pencadangan SQLite Berhasil! Cadangan disimpan offline.",
            "restore_success" to "Pemulihan database berhasil lengkap!",
            "no_backup" to "File cadangan SQLite tidak ditemukan.",
            "export_csv_success" to "Laporan CSV berhasil diekspor ke folder cache offline.",
            "export_xlsx_success" to "Laporan XLSX berhasil diekspor ke folder cache offline.",
            "export_pdf_success" to "Laporan PDF Premium berhasil dicetak ke folder cache offline.",
            "tagline" to "MENTERI KEUANGAN RUMAH TANGGA"
        ),
        "English" to mapOf(
            "app_purpose" to "WAROHATHUN NI'MAH is a futuristic household financial management super-app designed to secure your incomes, recurring bills, goals tracking, instant compliance data exports, and reliable local backups.\n\nCrafted to support multi-user operations and collaborative family accounts with high offline-first speed.",
            "action_denied" to "Access Denied -- Your active security role does not permit writing actions!",
            "income_saved" to "Income transacted successfully!",
            "income_updated" to "Transaction updated successfully!",
            "income_deleted" to "Transaction erased.",
            "category_added" to "Innovative category configured.",
            "goal_added" to "Goal launched in database!",
            "goal_deleted" to "Goal completed or deleted.",
            "recurring_added" to "Automated schedule active.",
            "backup_success" to "SQLite complete partition backup successful!",
            "restore_success" to "Local SQLite restored successfully!",
            "no_backup" to "Backup file missing in partition.",
            "export_csv_success" to "CSV exported to isolated cache.",
            "export_xlsx_success" to "Excel file compiled to offline memory.",
            "export_pdf_success" to "Signature PDF printed.",
            "tagline" to "HOUSEHOLD FINANCE MINISTER"
        ),
        "Jawa" to mapOf(
            "app_purpose" to "WAROHATHUN NI'MAH iku aplikasi panyathet lan tata kelola dhuwit omah modern sing mbantu ngatur celengan, bayaran rutin, analisis, lan serep data sing aman.\n\nSaged dienggo bareng kulawarga nganggo mode mandhiri (Offline First) lan sinkronisasi kilat.",
            "action_denied" to "Ora entuk -- Peran sampeyan Viewer mung entuk moco dhuwit!",
            "income_saved" to "Pemasukan dhuwit kasil disimpen!",
            "income_updated" to "Panyathetan dhuwit kasil dibenerke!",
            "income_deleted" to "Cathetan dhuwit kasil dibusak.",
            "category_added" to "Kategori dhuwit anyar kasil ditambah.",
            "goal_added" to "Target tabungan anyar kasil digawe!",
            "goal_deleted" to "Target tabungan dibusak.",
            "recurring_added" to "Jadwal dhuwit rutin anyar digawe.",
            "backup_success" to "Serep dhuwit SQLite kasil disimpen!",
            "restore_success" to "Mbalekake dhuwit SQLite kasil rampung!",
            "no_backup" to "Berkas serep dhuwit ora ditemokake.",
            "export_csv_success" to "Laporan dhuwit CSV kasil digarap.",
            "export_xlsx_success" to "Laporan dhuwit Excel kasil digawe.",
            "export_pdf_success" to "Laporan dhuwit PDF Mewah kasil dicithak.",
            "tagline" to "MENTERI KEUANGAN RUMAH TANGGA"
        )
    )
}

class FinanceViewModelFactory(
    private val application: Application,
    private val repository: FinanceRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FinanceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FinanceViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

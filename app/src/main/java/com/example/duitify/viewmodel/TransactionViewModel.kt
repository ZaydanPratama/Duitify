
package com.example.duitify.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duitify.data.local.model.CategoryTransactionSummary
import com.example.duitify.data.local.entity.CategoryEntity
import com.example.duitify.data.local.entity.TransactionEntity
import com.example.duitify.data.repository.CategoryRepository
import com.example.duitify.data.repository.TransactionRepository
import com.example.duitify.ui.components.CategoryIconKey
import com.example.duitify.util.MonthDateRange
import com.example.duitify.util.currentMonthRangeAt
import com.example.duitify.util.localDayStartAt
import com.example.duitify.util.localDayStartFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class DailyCashFlow(
    val dayLabel: String,
    val income: Long,
    val expense: Long
)

data class DashboardMonthSummary(
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val transactionCount: Int = 0,
    val balance: Long = 0L,
    val topExpenseCategory: CategoryTransactionSummary? = null
)

private data class DailyTotals(
    var income: Long = 0L,
    var expense: Long = 0L
)

class TransactionViewModel(
    private val repository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    // ==========================================
    // DATA TRANSAKSI
    // ==========================================

    val transactions: StateFlow<List<TransactionEntity>> =
        repository.getAllTransactions().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val recentTransactions: StateFlow<List<TransactionEntity>> =
        transactions.map { transactionList ->
            transactionList.take(5)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val currentDayStart =
        localDayStartFlow().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = localDayStartAt(System.currentTimeMillis())
        )

    private val currentMonthRange: StateFlow<MonthDateRange> =
        currentDayStart
            .map { dayStart -> currentMonthRangeAt(dayStart) }
            .distinctUntilChanged()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = currentMonthRangeAt(System.currentTimeMillis())
            )

    val weeklyCashFlow: StateFlow<List<DailyCashFlow>> =
        combine(transactions, currentDayStart) { transactionList, dayStart ->
            createWeeklyCashFlow(transactionList, dayStart)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val dashboardMonthSummary: StateFlow<DashboardMonthSummary> =
        combine(transactions, currentMonthRange) { transactionList, monthRange ->
            createDashboardMonthSummary(transactionList, monthRange)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DashboardMonthSummary()
        )

    val monthlyIncome: StateFlow<Long> =
        dashboardMonthSummary.map { it.totalIncome }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0L
        )

    val monthlyExpense: StateFlow<Long> =
        dashboardMonthSummary.map { it.totalExpense }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0L
        )

    // ==========================================
    // RINGKASAN KEUANGAN
    // ==========================================

    private fun createWeeklyCashFlow(
        transactions: List<TransactionEntity>,
        todayStartMillis: Long
    ): List<DailyCashFlow> {
        val today = Calendar.getInstance().apply {
            timeInMillis = todayStartMillis
        }
        val firstDay = (today.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, -6)
        }

        val totalsByDay = mutableMapOf<Long, DailyTotals>()
        val dayCalendars = (0..6).map { dayOffset ->
            (firstDay.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, dayOffset)
            }
        }
        dayCalendars.forEach { calendar ->
            totalsByDay[calendar.timeInMillis] = DailyTotals()
        }

        transactions.forEach { transaction ->
            val transactionDay = Calendar.getInstance().apply {
                timeInMillis = transaction.date
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

            val dayTotals = totalsByDay[transactionDay] ?: return@forEach
            when (transaction.type) {
                "INCOME" -> dayTotals.income += transaction.amount
                "EXPENSE" -> dayTotals.expense += transaction.amount
            }
        }

        return dayCalendars.map { calendar ->
            val dayLabel = when (calendar.get(Calendar.DAY_OF_WEEK)) {
                Calendar.SUNDAY -> "Sun"
                Calendar.MONDAY -> "Mon"
                Calendar.TUESDAY -> "Tue"
                Calendar.WEDNESDAY -> "Wed"
                Calendar.THURSDAY -> "Thu"
                Calendar.FRIDAY -> "Fri"
                else -> "Sat"
            }
            val totals = totalsByDay.getValue(calendar.timeInMillis)
            DailyCashFlow(
                dayLabel = dayLabel,
                income = totals.income,
                expense = totals.expense
            )
        }
    }

    private fun createDashboardMonthSummary(
        transactions: List<TransactionEntity>,
        monthRange: MonthDateRange
    ): DashboardMonthSummary {
        val monthTransactions = transactions.filter {
            it.date in monthRange.startMillis..monthRange.endMillis
        }
        val income = monthTransactions
            .filter { it.type == "INCOME" }
            .sumOf { it.amount }
        val expense = monthTransactions
            .filter { it.type == "EXPENSE" }
            .sumOf { it.amount }
        val topExpenseCategory = monthTransactions
            .filter { it.type == "EXPENSE" }
            .groupBy { it.categoryId }
            .map { (categoryId, categoryTransactions) ->
                CategoryTransactionSummary(
                    categoryId = categoryId,
                    categoryName = categoryTransactions.first().title,
                    type = "EXPENSE",
                    totalAmount = categoryTransactions.sumOf { it.amount },
                    transactionCount = categoryTransactions.size
                )
            }
            .maxByOrNull { it.totalAmount }

        return DashboardMonthSummary(
            totalIncome = income,
            totalExpense = expense,
            transactionCount = monthTransactions.size,
            balance = income - expense,
            topExpenseCategory = topExpenseCategory
        )
    }

    val allTimeIncome: StateFlow<Long> =
        repository.getAllTimeIncome().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0L
        )

    val allTimeExpense: StateFlow<Long> =
        repository.getAllTimeExpense().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0L
        )

    // ==========================================
    // KATEGORI
    // ==========================================

    private fun getCategoryIconKey(categoryName: String): String {
        return when (categoryName) {
            "Gaji" -> CategoryIconKey.WORK
            "Investasi" -> CategoryIconKey.SAVINGS
            "Beasiswa" -> CategoryIconKey.SCHOOL
            "Belanja" -> CategoryIconKey.SHOPPING
            "Hiburan" -> CategoryIconKey.MOVIE
            "Tagihan" -> CategoryIconKey.RECEIPT
            else -> CategoryIconKey.PAYMENTS
        }
    }

    // Mencari kategori yang tersedia atau membuat kategori baru.
    private suspend fun getOrCreateCategory(
        categoryName: String,
        type: String
    ): CategoryEntity {

        var category = categoryRepository.getCategoryByNameAndType(
            name = categoryName,
            type = type
        )

        if (category == null) {
            val categoryId = categoryRepository.insertCategory(
                CategoryEntity(
                    name = categoryName,
                    type = type,
                    icon = getCategoryIconKey(categoryName)
                )
            )

            category = if (categoryId != -1L) {
                categoryRepository.getCategoryById(categoryId)
            } else {
                categoryRepository.getCategoryByNameAndType(
                    name = categoryName,
                    type = type
                )
            }
        }

        return category ?: throw IllegalStateException(
            "Kategori tidak berhasil ditemukan atau dibuat."
        )
    }

    // ==========================================
    // TAMBAH TRANSAKSI
    // ==========================================

    fun saveTransaction(
        amount: Long,
        categoryName: String,
        type: String,
        onResult: (Result<Long>) -> Unit
    ) {
        viewModelScope.launch {
            try {
                require(amount > 0) {
                    "Nominal transaksi harus lebih dari nol."
                }

                val category = getOrCreateCategory(
                    categoryName = categoryName,
                    type = type
                )

                val transaction = TransactionEntity(
                    title = categoryName,
                    amount = amount,
                    type = type,
                    categoryId = category.id
                )

                val transactionId = repository.insertTransaction(
                    transaction
                )

                onResult(Result.success(transactionId))

            } catch (exception: Exception) {
                onResult(Result.failure(exception))
            }
        }
    }

    // ==========================================
    // INSERT TRANSAKSI LANGSUNG
    // ==========================================

    fun insertTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.insertTransaction(transaction)
        }
    }

    // ==========================================
    // EDIT TRANSAKSI
    // ==========================================

    fun updateTransaction(
        transaction: TransactionEntity,
        categoryName: String,
        type: String,
        amount: Long,
        note: String?,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            try {
                require(amount > 0) {
                    "Nominal transaksi harus lebih dari nol."
                }

                val category = getOrCreateCategory(
                    categoryName = categoryName,
                    type = type
                )

                val updatedTransaction = transaction.copy(
                    title = categoryName,
                    amount = amount,
                    type = type,
                    categoryId = category.id,
                    note = note
                )

                repository.updateTransaction(updatedTransaction)

                onResult(Result.success(Unit))

            } catch (exception: Exception) {
                onResult(Result.failure(exception))
            }
        }
    }

    // ==========================================
    // HAPUS TRANSAKSI
    // ==========================================

    fun deleteTransaction(
        transaction: TransactionEntity,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.deleteTransaction(transaction)

                onResult(Result.success(Unit))

            } catch (exception: Exception) {
                onResult(Result.failure(exception))
            }
        }
    }
}


package com.example.duitify.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duitify.data.local.entity.TransactionEntity
import com.example.duitify.data.local.model.CategoryTransactionSummary
import com.example.duitify.data.local.model.MonthlyTransactionSummary
import com.example.duitify.data.repository.CategoryRepository
import com.example.duitify.data.repository.TransactionRepository
import com.example.duitify.util.MonthDateRange
import com.example.duitify.util.currentMonthRangeAt
import com.example.duitify.util.localDayStartFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import java.util.Calendar
import java.util.Locale

// Jenis grafik statistik
enum class StatisticsGraphType {
    BAR,
    DONUT,
    HEATMAP
}

// Filter halaman statistik
data class StatisticsFilter(
    val type: String? = null,
    val categoryId: Long? = null,
    val monthKey: String? = null,
    val keyword: String = ""
)

// Ringkasan transaksi
data class StatisticsSummary(
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val transactionCount: Int = 0
) {
    val balance: Long
        get() = totalIncome - totalExpense
}

@OptIn(ExperimentalCoroutinesApi::class)
class StatisticsViewModel(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    // ==========================================
    // PILIHAN GRAFIK
    // ==========================================

    private val _selectedGraph = MutableStateFlow(
        StatisticsGraphType.BAR
    )

    val selectedGraph: StateFlow<StatisticsGraphType> =
        _selectedGraph.asStateFlow()

    fun selectGraph(graphType: StatisticsGraphType) {
        _selectedGraph.value = graphType
    }

    // ==========================================
    // FILTER
    // ==========================================

    private val _filter = MutableStateFlow(
        StatisticsFilter()
    )

    val filter: StateFlow<StatisticsFilter> =
        _filter.asStateFlow()

    fun setTransactionType(type: String?) {
        _filter.value = _filter.value.copy(type = type)
    }

    fun setCategory(categoryId: Long?) {
        _filter.value = _filter.value.copy(
            categoryId = categoryId
        )
    }

    fun setMonth(monthKey: String?) {
        _filter.value = _filter.value.copy(
            monthKey = monthKey
        )
    }

    fun setSearchKeyword(keyword: String) {
        _filter.value = _filter.value.copy(
            keyword = keyword
        )
    }

    fun resetFilters() {
        _filter.value = StatisticsFilter()
    }

    // ==========================================
    // KATEGORI
    // ==========================================

    val categories = categoryRepository
        .getAllCategories()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // ==========================================
    // DAFTAR TRANSAKSI
    // ==========================================

    val transactions: StateFlow<List<TransactionEntity>> =
        filter.flatMapLatest { currentFilter ->

            val dateRange = getMonthRange(
                currentFilter.monthKey
            )

            transactionRepository.searchAndFilterTransactions(
                type = currentFilter.type,
                categoryId = currentFilter.categoryId,
                startDate = dateRange?.first,
                endDate = dateRange?.second,
                keyword = currentFilter.keyword
            )

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // ==========================================
    // DATA GRAFIK BULANAN
    // ==========================================

    private val monthlySummarySource =
        transactionRepository.getMonthlyTransactionSummary(
            startDate = null,
            endDate = null
        )

    private val allTransactions =
        transactionRepository.getAllTransactions()

    private val currentMonthRange: StateFlow<MonthDateRange> =
        localDayStartFlow()
            .map { dayStart -> currentMonthRangeAt(dayStart) }
            .distinctUntilChanged()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = currentMonthRangeAt(System.currentTimeMillis())
            )

    val monthlySummaries: StateFlow<List<MonthlyTransactionSummary>> =
        combine(
            monthlySummarySource,
            allTransactions,
            currentMonthRange
        ) { summaries, transactions, monthRange ->

            fillMissingMonths(
                summaries = summaries,
                transactions = transactions,
                currentMonthStart = monthRange.startMillis
            )

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // ==========================================
    // DATA GRAFIK KATEGORI
    // ==========================================

    val categorySummaries: StateFlow<List<CategoryTransactionSummary>> =
        filter.flatMapLatest { currentFilter ->

            val dateRange = getMonthRange(
                currentFilter.monthKey
            )

            transactionRepository.getCategoryTransactionSummary(
                startDate = dateRange?.first,
                endDate = dateRange?.second,
                type = currentFilter.type
            )

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // ==========================================
    // RINGKASAN TRANSAKSI
    // ==========================================

    val summary: StateFlow<StatisticsSummary> =
        transactions.map { transactionList ->

            val income = transactionList
                .filter { it.type == "INCOME" }
                .sumOf { it.amount }

            val expense = transactionList
                .filter { it.type == "EXPENSE" }
                .sumOf { it.amount }

            StatisticsSummary(
                totalIncome = income,
                totalExpense = expense,
                transactionCount = transactionList.size
            )

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatisticsSummary()
        )

    // ==========================================
    // HELPER: RENTANG BULAN
    // ==========================================

    private fun getMonthRange(
        monthKey: String?
    ): Pair<Long, Long>? {

        if (monthKey == null) return null

        val parts = monthKey.split("-")

        if (parts.size != 2) return null

        val year = parts[0].toIntOrNull() ?: return null
        val month = parts[1].toIntOrNull() ?: return null

        if (month !in 1..12) return null

        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val startDate = calendar.timeInMillis

        calendar.add(Calendar.MONTH, 1)
        calendar.add(Calendar.MILLISECOND, -1)

        return Pair(
            startDate,
            calendar.timeInMillis
        )
    }

    // ==========================================
    // HELPER: MELENGKAPI BULAN KOSONG
    // ==========================================

    private fun fillMissingMonths(
        summaries: List<MonthlyTransactionSummary>,
        transactions: List<TransactionEntity>,
        currentMonthStart: Long
    ): List<MonthlyTransactionSummary> {

        if (transactions.isEmpty()) {
            return emptyList()
        }

        val firstTransaction = transactions.minOf { it.date }
        val lastTransaction = transactions.maxOf { it.date }

        val startCalendar = Calendar.getInstance().apply {
            timeInMillis = firstTransaction
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val endCalendar = Calendar.getInstance().apply {
            timeInMillis = maxOf(
                currentMonthStart,
                lastTransaction
            )
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val summaryMap = summaries.associateBy {
            it.monthKey
        }

        val result = mutableListOf<MonthlyTransactionSummary>()

        while (
            startCalendar.timeInMillis <= endCalendar.timeInMillis
        ) {

            val monthKey = String.format(
                Locale.US,
                "%04d-%02d",
                startCalendar.get(Calendar.YEAR),
                startCalendar.get(Calendar.MONTH) + 1
            )

            result.add(
                summaryMap[monthKey]
                    ?: MonthlyTransactionSummary(
                        monthKey = monthKey,
                        totalIncome = 0L,
                        totalExpense = 0L,
                        transactionCount = 0
                    )
            )

            startCalendar.add(Calendar.MONTH, 1)
        }

        return result
    }
}

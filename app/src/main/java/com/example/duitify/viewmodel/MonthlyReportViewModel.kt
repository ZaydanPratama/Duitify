
package com.example.duitify.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duitify.data.local.model.CategoryTransactionSummary
import com.example.duitify.data.local.model.MonthlyTransactionSummary
import com.example.duitify.data.repository.TransactionRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class MonthlyReportUiState(
    val monthKey: String = "",
    val monthLabel: String = "",
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val transactionCount: Int = 0,
    val previousIncome: Long = 0L,
    val previousExpense: Long = 0L,
    val previousTransactionCount: Int = 0,
    val categoryExpenses: List<CategoryTransactionSummary> = emptyList()
) {
    val balance: Long
        get() = totalIncome - totalExpense

    val previousBalance: Long
        get() = previousIncome - previousExpense

    val topExpenseCategory: CategoryTransactionSummary?
        get() = categoryExpenses.maxByOrNull { it.totalAmount }
}

class MonthlyReportViewModel(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(getCurrentMonthKey())

    val selectedMonth: StateFlow<String> =
        _selectedMonth.asStateFlow()

    val report: StateFlow<MonthlyReportUiState> =
        selectedMonth
            .flatMapLatest { monthKey ->
                val currentRange = getMonthRange(monthKey)
                val previousMonthKey = getPreviousMonthKey(monthKey)
                val previousRange = getMonthRange(previousMonthKey)

                val currentSummaryFlow =
                    transactionRepository.getMonthlyTransactionSummary(
                        startDate = currentRange.first,
                        endDate = currentRange.second
                    )

                val previousSummaryFlow =
                    transactionRepository.getMonthlyTransactionSummary(
                        startDate = previousRange.first,
                        endDate = previousRange.second
                    )

                val categoryFlow =
                    transactionRepository.getCategoryTransactionSummary(
                        startDate = currentRange.first,
                        endDate = currentRange.second,
                        type = "EXPENSE"
                    )

                combine(
                    currentSummaryFlow,
                    previousSummaryFlow,
                    categoryFlow
                ) { current, previous, categories ->

                    val currentData = current.firstOrNull()
                    val previousData = previous.firstOrNull()

                    MonthlyReportUiState(
                        monthKey = monthKey,
                        monthLabel = formatMonthLabel(monthKey),
                        totalIncome = currentData?.totalIncome ?: 0L,
                        totalExpense = currentData?.totalExpense ?: 0L,
                        transactionCount = currentData?.transactionCount ?: 0,
                        previousIncome = previousData?.totalIncome ?: 0L,
                        previousExpense = previousData?.totalExpense ?: 0L,
                        previousTransactionCount =
                            previousData?.transactionCount ?: 0,
                        categoryExpenses = categories
                            .sortedByDescending { it.totalAmount }
                    )
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = MonthlyReportUiState(
                    monthKey = getCurrentMonthKey(),
                    monthLabel = formatMonthLabel(getCurrentMonthKey())
                )
            )

    fun goToPreviousMonth() {
        _selectedMonth.value =
            getPreviousMonthKey(_selectedMonth.value)
    }

    fun goToNextMonth() {
        val currentSelection = _selectedMonth.value
        val currentMonth = getCurrentMonthKey()

        val nextMonth = getNextMonthKey(currentSelection)

        if (nextMonth <= currentMonth) {
            _selectedMonth.value = nextMonth
        }
    }

    fun selectMonth(monthKey: String) {
        if (monthKey <= getCurrentMonthKey()) {
            _selectedMonth.value = monthKey
        }
    }

    private fun getCurrentMonthKey(): String {
        val formatter = SimpleDateFormat("yyyy-MM", Locale.US)
        return formatter.format(Date())
    }

    private fun getPreviousMonthKey(monthKey: String): String {
        val calendar = getCalendarFromMonthKey(monthKey)
        calendar.add(Calendar.MONTH, -1)
        return formatMonthKey(calendar)
    }

    private fun getNextMonthKey(monthKey: String): String {
        val calendar = getCalendarFromMonthKey(monthKey)
        calendar.add(Calendar.MONTH, 1)
        return formatMonthKey(calendar)
    }

    private fun getMonthRange(monthKey: String): Pair<Long, Long> {
        val calendar = getCalendarFromMonthKey(monthKey)

        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        val startDate = calendar.timeInMillis

        calendar.add(Calendar.MONTH, 1)
        calendar.add(Calendar.MILLISECOND, -1)

        val endDate = calendar.timeInMillis

        return Pair(startDate, endDate)
    }

    private fun getCalendarFromMonthKey(monthKey: String): Calendar {
        val parts = monthKey.split("-")
        val year = parts[0].toInt()
        val month = parts[1].toInt()

        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    private fun formatMonthKey(calendar: Calendar): String {
        val formatter = SimpleDateFormat("yyyy-MM", Locale.US)
        return formatter.format(calendar.time)
    }

    private fun formatMonthLabel(monthKey: String): String {
        val calendar = getCalendarFromMonthKey(monthKey)
        val formatter = SimpleDateFormat(
            "MMMM yyyy",
            Locale.forLanguageTag("id-ID")
        )
        return formatter.format(calendar.time)
    }
}

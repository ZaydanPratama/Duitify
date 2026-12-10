
package com.example.duitify.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duitify.data.local.entity.CategoryEntity
import com.example.duitify.data.local.entity.TransactionEntity
import com.example.duitify.data.repository.CategoryRepository
import com.example.duitify.data.repository.TransactionRepository
import com.example.duitify.ui.components.CategoryIconKey
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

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
        repository.getRecentTransactions(5).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // ==========================================
    // RINGKASAN KEUANGAN
    // ==========================================

    private fun getCurrentMonthRange(): Pair<Long, Long> {
        val calendar = Calendar.getInstance()

        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        val startDate = calendar.timeInMillis

        calendar.add(Calendar.MONTH, 1)
        calendar.add(Calendar.MILLISECOND, -1)

        return Pair(startDate, calendar.timeInMillis)
    }

    private val currentMonthRange = getCurrentMonthRange()

    val monthlyIncome: StateFlow<Long> =
        repository.getTotalIncome(
            currentMonthRange.first,
            currentMonthRange.second
        ).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0L
        )

    val monthlyExpense: StateFlow<Long> =
        repository.getTotalExpense(
            currentMonthRange.first,
            currentMonthRange.second
        ).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0L
        )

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

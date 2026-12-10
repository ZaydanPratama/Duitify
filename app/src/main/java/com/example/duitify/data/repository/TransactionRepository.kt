
package com.example.duitify.data.repository

import com.example.duitify.data.local.dao.TransactionDao
import com.example.duitify.data.local.entity.TransactionEntity
import com.example.duitify.data.local.model.CategoryTransactionSummary
import com.example.duitify.data.local.model.MonthlyTransactionSummary
import kotlinx.coroutines.flow.Flow

class TransactionRepository(
    private val transactionDao: TransactionDao
) {

    // Mengambil seluruh transaksi
    fun getAllTransactions(): Flow<List<TransactionEntity>> {
        return transactionDao.getAllTransactions()
    }

    // Mengambil transaksi berdasarkan ID
    suspend fun getTransactionById(transactionId: Long): TransactionEntity? {
        return transactionDao.getTransactionById(transactionId)
    }

    // Mengambil transaksi berdasarkan jenis
    fun getTransactionsByType(type: String): Flow<List<TransactionEntity>> {
        return transactionDao.getTransactionsByType(type)
    }

    // Mengambil transaksi berdasarkan kategori
    fun getTransactionsByCategory(categoryId: Long): Flow<List<TransactionEntity>> {
        return transactionDao.getTransactionsByCategory(categoryId)
    }

    // Mengambil transaksi berdasarkan rentang tanggal
    fun getTransactionsByDateRange(
        startDate: Long,
        endDate: Long
    ): Flow<List<TransactionEntity>> {
        return transactionDao.getTransactionsByDateRange(startDate, endDate)
    }

    // Mengambil transaksi terbaru
    fun getRecentTransactions(limit: Int): Flow<List<TransactionEntity>> {
        return transactionDao.getRecentTransactions(limit)
    }

    // Menghitung total pemasukan dalam rentang tanggal
    fun getTotalIncome(startDate: Long, endDate: Long): Flow<Long> {
        return transactionDao.getTotalIncome(startDate, endDate)
    }

    // Menghitung total pengeluaran dalam rentang tanggal
    fun getTotalExpense(startDate: Long, endDate: Long): Flow<Long> {
        return transactionDao.getTotalExpense(startDate, endDate)
    }

    // Menghitung seluruh pemasukan
    fun getAllTimeIncome(): Flow<Long> {
        return transactionDao.getAllTimeIncome()
    }

    // Menghitung seluruh pengeluaran
    fun getAllTimeExpense(): Flow<Long> {
        return transactionDao.getAllTimeExpense()
    }

    // Mencari dan memfilter transaksi
    fun searchAndFilterTransactions(
        type: String? = null,
        categoryId: Long? = null,
        startDate: Long? = null,
        endDate: Long? = null,
        keyword: String? = null
    ): Flow<List<TransactionEntity>> {
        return transactionDao.searchAndFilterTransactions(
            type = type,
            categoryId = categoryId,
            startDate = startDate,
            endDate = endDate,
            keyword = keyword
        )
    }

    // Mengambil ringkasan transaksi per bulan
    fun getMonthlyTransactionSummary(
        startDate: Long? = null,
        endDate: Long? = null
    ): Flow<List<MonthlyTransactionSummary>> {
        return transactionDao.getMonthlyTransactionSummary(
            startDate = startDate,
            endDate = endDate
        )
    }

    // Mengambil ringkasan transaksi per kategori
    fun getCategoryTransactionSummary(
        startDate: Long? = null,
        endDate: Long? = null,
        type: String? = null
    ): Flow<List<CategoryTransactionSummary>> {
        return transactionDao.getCategoryTransactionSummary(
            startDate = startDate,
            endDate = endDate,
            type = type
        )
    }

    // Menambahkan transaksi
    suspend fun insertTransaction(transaction: TransactionEntity): Long {
        return transactionDao.insertTransaction(transaction)
    }

    // Mengubah transaksi
    suspend fun updateTransaction(transaction: TransactionEntity) {
        transactionDao.updateTransaction(transaction)
    }

    // Menghapus transaksi
    suspend fun deleteTransaction(transaction: TransactionEntity) {
        transactionDao.deleteTransaction(transaction)
    }
}

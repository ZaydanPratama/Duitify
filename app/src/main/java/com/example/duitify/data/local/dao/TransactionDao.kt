
package com.example.duitify.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.duitify.data.local.entity.TransactionEntity
import com.example.duitify.data.local.model.CategoryTransactionSummary
import com.example.duitify.data.local.model.MonthlyTransactionSummary
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    // Mengambil seluruh transaksi, terbaru di urutan pertama
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    // Mengambil transaksi berdasarkan ID
    @Query("SELECT * FROM transactions WHERE id = :transactionId")
    suspend fun getTransactionById(
        transactionId: Long
    ): TransactionEntity?

    // Mengambil transaksi berdasarkan jenis
    @Query(
        "SELECT * FROM transactions " +
        "WHERE type = :type ORDER BY date DESC"
    )
    fun getTransactionsByType(
        type: String
    ): Flow<List<TransactionEntity>>

    // Mengambil transaksi berdasarkan kategori
    @Query(
        "SELECT * FROM transactions " +
        "WHERE categoryId = :categoryId ORDER BY date DESC"
    )
    fun getTransactionsByCategory(
        categoryId: Long
    ): Flow<List<TransactionEntity>>

    // Mengambil transaksi berdasarkan rentang tanggal
    @Query(
        "SELECT * FROM transactions " +
        "WHERE date BETWEEN :startDate AND :endDate " +
        "ORDER BY date DESC"
    )
    fun getTransactionsByDateRange(
        startDate: Long,
        endDate: Long
    ): Flow<List<TransactionEntity>>

    // Mengambil transaksi terbaru dengan batas jumlah tertentu
    @Query(
        "SELECT * FROM transactions " +
        "ORDER BY date DESC LIMIT :limit"
    )
    fun getRecentTransactions(
        limit: Int
    ): Flow<List<TransactionEntity>>

    // Menghitung total pemasukan dalam rentang tanggal
    @Query(
        "SELECT COALESCE(SUM(amount), 0) FROM transactions " +
        "WHERE type = 'INCOME' AND date BETWEEN :startDate AND :endDate"
    )
    fun getTotalIncome(
        startDate: Long,
        endDate: Long
    ): Flow<Long>

    // Menghitung total pengeluaran dalam rentang tanggal
    @Query(
        "SELECT COALESCE(SUM(amount), 0) FROM transactions " +
        "WHERE type = 'EXPENSE' AND date BETWEEN :startDate AND :endDate"
    )
    fun getTotalExpense(
        startDate: Long,
        endDate: Long
    ): Flow<Long>

    // Menghitung seluruh pemasukan
    @Query(
        "SELECT COALESCE(SUM(amount), 0) FROM transactions " +
        "WHERE type = 'INCOME'"
    )
    fun getAllTimeIncome(): Flow<Long>

    // Menghitung seluruh pengeluaran
    @Query(
        "SELECT COALESCE(SUM(amount), 0) FROM transactions " +
        "WHERE type = 'EXPENSE'"
    )
    fun getAllTimeExpense(): Flow<Long>

    // Mengambil transaksi berdasarkan beberapa filter sekaligus
    @Query(
        """
        SELECT * FROM transactions
        WHERE (:type IS NULL OR type = :type)
        AND (:categoryId IS NULL OR categoryId = :categoryId)
        AND (:startDate IS NULL OR date >= :startDate)
        AND (:endDate IS NULL OR date <= :endDate)
        AND (
            :keyword IS NULL
            OR :keyword = ''
            OR title LIKE '%' || :keyword || '%'
            OR COALESCE(note, '') LIKE '%' || :keyword || '%'
        )
        ORDER BY date DESC
        """
    )
    fun searchAndFilterTransactions(
        type: String?,
        categoryId: Long?,
        startDate: Long?,
        endDate: Long?,
        keyword: String?
    ): Flow<List<TransactionEntity>>

    // Mengambil ringkasan pemasukan dan pengeluaran per bulan
    @Query(
        """
        SELECT
            strftime(
                '%Y-%m',
                date / 1000,
                'unixepoch',
                'localtime'
            ) AS monthKey,
            COALESCE(
                SUM(CASE WHEN type = 'INCOME' THEN amount ELSE 0 END),
                0
            ) AS totalIncome,
            COALESCE(
                SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END),
                0
            ) AS totalExpense,
            COUNT(*) AS transactionCount
        FROM transactions
        WHERE (:startDate IS NULL OR date >= :startDate)
        AND (:endDate IS NULL OR date <= :endDate)
        GROUP BY monthKey
        ORDER BY monthKey ASC
        """
    )
    fun getMonthlyTransactionSummary(
        startDate: Long?,
        endDate: Long?
    ): Flow<List<MonthlyTransactionSummary>>

    // Mengambil ringkasan transaksi berdasarkan kategori
    @Query(
        """
        SELECT
            c.id AS categoryId,
            c.name AS categoryName,
            t.type AS type,
            COALESCE(SUM(t.amount), 0) AS totalAmount,
            COUNT(t.id) AS transactionCount
        FROM transactions AS t
        INNER JOIN categories AS c
            ON t.categoryId = c.id
        WHERE (:startDate IS NULL OR t.date >= :startDate)
        AND (:endDate IS NULL OR t.date <= :endDate)
        AND (:type IS NULL OR t.type = :type)
        GROUP BY c.id, c.name, t.type
        ORDER BY totalAmount DESC
        """
    )
    fun getCategoryTransactionSummary(
        startDate: Long?,
        endDate: Long?,
        type: String?
    ): Flow<List<CategoryTransactionSummary>>

    // Menambahkan transaksi
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransaction(
        transaction: TransactionEntity
    ): Long

    // Mengubah transaksi
    @Update
    suspend fun updateTransaction(
        transaction: TransactionEntity
    )

    // Menghapus transaksi
    @Delete
    suspend fun deleteTransaction(
        transaction: TransactionEntity
    )
}

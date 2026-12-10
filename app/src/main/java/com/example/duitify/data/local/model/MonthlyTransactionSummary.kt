package com.example.duitify.data.local.model

data class MonthlyTransactionSummary(
    val monthKey: String,
    val totalIncome: Long,
    val totalExpense: Long,
    val transactionCount: Int
)
package com.example.duitify.data.local.model

data class CategoryTransactionSummary(
    val categoryId: Long,
    val categoryName: String,
    val type: String,
    val totalAmount: Long,
    val transactionCount: Int
)
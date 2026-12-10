
package com.example.duitify.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["categoryId"]),
        Index(value = ["type", "date"])
    ]
)
data class TransactionEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val title: String,

    val amount: Long,

    // INCOME atau EXPENSE
    val type: String,

    val categoryId: Long,

    // Waktu transaksi dalam Unix timestamp (milliseconds)
    val date: Long = System.currentTimeMillis(),

    val note: String? = null
)

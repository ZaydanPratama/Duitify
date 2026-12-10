
package com.example.duitify.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Work
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Kunci ikon yang disimpan ke dalam CategoryEntity.
 * Gunakan kunci yang sama di seluruh aplikasi.
 */
object CategoryIconKey {
    const val WORK = "work"
    const val SAVINGS = "savings"
    const val SCHOOL = "school"
    const val SHOPPING = "shopping"
    const val MOVIE = "movie"
    const val RECEIPT = "receipt"
    const val PAYMENTS = "payments"
}

/**
 * Mengambil ImageVector berdasarkan kunci ikon kategori.
 */
fun getCategoryIcon(iconKey: String): ImageVector {
    return when (iconKey.lowercase()) {
        CategoryIconKey.WORK -> Icons.Outlined.Work
        CategoryIconKey.SAVINGS -> Icons.Outlined.Savings
        CategoryIconKey.SCHOOL -> Icons.Outlined.School
        CategoryIconKey.SHOPPING -> Icons.Outlined.ShoppingBag
        CategoryIconKey.MOVIE -> Icons.Outlined.Movie
        CategoryIconKey.RECEIPT -> Icons.AutoMirrored.Outlined.ReceiptLong
        CategoryIconKey.PAYMENTS -> Icons.Outlined.Payments
        else -> Icons.Outlined.Payments
    }
}

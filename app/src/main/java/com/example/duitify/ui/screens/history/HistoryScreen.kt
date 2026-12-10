
package com.example.duitify.ui.screens.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import com.example.duitify.ui.components.LocalizedText as Text
import com.example.duitify.ui.components.localizedString
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.duitify.data.local.entity.TransactionEntity
import com.example.duitify.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PrimaryGreen: Color @Composable get() = MaterialTheme.colorScheme.primary
private val DarkGreen: Color @Composable get() = MaterialTheme.colorScheme.secondary
private val LightGreen: Color @Composable get() = MaterialTheme.colorScheme.secondaryContainer
private val BackgroundColor: Color @Composable get() = MaterialTheme.colorScheme.background
private val TextPrimary: Color @Composable get() = MaterialTheme.colorScheme.onSurface
private val TextSecondary: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
private val ExpenseRed: Color @Composable get() = MaterialTheme.colorScheme.error
private val LightRed: Color @Composable get() = MaterialTheme.colorScheme.errorContainer
private val BorderColor: Color @Composable get() = MaterialTheme.colorScheme.outlineVariant

private enum class HistoryFilter(val label: String) {
    ALL("Semua"),
    INCOME("Pemasukan"),
    EXPENSE("Pengeluaran")
}

@Composable
fun HistoryScreen(
    transactions: List<TransactionEntity>,
    onManageCategories: () -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    currency: String = "IDR"
) {
    var selectedFilter by remember {
        mutableStateOf(HistoryFilter.ALL)
    }

    var searchQuery by remember {
        mutableStateOf("")
    }

    val sortedTransactions = transactions.sortedByDescending {
        it.date
    }

    val filteredTransactions = sortedTransactions.filter { transaction ->
        val matchesFilter = when (selectedFilter) {
            HistoryFilter.ALL -> true
            HistoryFilter.INCOME -> transaction.type == "INCOME"
            HistoryFilter.EXPENSE -> transaction.type == "EXPENSE"
        }

        val matchesSearch = transaction.title.contains(
            searchQuery.trim(),
            ignoreCase = true
        )

        matchesFilter && matchesSearch
    }

    val totalIncome = filteredTransactions
        .filter { it.type == "INCOME" }
        .sumOf { it.amount }

    val totalExpense = filteredTransactions
        .filter { it.type == "EXPENSE" }
        .sumOf { it.amount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .padding(horizontal = 20.dp)
            .padding(top = 42.dp, bottom = 12.dp)
    ) {

        Text(
            text = "Riwayat Transaksi",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Text(
            text = "Pantau seluruh aktivitas keuanganmu.",
            fontSize = 13.sp,
            color = TextSecondary,
            modifier = Modifier.padding(top = 5.dp)
        )

        Spacer(modifier = Modifier.height(22.dp))

        SummaryCard(
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            currency = currency
        )

        Spacer(modifier = Modifier.height(14.dp))

        ManageCategoriesCard(
            onClick = onManageCategories
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            placeholder = {
                Text(
                    text = "Cari transaksi...",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            },
            leadingIcon = {
                Text(
                    text = "⌕",
                    fontSize = 25.sp,
                    color = TextSecondary
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryGreen,
                unfocusedBorderColor = BorderColor,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HistoryFilter.entries.forEach { filter ->
                FilterChip(
                    label = filter.label,
                    selected = selectedFilter == filter,
                    onClick = {
                        selectedFilter = filter
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (filteredTransactions.isEmpty()) {

            EmptyHistoryState(
                hasTransactions = transactions.isNotEmpty(),
                searchQuery = searchQuery
            )

        } else {

            val groupedTransactions = filteredTransactions.groupBy {
                formatTransactionDate(it.date)
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                groupedTransactions.forEach { (date, dailyTransactions) ->

                    item {
                        Text(
                            text = date,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }

                    items(
                        items = dailyTransactions,
                        key = { it.id }
                    ) { transaction ->

                        TransactionHistoryItem(
                            transaction = transaction,
                            currency = currency,
                            onClick = {
                                onTransactionClick(transaction)
                            }
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

// SUMMARY CARD
@Composable
private fun SummaryCard(
    totalIncome: Long,
    totalExpense: Long,
    currency: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Ringkasan Transaksi",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        text = "↑ Pemasukan",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    Text(
                        text = CurrencyFormatter.format(totalIncome, currency),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        text = "↓ Pengeluaran",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    Text(
                        text = CurrencyFormatter.format(totalExpense, currency),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ExpenseRed
                    )
                }
            }
        }
    }
}

// MANAGE CATEGORIES CARD
@Composable
private fun ManageCategoriesCard(
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(LightGreen, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Category,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(23.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Kelola Kategori",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Text(
                    text = "Atur kategori pemasukan dan pengeluaran",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = localizedString("Open categories"),
                tint = TextSecondary
            )
        }
    }
}

// FILTER CHIP
@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) PrimaryGreen else MaterialTheme.colorScheme.surface,
        border = if (selected) null else androidx.compose.foundation.BorderStroke(
            1.dp,
            BorderColor
        )
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    TextSecondary
                }
            )
        }
    }
}

// TRANSACTION ITEM
@Composable
private fun TransactionHistoryItem(
    transaction: TransactionEntity,
    currency: String,
    onClick: () -> Unit
) {
    val isIncome = transaction.type == "INCOME"

    val accentColor = if (isIncome) {
        PrimaryGreen
    } else {
        ExpenseRed
    }

    val backgroundColor = if (isIncome) {
        LightGreen
    } else {
        LightRed
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(backgroundColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isIncome) "↑" else "↓",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = transaction.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Text(
                    text = formatTransactionTime(transaction.date),
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            Text(
                text = (if (isIncome) "+" else "-") +
                    CurrencyFormatter.format(transaction.amount, currency),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
        }
    }
}

// EMPTY STATE
@Composable
private fun EmptyHistoryState(
    hasTransactions: Boolean,
    searchQuery: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 45.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "📋",
                fontSize = 42.sp
            )

            Text(
                text = when {
                    searchQuery.isNotBlank() ->
                        "Transaksi tidak ditemukan"

                    hasTransactions ->
                        "Tidak ada transaksi yang sesuai"

                    else ->
                        "Belum ada transaksi"
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Text(
                text = when {
                    searchQuery.isNotBlank() ->
                        "Coba gunakan kata kunci lainnya."

                    hasTransactions ->
                        "Coba pilih filter transaksi yang lain."

                    else ->
                        "Transaksi yang kamu tambahkan akan muncul di sini."
                },
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}

// FORMAT TANGGAL
private fun formatTransactionDate(timestamp: Long): String {
    val formatter = SimpleDateFormat(
        "EEEE, dd MMMM yyyy",
        Locale("id", "ID")
    )

    return formatter.format(Date(timestamp))
}

// FORMAT JAM
private fun formatTransactionTime(timestamp: Long): String {
    val formatter = SimpleDateFormat(
        "HH:mm",
        Locale("id", "ID")
    )

    return formatter.format(Date(timestamp))
}

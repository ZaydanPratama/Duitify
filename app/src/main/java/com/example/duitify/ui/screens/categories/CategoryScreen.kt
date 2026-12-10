
package com.example.duitify.ui.screens.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.duitify.ui.components.LocalizedText as Text
import com.example.duitify.ui.components.localizedString
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.duitify.data.local.entity.CategoryEntity
import com.example.duitify.data.local.entity.TransactionEntity
import com.example.duitify.ui.components.getCategoryIcon
import com.example.duitify.util.CurrencyFormatter

private val CategoryGreen: Color @Composable get() = MaterialTheme.colorScheme.primary
private val LightGreen: Color @Composable get() = MaterialTheme.colorScheme.secondaryContainer
private val ExpenseRed: Color @Composable get() = MaterialTheme.colorScheme.error
private val SoftRed: Color @Composable get() = MaterialTheme.colorScheme.errorContainer
private val TextDark: Color @Composable get() = MaterialTheme.colorScheme.onSurface
private val TextGray: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

@Composable
fun CategoryScreen(
    categories: List<CategoryEntity>,
    transactions: List<TransactionEntity>,
    onBack: () -> Unit,
    currency: String = "IDR"
) {
    var selectedType by remember {
        mutableStateOf("EXPENSE")
    }

    var selectedCategory by remember {
        mutableStateOf<CategoryEntity?>(null)
    }

    val incomeCategories = categories.filter {
        it.type == "INCOME"
    }

    val expenseCategories = categories.filter {
        it.type == "EXPENSE"
    }

    val totalIncome = transactions
        .filter { it.type == "INCOME" }
        .sumOf { it.amount }

    val totalExpense = transactions
        .filter { it.type == "EXPENSE" }
        .sumOf { it.amount }

    val displayedCategories = if (selectedType == "INCOME") {
        incomeCategories
    } else {
        expenseCategories
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .size(42.dp)
                    .clickable { onBack() },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = localizedString("Back"),
                        tint = TextDark
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
            ) {
                Text(
                    text = "Kelola Kategori",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )

                Text(
                    text = "Atur kategori keuanganmu",
                    fontSize = 12.sp,
                    color = TextGray
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 4.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // SUMMARY
            item {
                CategorySummaryCard(
                    totalIncome = totalIncome,
                    totalExpense = totalExpense,
                    incomeCount = incomeCategories.size,
                    expenseCount = expenseCategories.size,
                    currency = currency
                )
            }

            // SECTION TITLE
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Kategori Transaksi",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )

                    Text(
                        text = "Pilih kategori untuk melihat detailnya",
                        fontSize = 12.sp,
                        color = TextGray
                    )
                }
            }

            // CATEGORY TYPE SELECTOR
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant,
                            RoundedCornerShape(14.dp)
                        )
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    CategoryTypeTab(
                        title = "Pengeluaran",
                        icon = Icons.Outlined.TrendingDown,
                        selected = selectedType == "EXPENSE",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            selectedType = "EXPENSE"
                        }
                    )

                    CategoryTypeTab(
                        title = "Pemasukan",
                        icon = Icons.Outlined.TrendingUp,
                        selected = selectedType == "INCOME",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            selectedType = "INCOME"
                        }
                    )
                }
            }

            // CATEGORY LIST
            if (displayedCategories.isEmpty()) {
                item {
                    EmptyCategoryState(
                        isIncome = selectedType == "INCOME"
                    )
                }
            } else {
                items(
                    items = displayedCategories,
                    key = { it.id }
                ) { category ->

                    val categoryTransactions = transactions.filter {
                        it.categoryId == category.id
                    }

                    val categoryTotal = categoryTransactions.sumOf {
                        it.amount
                    }

                    CategoryItemCard(
                        category = category,
                        total = categoryTotal,
                        transactionCount = categoryTransactions.size,
                        currency = currency,
                        onClick = {
                            selectedCategory = category
                        }
                    )
                }
            }
        }
    }

    // CATEGORY DETAIL DIALOG
    selectedCategory?.let { category ->

        val categoryTransactions = transactions.filter {
            it.categoryId == category.id
        }

        val categoryTotal = categoryTransactions.sumOf {
            it.amount
        }

        CategoryDetailDialog(
            category = category,
            total = categoryTotal,
            transactionCount = categoryTransactions.size,
            currency = currency,
            onDismiss = {
                selectedCategory = null
            }
        )
    }
}

@Composable
private fun CategorySummaryCard(
    totalIncome: Long,
    totalExpense: Long,
    incomeCount: Int,
    expenseCount: Int,
    currency: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = CategoryGreen
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Category,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(9.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 11.dp)
                ) {
                    Text(
                        text = "Ringkasan Kategori",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )

                    Text(
                        text = "${incomeCount + expenseCount} kategori tersedia",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryAmountItem(
                    title = "Total Pemasukan",
                    amount = totalIncome,
                    currency = currency,
                    modifier = Modifier.weight(1f)
                )

                SummaryAmountItem(
                    title = "Total Pengeluaran",
                    amount = totalExpense,
                    currency = currency,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SummaryAmountItem(
    title: String,
    amount: Long,
    currency: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(
                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.13f),
                RoundedCornerShape(14.dp)
            )
            .padding(12.dp)
    ) {
        Text(
            text = title,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
        )

        Text(
            text = CurrencyFormatter.format(amount, currency),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.padding(top = 7.dp)
        )
    }
}

@Composable
private fun CategoryTypeTab(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable {
            onClick()
        },
        shape = RoundedCornerShape(11.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        shadowElevation = if (selected) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 8.dp,
                vertical = 12.dp
            ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
                tint = if (selected) CategoryGreen else TextGray
            )

            Spacer(Modifier.width(6.dp))

            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = if (selected) {
                    FontWeight.Bold
                } else {
                    FontWeight.Medium
                },
                color = if (selected) CategoryGreen else TextGray
            )
        }
    }
}

@Composable
private fun CategoryItemCard(
    category: CategoryEntity,
    total: Long,
    transactionCount: Int,
    currency: String,
    onClick: () -> Unit
) {
    val isIncome = category.type == "INCOME"

    val accentColor = if (isIncome) CategoryGreen else ExpenseRed
    val iconBackground = if (isIncome) LightGreen else SoftRed

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(17.dp),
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
                .padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(14.dp),
                color = iconBackground
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = getCategoryIcon(category.icon),
                        contentDescription = category.name,
                        tint = accentColor,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 13.dp)
            ) {
                Text(
                    text = category.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDark
                )

                Text(
                    text = "$transactionCount transaksi",
                    fontSize = 11.sp,
                    color = TextGray,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = CurrencyFormatter.format(total, currency),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )

                Text(
                    text = "Lihat detail",
                    fontSize = 10.sp,
                    color = TextGray,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyCategoryState(
    isIncome: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 42.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = LightGreen
        ) {
            Icon(
                imageVector = Icons.Outlined.ReceiptLong,
                contentDescription = null,
                tint = CategoryGreen,
                modifier = Modifier
                    .padding(18.dp)
                    .size(30.dp)
            )
        }

        Text(
            text = if (isIncome) {
                "Belum ada kategori pemasukan"
            } else {
                "Belum ada kategori pengeluaran"
            },
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextDark
        )

        Text(
            text = "Kategori akan muncul setelah tersedia.",
            fontSize = 12.sp,
            color = TextGray
        )
    }
}

@Composable
private fun CategoryDetailDialog(
    category: CategoryEntity,
    total: Long,
    transactionCount: Int,
    currency: String,
    onDismiss: () -> Unit
) {
    val isIncome = category.type == "INCOME"
    val accentColor = if (isIncome) CategoryGreen else ExpenseRed

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Surface(
                shape = RoundedCornerShape(15.dp),
                color = if (isIncome) LightGreen else SoftRed
            ) {
                Icon(
                    imageVector = getCategoryIcon(category.icon),
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier
                        .padding(15.dp)
                        .size(28.dp)
                )
            }
        },
        title = {
            Text(
                text = category.name,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Total nominal transaksi",
                    fontSize = 12.sp,
                    color = TextGray
                )

                Text(
                    text = CurrencyFormatter.format(total, currency),
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )

                Text(
                    text = "$transactionCount transaksi tercatat",
                    fontSize = 11.sp,
                    color = TextGray
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Done",
                    color = CategoryGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

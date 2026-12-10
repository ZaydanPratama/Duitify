
package com.example.duitify.ui.screens.report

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.duitify.ui.components.LocalizedText as Text
import com.example.duitify.ui.components.localizedString
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.duitify.util.CurrencyFormatter
import com.example.duitify.viewmodel.MonthlyReportUiState
import java.util.Locale

private val ReportGreen: Color @Composable get() = MaterialTheme.colorScheme.primary
private val ReportDarkGreen: Color @Composable get() = MaterialTheme.colorScheme.secondary
private val ReportLightGreen: Color @Composable get() = MaterialTheme.colorScheme.secondaryContainer
private val ReportBackground: Color @Composable get() = MaterialTheme.colorScheme.background
private val ReportText: Color @Composable get() = MaterialTheme.colorScheme.onSurface
private val ReportSecondary: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
private val ReportRed: Color @Composable get() = MaterialTheme.colorScheme.error
private val ReportLightRed: Color @Composable get() = MaterialTheme.colorScheme.errorContainer

@Composable
fun MonthlyReportScreen(
    report: MonthlyReportUiState,
    onBack: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    currency: String = "IDR"
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ReportBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 20.dp, bottom = 28.dp)
    ) {
        // HEADER
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = localizedString("Back"),
                    tint = ReportText
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Monthly Report",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReportText
                )

                Text(
                    text = "Your financial overview",
                    fontSize = 12.sp,
                    color = ReportSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // MONTH SELECTOR
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onPreviousMonth) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = localizedString("Previous month"),
                        tint = ReportText
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = report.monthLabel,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReportText
                    )

                    Text(
                        text = "Monthly overview",
                        fontSize = 11.sp,
                        color = ReportSecondary
                    )
                }

                val canGoNext = report.monthKey < getCurrentMonthKey()

                IconButton(
                    onClick = onNextMonth,
                    enabled = canGoNext
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = localizedString("Next month"),
                        tint = if (canGoNext) {
                            ReportText
                        } else {
                            ReportSecondary.copy(alpha = 0.3f)
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // NET BALANCE
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = ReportDarkGreen
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            ) {
                Text(
                    text = "Net Balance",
                    color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f),
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = CurrencyFormatter.format(report.balance, currency),
                    color = MaterialTheme.colorScheme.onSecondary,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.15f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = when {
                            report.balance > 0L ->
                                "Pemasukan lebih besar dari pengeluaran"

                            report.balance < 0L ->
                                "Pengeluaran lebih besar dari pemasukan"

                            else ->
                                "Pemasukan dan pengeluaran seimbang"
                        },
                        color = MaterialTheme.colorScheme.onSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // INCOME AND EXPENSE
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryCard(
                title = "Income",
                amount = report.totalIncome,
                color = ReportGreen,
                currency = currency,
                modifier = Modifier.weight(1f)
            )

            SummaryCard(
                title = "Expense",
                amount = report.totalExpense,
                color = ReportRed,
                currency = currency,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // TRANSACTION COUNT
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Total Transactions",
                        fontSize = 13.sp,
                        color = ReportSecondary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "${report.transactionCount} transactions",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReportText
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = ReportLightGreen
                ) {
                    Text(
                        text = report.transactionCount.toString(),
                        modifier = Modifier.padding(13.dp),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // MONTHLY COMPARISON
        SectionTitle(
            title = "Monthly Comparison",
            subtitle = "Compared to previous month"
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                ComparisonItem(
                    title = "Income",
                    current = report.totalIncome,
                    previous = report.previousIncome,
                    positiveIsGood = true,
                    color = ReportGreen,
                    currency = currency
                )

                ComparisonItem(
                    title = "Expense",
                    current = report.totalExpense,
                    previous = report.previousExpense,
                    positiveIsGood = false,
                    color = ReportRed,
                    currency = currency
                )

                ComparisonItem(
                    title = "Net Balance",
                    current = report.balance,
                    previous = report.previousBalance,
                    positiveIsGood = true,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    currency = currency
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // TOP SPENDING CATEGORY
        SectionTitle(
            title = "Top Spending Category",
            subtitle = "Your biggest expense this month"
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            val topCategory = report.topExpenseCategory
            val totalExpense = report.totalExpense

            if (topCategory == null || totalExpense <= 0L) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Belum ada pengeluaran",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ReportText
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Kategori pengeluaran akan muncul di sini.",
                        fontSize = 12.sp,
                        color = ReportSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ReportLightGreen
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                modifier = Modifier
                                    .padding(12.dp)
                                    .size(24.dp),
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = topCategory.categoryName,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = ReportText
                            )

                            Text(
                                text = "${topCategory.transactionCount} transactions",
                                fontSize = 11.sp,
                                color = ReportSecondary
                            )
                        }

                        Text(
                            text = CurrencyFormatter.format(
                                topCategory.totalAmount,
                                currency
                            ),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReportText
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    val percentage =
                        topCategory.totalAmount.toFloat() /
                            totalExpense.toFloat()

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                CircleShape
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(
                                    percentage.coerceIn(0f, 1f)
                                )
                                .height(9.dp)
                                .background(
                                    ReportGreen,
                                    CircleShape
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${(percentage * 100).toInt()}% dari total pengeluaran",
                        fontSize = 11.sp,
                        color = ReportSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // FINANCIAL INSIGHT
        SectionTitle(
            title = "Financial Insight",
            subtitle = "A little reflection on your finances"
        )

        Spacer(modifier = Modifier.height(12.dp))

        FinancialInsightCard(report = report)

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun SummaryCard(
    title: String,
    amount: Long,
    color: Color,
    currency: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .background(color, CircleShape)
                )

                Spacer(modifier = Modifier.width(7.dp))

                Text(
                    text = title,
                    fontSize = 12.sp,
                    color = ReportSecondary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = CurrencyFormatter.format(amount, currency),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = ReportText
            )
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    subtitle: String
) {
    Column {
        Text(
            text = title,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = ReportText
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = subtitle,
            fontSize = 11.sp,
            color = ReportSecondary
        )
    }
}

@Composable
private fun ComparisonItem(
    title: String,
    current: Long,
    previous: Long,
    positiveIsGood: Boolean,
    color: Color,
    currency: String
) {
    val difference = current - previous

    val percentage = if (previous == 0L) {
        null
    } else {
        difference.toDouble() / previous.toDouble() * 100.0
    }

    val isPositive = difference >= 0L

    val statusColor = when {
        difference == 0L -> ReportSecondary
        isPositive == positiveIsGood -> ReportGreen
        else -> ReportRed
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = ReportText
            )

            Text(
                text = percentage?.let {
                    "${if (isPositive) "+" else ""}${it.toInt()}%"
                } ?: "Belum ada data",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = statusColor
            )
        }

        Text(
            text = CurrencyFormatter.format(current, currency),
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )

        Text(
            text = "Sebelumnya: ${
                CurrencyFormatter.format(previous, currency)
            }",
            fontSize = 11.sp,
            color = ReportSecondary
        )
    }
}

private data class FinancialInsightContent(
    val title: String,
    val description: String,
    val iconColor: Color,
    val backgroundColor: Color
)

@Composable
private fun FinancialInsightCard(
    report: MonthlyReportUiState
) {
    val insight = when {
        report.transactionCount == 0 -> {
            FinancialInsightContent(
                title = "Belum ada aktivitas keuangan",
                description = "Mulai catat pemasukan dan pengeluaranmu untuk mendapatkan insight keuangan bulanan.",
                iconColor = ReportSecondary,
                backgroundColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }

        report.balance > 0L -> {
            FinancialInsightContent(
                title = "Your finances look healthy!",
                description = "Pemasukanmu lebih besar daripada pengeluaran bulan ini. Pertahankan kebiasaan mengelola keuangan yang baik.",
                iconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                backgroundColor = ReportLightGreen
            )
        }

        report.balance < 0L -> {
            FinancialInsightContent(
                title = "Time to review your spending",
                description = "Pengeluaranmu lebih besar daripada pemasukan bulan ini. Coba evaluasi kembali pengeluaran agar keuangan lebih seimbang.",
                iconColor = ReportRed,
                backgroundColor = ReportLightRed
            )
        }

        else -> {
            FinancialInsightContent(
                title = "Your finances are balanced",
                description = "Total pemasukan dan pengeluaranmu sama pada bulan ini. Tetap pantau arus keuanganmu.",
                iconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                backgroundColor = ReportLightGreen
            )
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = insight.backgroundColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Lightbulb,
                contentDescription = null,
                tint = insight.iconColor,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = insight.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReportText
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = insight.description,
                    fontSize = 12.sp,
                    lineHeight = 19.sp,
                    color = ReportSecondary
                )
            }
        }
    }
}

private fun getCurrentMonthKey(): String {
    val formatter = java.text.SimpleDateFormat(
        "yyyy-MM",
        Locale.US
    )

    return formatter.format(java.util.Date())
}

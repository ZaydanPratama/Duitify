
package com.example.duitify.ui.screens.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import com.example.duitify.ui.components.LocalizedText as Text
import com.example.duitify.ui.components.localizedString
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.duitify.data.local.entity.TransactionEntity
import com.example.duitify.data.local.model.CategoryTransactionSummary
import com.example.duitify.util.CurrencyFormatter
import com.example.duitify.viewmodel.DailyCashFlow
import com.example.duitify.viewmodel.DashboardMonthSummary

// Duitify Color Palette
private val PrimaryGreen: Color @Composable get() = MaterialTheme.colorScheme.primary
private val DarkGreen: Color @Composable get() = MaterialTheme.colorScheme.secondary
private val LightGreen: Color @Composable get() = MaterialTheme.colorScheme.secondaryContainer
private val BackgroundColor: Color @Composable get() = MaterialTheme.colorScheme.background
private val TextPrimary: Color @Composable get() = MaterialTheme.colorScheme.onSurface
private val TextSecondary: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
private val AccentYellow: Color @Composable get() = MaterialTheme.colorScheme.tertiary
private val ExpenseRed: Color @Composable get() = MaterialTheme.colorScheme.error
private val LightRed: Color @Composable get() = MaterialTheme.colorScheme.errorContainer

@Composable
fun DashboardScreen(
    monthlyIncome: Long,
    monthlyExpense: Long,
    allTimeIncome: Long,
    allTimeExpense: Long,
    currency: String = "IDR",
    userName: String,
    recentTransactions: List<TransactionEntity>,
    weeklyCashFlow: List<DailyCashFlow>,
    dashboardMonthSummary: DashboardMonthSummary,
    onHistoryClick: () -> Unit,
    onCategoriesClick: () -> Unit,
    onStatisticsClick: () -> Unit,
    onMonthlyReportClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 52.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        DashboardHeader(userName)

        FinancialOverviewCard(
            monthlyIncome = monthlyIncome,
            monthlyExpense = monthlyExpense,
            allTimeIncome = allTimeIncome,
            allTimeExpense = allTimeExpense,
            currency = currency,
            weeklyCashFlow = weeklyCashFlow,
            onHistoryClick = onHistoryClick,
            onStatisticsClick = onStatisticsClick
        )

        DashboardSummarySections(
            currency = currency,
            recentTransactions = recentTransactions,
            topExpenseCategory = dashboardMonthSummary.topExpenseCategory,
            monthlyTransactionCount = dashboardMonthSummary.transactionCount,
            monthlyBalance = dashboardMonthSummary.balance,
            onHistoryClick = onHistoryClick,
            onCategoriesClick = onCategoriesClick,
            onStatisticsClick = onStatisticsClick,
            onMonthlyReportClick = onMonthlyReportClick
        )
    }
}

// HEADER
@Composable
private fun DashboardHeader(userName: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Hi, $userName",
                fontSize = 16.sp,
                color = TextSecondary
            )

            Text(
                text = "Welcome to Duitify!",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .padding(start = 8.dp)
                .size(44.dp)
                .background(LightGreen, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "D",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

// FINANCIAL OVERVIEW CARD
@Composable
private fun FinancialOverviewCard(
    monthlyIncome: Long,
    monthlyExpense: Long,
    allTimeIncome: Long,
    allTimeExpense: Long,
    currency: String,
    weeklyCashFlow: List<DailyCashFlow>,
    onHistoryClick: () -> Unit,
    onStatisticsClick: () -> Unit
) {
    val totalBalance = allTimeIncome - allTimeExpense

    val hasMonthlyData = monthlyIncome > 0 || monthlyExpense > 0
    val isHemat = monthlyExpense <= monthlyIncome

    val totalBalanceFormatted = CurrencyFormatter.format(totalBalance, currency)
    val totalIncomeFormatted = CurrencyFormatter.format(monthlyIncome, currency)
    val totalExpenseFormatted = CurrencyFormatter.format(monthlyExpense, currency)

    var showStatusReason by remember {
        mutableStateOf(false)
    }

    val statusColor = when {
        !hasMonthlyData -> MaterialTheme.colorScheme.surfaceVariant
        isHemat -> LightGreen
        else -> LightRed
    }

    val statusTextColor = when {
        !hasMonthlyData -> TextSecondary
        isHemat -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> ExpenseRed
    }

    val statusTitle = when {
        !hasMonthlyData -> "Belum ada data"
        isHemat -> "Hemat"
        else -> "Boros"
    }

    val expensePercentage = if (monthlyIncome > 0) {
        (
            monthlyExpense.toDouble() /
                monthlyIncome.toDouble() * 100
            ).toInt()
    } else {
        0
    }

    val statusReason = when {
        !hasMonthlyData ->
            "Belum ada transaksi pada bulan ini. Tambahkan transaksi untuk melihat kondisi keuanganmu."

        monthlyIncome == 0L ->
            "Kamu belum memiliki pemasukan bulan ini, tetapi sudah mencatat pengeluaran."

        isHemat ->
            "Pengeluaranmu menggunakan $expensePercentage% dari total pemasukan bulan ini."

        else ->
            "Pengeluaranmu sudah melebihi total pemasukan bulan ini."
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = DarkGreen
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Total Saldo",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSecondary
                    )

                    Text(
                        text = totalBalanceFormatted,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = statusColor,
                                shape = RoundedCornerShape(50)
                            )
                            .clickable {
                                showStatusReason = !showStatusReason
                            }
                            .padding(
                                horizontal = 15.dp,
                                vertical = 9.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = statusTitle,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusTextColor
                        )
                    }

                    Text(
                        text = "Lihat alasan",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }
            }

            if (showStatusReason) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.13f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Mengapa kamu $statusTitle?",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondary
                    )

                    Text(
                        text = statusReason,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSecondary,
                        lineHeight = 18.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.27f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onStatisticsClick),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    ChartLegend(
                        color = MaterialTheme.colorScheme.onSecondary,
                        label = localizedString("Income")
                    )

                    ChartLegend(
                        color = AccentYellow,
                        label = localizedString("Expense")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Grafik Arus Keuangan",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondary
                    )

                    Text(
                        text = "7 days · See all →",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }

                CashFlowChart(
                    dailyCashFlow = weeklyCashFlow
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                weeklyCashFlow.forEach { day ->
                    Text(
                        text = day.dayLabel,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.27f))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FinancialAmount(
                    title = "↑ Pemasukan",
                    amount = totalIncomeFormatted,
                    onClick = onHistoryClick
                )

                FinancialAmount(
                    title = "↓ Pengeluaran",
                    amount = totalExpenseFormatted,
                    onClick = onHistoryClick
                )
            }
        }
    }
}

// CASH FLOW CHART
@Composable
private fun CashFlowChart(
    dailyCashFlow: List<DailyCashFlow>
) {
    val incomeColor = MaterialTheme.colorScheme.onSecondary
    val expenseColor = MaterialTheme.colorScheme.tertiary
    val gridColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.2f)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(125.dp)
    ) {
        val chartWidth = size.width
        val chartHeight = size.height

        for (i in 0..3) {
            val y = chartHeight * i / 3f

            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(chartWidth, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val maxAmount = dailyCashFlow
            .maxOfOrNull { maxOf(it.income, it.expense) }
            ?.takeIf { it > 0L }
            ?: return@Canvas
        if (dailyCashFlow.size < 2) return@Canvas

        fun chartPoint(index: Int, amount: Long): Offset {
            val x = chartWidth * index / (dailyCashFlow.size - 1)
            val normalized = amount.toFloat() / maxAmount.toFloat()
            val y = chartHeight * (0.9f - normalized * 0.78f)
            return Offset(x, y)
        }

        fun createPath(amountForDay: (DailyCashFlow) -> Long): Path {
            val path = Path()
            val points = dailyCashFlow.mapIndexed { index, day ->
                chartPoint(index, amountForDay(day))
            }
            path.moveTo(points.first().x, points.first().y)
            points.zipWithNext().forEach { (start, end) ->
                val midpointX = (start.x + end.x) / 2f
                path.cubicTo(
                    midpointX, start.y,
                    midpointX, end.y,
                    end.x, end.y
                )
            }
            return path
        }

        drawPath(
            path = createPath { it.income },
            color = incomeColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = createPath { it.expense },
            color = expenseColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
        drawCircle(
            color = incomeColor,
            radius = 5.dp.toPx(),
            center = chartPoint(dailyCashFlow.lastIndex, dailyCashFlow.last().income)
        )
    }
}

// CHART LEGEND
@Composable
private fun ChartLegend(
    color: Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .background(color, CircleShape)
        )

        Text(
            text = label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSecondary
        )
    }
}

// FINANCIAL AMOUNT
@Composable
private fun FinancialAmount(
    title: String,
    amount: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSecondary
            )
            Text(
                text = "→",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSecondary
            )
        }

        Text(
            text = amount,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSecondary
        )
    }
}

@Composable
private fun DashboardSummarySections(
    currency: String,
    recentTransactions: List<TransactionEntity>,
    topExpenseCategory: CategoryTransactionSummary?,
    monthlyTransactionCount: Int,
    monthlyBalance: Long,
    onHistoryClick: () -> Unit,
    onCategoriesClick: () -> Unit,
    onStatisticsClick: () -> Unit,
    onMonthlyReportClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Your month at a glance",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        DashboardActionCard(
            title = "Top spending category",
            subtitle = topExpenseCategory?.categoryName
                ?: "No expenses this month",
            detail = topExpenseCategory?.let {
                CurrencyFormatter.format(it.totalAmount, currency)
            },
            onClick = onCategoriesClick
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onHistoryClick),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent transactions",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "See all →",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (recentTransactions.isEmpty()) {
                    Text(
                        text = "No transactions yet",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                } else {
                    recentTransactions.take(3).forEach { transaction ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onHistoryClick),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = transaction.title,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = (if (transaction.type == "INCOME") "+" else "-") +
                                    CurrencyFormatter.format(transaction.amount, currency),
                                modifier = Modifier.padding(start = 12.dp),
                                maxLines = 1,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (transaction.type == "INCOME") {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.error
                                }
                            )
                        }
                    }
                }
            }
        }

        DashboardActionCard(
            title = "Financial statistics",
            subtitle = "$monthlyTransactionCount transactions",
            detail = "See monthly analysis",
            onClick = onStatisticsClick
        )

        DashboardActionCard(
            title = "Monthly Report",
            subtitle = CurrencyFormatter.format(monthlyBalance, currency),
            detail = "View your financial overview",
            onClick = onMonthlyReportClick
        )
    }
}

@Composable
private fun DashboardActionCard(
    title: String,
    subtitle: String,
    detail: String? = null,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (detail != null) {
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text(
                text = "→",
                modifier = Modifier.padding(start = 12.dp),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

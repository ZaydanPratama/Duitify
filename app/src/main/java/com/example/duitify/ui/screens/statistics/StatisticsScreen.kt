
package com.example.duitify.ui.screens.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.duitify.data.local.entity.CategoryEntity
import com.example.duitify.data.local.entity.TransactionEntity
import com.example.duitify.data.local.model.CategoryTransactionSummary
import com.example.duitify.data.local.model.MonthlyTransactionSummary
import com.example.duitify.util.CurrencyFormatter
import com.example.duitify.viewmodel.StatisticsFilter
import com.example.duitify.viewmodel.StatisticsGraphType
import com.example.duitify.viewmodel.StatisticsSummary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// DUITIFY COLOR PALETTE
private val PrimaryGreen: Color @Composable get() = MaterialTheme.colorScheme.primary
private val DarkGreen: Color @Composable get() = MaterialTheme.colorScheme.secondary
private val LightGreen: Color @Composable get() = MaterialTheme.colorScheme.secondaryContainer
private val BackgroundColor: Color @Composable get() = MaterialTheme.colorScheme.background
private val TextPrimary: Color @Composable get() = MaterialTheme.colorScheme.onSurface
private val TextSecondary: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
private val AccentYellow: Color @Composable get() = MaterialTheme.colorScheme.tertiary
private val ExpenseRed: Color @Composable get() = MaterialTheme.colorScheme.error
private val LightRed: Color @Composable get() = MaterialTheme.colorScheme.errorContainer
private val BorderColor: Color @Composable get() = MaterialTheme.colorScheme.outlineVariant
private val NeutralColor: Color @Composable get() = MaterialTheme.colorScheme.surfaceVariant

// CATEGORY COLORS
private val CategoryColors = listOf(
    Color(0xFF16A36A),
    Color(0xFFFFB84D),
    Color(0xFF5B8DEF),
    Color(0xFFE87979),
    Color(0xFF9B7EDE),
    Color(0xFF36B7B0),
    Color(0xFFE89B54),
    Color(0xFF8A9A91)
)

@Composable
fun StatisticsScreen(
    selectedGraph: StatisticsGraphType,
    filter: StatisticsFilter,
    summary: StatisticsSummary,
    monthlySummaries: List<MonthlyTransactionSummary>,
    categorySummaries: List<CategoryTransactionSummary>,
    transactions: List<TransactionEntity>,
    categories: List<CategoryEntity>,
    onGraphSelected: (StatisticsGraphType) -> Unit,
    onTypeSelected: (String?) -> Unit,
    onCategorySelected: (Long?) -> Unit,
    onMonthSelected: (String?) -> Unit,
    onSearchChanged: (String) -> Unit,
    onResetFilters: () -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    onMonthlyReportClick: () -> Unit,
    currency: String = "IDR"
) {
    val categoryNames = remember(categories) {
        categories.associate { it.id to it.name }
    }

    val sortedTransactions = remember(transactions) {
        transactions.sortedByDescending { it.date }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 42.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // HEADER
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = "Financial Statistics",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Text(
                text = "Pahami perkembangan kondisi keuanganmu.",
                fontSize = 13.sp,
                color = TextSecondary
            )
        }

        // SUMMARY
        StatisticsSummaryCard(
            summary = summary,
            currency = currency
        )

        // GRAPH SECTION
        Column(
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Text(
                text = "Analisis Keuangan",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            GraphSelector(
                selectedGraph = selectedGraph,
                onGraphSelected = onGraphSelected
            )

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
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    when (selectedGraph) {
                        StatisticsGraphType.BAR -> {
                            Text(
                                text = "Pemasukan vs Pengeluaran",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                ChartLegend(PrimaryGreen, "Pemasukan")
                                ChartLegend(AccentYellow, "Pengeluaran")
                            }

                            MonthlyBarChart(monthlySummaries)
                        }

                        StatisticsGraphType.DONUT -> {
                            Text(
                                text = "Pengeluaran Berdasarkan Kategori",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )

                            CategoryDonutChart(
                                summaries = categorySummaries,
                                currency = currency
                            )
                        }

                        StatisticsGraphType.HEATMAP -> {
                            Text(
                                text = "Intensitas Pengeluaran Bulanan",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )

                            MonthlyHeatmap(
                                summaries = monthlySummaries,
                                currency = currency
                            )
                        }
                    }
                }
            }
        }

        // MONTHLY REPORT SHORTCUT
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onMonthlyReportClick()
                },
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(17.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            LightGreen,
                            RoundedCornerShape(13.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📑",
                        fontSize = 22.sp
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Laporan Bulanan",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Text(
                        text = "Lihat rangkuman keuangan lebih lengkap.",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }

                Text(
                    text = "→",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen
                )
            }
        }

        // TRANSACTION FILTER
        Column(
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daftar Transaksi",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Text(
                    text = "${sortedTransactions.size} transaksi",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            OutlinedTextField(
                value = filter.keyword,
                onValueChange = onSearchChanged,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                placeholder = {
                    Text(
                        text = "Cari transaksi...",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                },
                leadingIcon = {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = localizedString("Search"),
                        tint = TextSecondary
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryGreen,
                    unfocusedBorderColor = BorderColor,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatisticsTypeChip(
                    label = localizedString("All"),
                    selected = filter.type == null,
                    modifier = Modifier.weight(1f)
                ) {
                    onTypeSelected(null)
                }

                StatisticsTypeChip(
                    label = localizedString("Masuk"),
                    selected = filter.type == "INCOME",
                    modifier = Modifier.weight(1f)
                ) {
                    onTypeSelected("INCOME")
                }

                StatisticsTypeChip(
                    label = localizedString("Keluar"),
                    selected = filter.type == "EXPENSE",
                    modifier = Modifier.weight(1f)
                ) {
                    onTypeSelected("EXPENSE")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryDropdown(
                    categories = categories,
                    selectedCategoryId = filter.categoryId,
                    modifier = Modifier.weight(1f),
                    onSelected = onCategorySelected
                )

                MonthDropdown(
                    months = monthlySummaries.map { it.monthKey }.distinct(),
                    selectedMonth = filter.monthKey,
                    modifier = Modifier.weight(1f),
                    onSelected = onMonthSelected
                )
            }

            if (
                filter.type != null ||
                filter.categoryId != null ||
                filter.monthKey != null ||
                filter.keyword.isNotBlank()
            ) {
                Text(
                    text = "Reset filter",
                    modifier = Modifier
                        .align(Alignment.End)
                        .clickable { onResetFilters() }
                        .padding(vertical = 4.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryGreen
                )
            }
        }

        // TRANSACTION LIST
        if (sortedTransactions.isEmpty()) {
            EmptyStatisticsState()
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                sortedTransactions.forEach { transaction ->
                    StatisticsTransactionItem(
                        transaction = transaction,
                        categoryName = categoryNames[transaction.categoryId]
                            ?: "Kategori",
                        currency = currency,
                        onClick = {
                            onTransactionClick(transaction)
                        }
                    )
                }
            }
        }
    }
}

// SUMMARY CARD
@Composable
private fun StatisticsSummaryCard(
    summary: StatisticsSummary,
    currency: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = DarkGreen
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(17.dp)
        ) {
            Text(
                text = "Ringkasan Keuangan",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSecondary
            )

            Text(
                text = CurrencyFormatter.format(summary.balance, currency),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondary
            )

            Text(
                text = "Selisih pemasukan dan pengeluaran",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSecondary
            )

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
                SummaryAmount(
                    title = "↑ Pemasukan",
                    amount = summary.totalIncome,
                    color = MaterialTheme.colorScheme.onSecondary,
                    currency = currency
                )

                SummaryAmount(
                    title = "↓ Pengeluaran",
                    amount = summary.totalExpense,
                    color = AccentYellow,
                    currency = currency
                )
            }

            Text(
                text = "${summary.transactionCount} transaksi tercatat",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSecondary
            )
        }
    }
}

@Composable
private fun SummaryAmount(
    title: String,
    amount: Long,
    color: Color,
    currency: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSecondary
        )

        Text(
            text = CurrencyFormatter.format(amount, currency),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

// GRAPH SELECTOR
@Composable
private fun GraphSelector(
    selectedGraph: StatisticsGraphType,
    onGraphSelected: (StatisticsGraphType) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        GraphType.entries.forEach { option ->
            Surface(
                onClick = {
                    onGraphSelected(option.type)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (selectedGraph == option.type) {
                    PrimaryGreen
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = if (selectedGraph == option.type) {
                    null
                } else {
                    BorderStroke(1.dp, BorderColor)
                }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = option.label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selectedGraph == option.type) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            TextSecondary
                        }
                    )
                }
            }
        }
    }
}

private enum class GraphType(
    val label: String,
    val type: StatisticsGraphType
) {
    BAR("Batang", StatisticsGraphType.BAR),
    DONUT("Donat", StatisticsGraphType.DONUT),
    HEATMAP("Heatmap", StatisticsGraphType.HEATMAP)
}

// MONTHLY BAR CHART
@Composable
private fun MonthlyBarChart(
    summaries: List<MonthlyTransactionSummary>
) {
    if (summaries.isEmpty()) {
        EmptyChartState()
        return
    }

    val visibleSummaries = summaries.takeLast(6)
    val maxValue = visibleSummaries.maxOfOrNull {
        maxOf(it.totalIncome, it.totalExpense)
    }?.coerceAtLeast(1L) ?: 1L
    val gridColor = BorderColor
    val incomeColor = PrimaryGreen
    val expenseColor = AccentYellow

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
        ) {
            val chartHeight = size.height
            val chartWidth = size.width
            val groupWidth = chartWidth / visibleSummaries.size
            val barWidth = (groupWidth * 0.25f).coerceAtMost(17.dp.toPx())

            for (i in 0..3) {
                val y = chartHeight * i / 3f
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(chartWidth, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            visibleSummaries.forEachIndexed { index, item ->
                val centerX = groupWidth * (index + 0.5f)

                val incomeHeight =
                    item.totalIncome.toFloat() / maxValue.toFloat() *
                        (chartHeight * 0.85f)

                val expenseHeight =
                    item.totalExpense.toFloat() / maxValue.toFloat() *
                        (chartHeight * 0.85f)

                drawRoundRect(
                    color = incomeColor,
                    topLeft = Offset(
                        centerX - barWidth - 2.dp.toPx(),
                        chartHeight - incomeHeight
                    ),
                    size = Size(
                        barWidth,
                        incomeHeight.coerceAtLeast(0f)
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                        5.dp.toPx()
                    )
                )

                drawRoundRect(
                    color = expenseColor,
                    topLeft = Offset(
                        centerX + 2.dp.toPx(),
                        chartHeight - expenseHeight
                    ),
                    size = Size(
                        barWidth,
                        expenseHeight.coerceAtLeast(0f)
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                        5.dp.toPx()
                    )
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            visibleSummaries.forEach { item ->
                Text(
                    text = formatMonthShort(item.monthKey),
                    fontSize = 10.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

// DONUT CHART
@Composable
private fun CategoryDonutChart(
    summaries: List<CategoryTransactionSummary>,
    currency: String
) {
    val expenseSummaries = summaries
        .filter { it.type == "EXPENSE" && it.totalAmount > 0 }
        .sortedByDescending { it.totalAmount }

    if (expenseSummaries.isEmpty()) {
        EmptyChartState()
        return
    }

    val total = expenseSummaries.sumOf { it.totalAmount }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        Box(
            modifier = Modifier.size(190.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {
                var startAngle = -90f

                expenseSummaries.forEachIndexed { index, item ->
                    val sweepAngle =
                        item.totalAmount.toFloat() / total.toFloat() * 360f

                    drawArc(
                        color = CategoryColors[index % CategoryColors.size],
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        style = Stroke(
                            width = 25.dp.toPx(),
                            cap = StrokeCap.Butt
                        )
                    )

                    startAngle += sweepAngle
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Total Keluar",
                    fontSize = 11.sp,
                    color = TextSecondary
                )

                Text(
                    text = CurrencyFormatter.format(total, currency),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            expenseSummaries.forEachIndexed { index, item ->
                val percentage =
                    item.totalAmount.toDouble() / total.toDouble() * 100

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(
                                CategoryColors[index % CategoryColors.size],
                                CircleShape
                            )
                    )

                    Text(
                        text = item.categoryName,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 9.dp),
                        fontSize = 12.sp,
                        color = TextPrimary
                    )

                    Text(
                        text = "${percentage.toInt()}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

// MONTHLY HEATMAP
@Composable
private fun MonthlyHeatmap(
    summaries: List<MonthlyTransactionSummary>,
    currency: String
) {
    if (summaries.isEmpty()) {
        EmptyChartState()
        return
    }

    val maxExpense = summaries.maxOfOrNull {
        it.totalExpense
    }?.coerceAtLeast(1L) ?: 1L

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        summaries.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                rowItems.forEach { item ->
                    val intensity =
                        item.totalExpense.toFloat() / maxExpense.toFloat()

                    val cellColor = when {
                        item.totalExpense <= 0L -> NeutralColor
                        intensity < 0.25f -> MaterialTheme.colorScheme.secondaryContainer
                        intensity < 0.50f -> MaterialTheme.colorScheme.secondary
                        intensity < 0.75f -> MaterialTheme.colorScheme.primary
                        else -> DarkGreen
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                cellColor,
                                RoundedCornerShape(13.dp)
                            )
                            .padding(vertical = 13.dp, horizontal = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = formatMonthShort(item.monthKey),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                intensity >= 0.75f -> MaterialTheme.colorScheme.onSecondary
                                intensity >= 0.50f -> MaterialTheme.colorScheme.onSecondary
                                else -> MaterialTheme.colorScheme.onSecondaryContainer
                            }
                        )

                        Text(
                            text = CurrencyFormatter.formatCompact(
                                item.totalExpense,
                                currency
                            ),
                            fontSize = 9.sp,
                            color = when {
                                intensity >= 0.75f -> MaterialTheme.colorScheme.onSecondary
                                intensity >= 0.50f -> MaterialTheme.colorScheme.onSecondary
                                else -> MaterialTheme.colorScheme.onSecondaryContainer
                            }
                        )
                    }
                }

                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Rendah",
                fontSize = 10.sp,
                color = TextSecondary
            )

            listOf(
                NeutralColor,
                MaterialTheme.colorScheme.secondaryContainer,
                MaterialTheme.colorScheme.secondary,
                MaterialTheme.colorScheme.primary,
                DarkGreen
            ).forEach { color ->
                Box(
                    modifier = Modifier
                        .padding(start = 5.dp)
                        .size(13.dp)
                        .background(color, RoundedCornerShape(3.dp))
                )
            }

            Text(
                text = "Tinggi",
                modifier = Modifier.padding(start = 5.dp),
                fontSize = 10.sp,
                color = TextSecondary
            )
        }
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
            color = TextSecondary
        )
    }
}

// FILTER CHIP
@Composable
private fun StatisticsTypeChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(39.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) PrimaryGreen else MaterialTheme.colorScheme.surface,
        border = if (selected) null else BorderStroke(1.dp, BorderColor)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 11.sp,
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

// CATEGORY DROPDOWN
@Composable
private fun CategoryDropdown(
    categories: List<CategoryEntity>,
    selectedCategoryId: Long?,
    modifier: Modifier = Modifier,
    onSelected: (Long?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val selectedName = categories.firstOrNull {
        it.id == selectedCategoryId
    }?.name ?: "Semua kategori"

    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .clickable { expanded = true },
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, BorderColor)
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = selectedName,
                    fontSize = 10.sp,
                    color = TextPrimary,
                    maxLines = 1
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Semua kategori") },
                onClick = {
                    onSelected(null)
                    expanded = false
                }
            )

            categories.forEach { category ->
                DropdownMenuItem(
                    text = { Text(category.name) },
                    onClick = {
                        onSelected(category.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

// MONTH DROPDOWN
@Composable
private fun MonthDropdown(
    months: List<String>,
    selectedMonth: String?,
    modifier: Modifier = Modifier,
    onSelected: (String?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val selectedLabel = selectedMonth?.let {
        formatMonthLong(it)
    } ?: "Semua bulan"

    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .clickable { expanded = true },
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, BorderColor)
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = selectedLabel,
                    fontSize = 10.sp,
                    color = TextPrimary,
                    maxLines = 1
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Semua bulan") },
                onClick = {
                    onSelected(null)
                    expanded = false
                }
            )

            months.reversed().forEach { month ->
                DropdownMenuItem(
                    text = { Text(formatMonthLong(month)) },
                    onClick = {
                        onSelected(month)
                        expanded = false
                    }
                )
            }
        }
    }
}

// TRANSACTION ITEM
@Composable
private fun StatisticsTransactionItem(
    transaction: TransactionEntity,
    categoryName: String,
    currency: String,
    onClick: () -> Unit
) {
    val isIncome = transaction.type == "INCOME"
    val accentColor = if (isIncome) PrimaryGreen else ExpenseRed
    val iconBackground = if (isIncome) LightGreen else LightRed

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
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
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(iconBackground, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isIncome) "↑" else "↓",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = transaction.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1
                )

                Text(
                    text = "$categoryName • ${formatTransactionDate(transaction.date)}",
                    fontSize = 10.sp,
                    color = TextSecondary,
                    maxLines = 1
                )
            }

            Text(
                text = (if (isIncome) "+" else "-") +
                    CurrencyFormatter.format(transaction.amount, currency),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
        }
    }
}

// EMPTY STATES
@Composable
private fun EmptyChartState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(145.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                text = "📊",
                fontSize = 30.sp
            )

            Text(
                text = "Belum ada data grafik",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )

            Text(
                text = "Tambahkan transaksi untuk melihat analisis.",
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun EmptyStatisticsState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 35.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "📋",
                fontSize = 38.sp
            )

            Text(
                text = "Belum ada transaksi",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Text(
                text = "Transaksi yang kamu tambahkan akan muncul di sini.",
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
    }
}

// DATE FORMATTING
private fun formatTransactionDate(timestamp: Long): String {
    return SimpleDateFormat(
        "dd MMM yyyy",
        Locale("id", "ID")
    ).format(Date(timestamp))
}

private fun formatMonthShort(monthKey: String): String {
    return try {
        val date = SimpleDateFormat(
            "yyyy-MM",
            Locale.US
        ).parse(monthKey) ?: return monthKey

        SimpleDateFormat(
            "MMM yy",
            Locale("id", "ID")
        ).format(date)
    } catch (_: Exception) {
        monthKey
    }
}

private fun formatMonthLong(monthKey: String): String {
    return try {
        val date = SimpleDateFormat(
            "yyyy-MM",
            Locale.US
        ).parse(monthKey) ?: return monthKey

        SimpleDateFormat(
            "MMMM yyyy",
            Locale("id", "ID")
        ).format(date)
    } catch (_: Exception) {
        monthKey
    }
}

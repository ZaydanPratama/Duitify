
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
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.duitify.util.CurrencyFormatter

// Duitify Color Palette
private val PrimaryGreen = Color(0xFF16A36A)
private val DarkGreen = Color(0xFF087F52)
private val LightGreen = Color(0xFFD9F5E8)
private val BackgroundColor = Color(0xFFF8FAF9)
private val TextPrimary = Color(0xFF172B23)
private val TextSecondary = Color(0xFF718078)
private val AccentYellow = Color(0xFFFFD166)
private val ExpenseRed = Color(0xFFE05252)
private val LightRed = Color(0xFFFFE3E3)

@Composable
fun DashboardScreen(
    monthlyIncome: Long,
    monthlyExpense: Long,
    allTimeIncome: Long,
    allTimeExpense: Long,
    currency: String = "IDR"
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
        DashboardHeader()

        FinancialOverviewCard(
            monthlyIncome = monthlyIncome,
            monthlyExpense = monthlyExpense,
            allTimeIncome = allTimeIncome,
            allTimeExpense = allTimeExpense,
            currency = currency
        )
    }
}

// HEADER
@Composable
private fun DashboardHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Good Morning,",
                fontSize = 14.sp,
                color = TextSecondary
            )

            Text(
                text = "Welcome to Duitify!",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        Box(
            modifier = Modifier
                .size(44.dp)
                .background(LightGreen, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "D",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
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
    currency: String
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
        !hasMonthlyData -> Color(0xFFE8ECEA)
        isHemat -> LightGreen
        else -> LightRed
    }

    val statusTextColor = when {
        !hasMonthlyData -> TextSecondary
        isHemat -> DarkGreen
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
                        color = LightGreen
                    )

                    Text(
                        text = totalBalanceFormatted,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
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
                        color = LightGreen
                    )
                }
            }

            if (showStatusReason) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = Color(0x22FFFFFF),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Mengapa kamu $statusTitle?",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = statusReason,
                        fontSize = 12.sp,
                        color = LightGreen,
                        lineHeight = 18.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0x44FFFFFF))
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Grafik Arus Keuangan",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    ChartLegend(
                        color = LightGreen,
                        label = "Pemasukan"
                    )

                    ChartLegend(
                        color = AccentYellow,
                        label = "Pengeluaran"
                    )
                }

                CashFlowChart()
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(
                    "Sen", "Sel", "Rab", "Kam",
                    "Jum", "Sab", "Min"
                ).forEach { day ->
                    Text(
                        text = day,
                        fontSize = 11.sp,
                        color = LightGreen
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0x44FFFFFF))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FinancialAmount(
                    title = "↑ Pemasukan",
                    amount = totalIncomeFormatted
                )

                FinancialAmount(
                    title = "↓ Pengeluaran",
                    amount = totalExpenseFormatted
                )
            }
        }
    }
}

// CASH FLOW CHART
@Composable
private fun CashFlowChart() {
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
                color = Color(0x33FFFFFF),
                start = Offset(0f, y),
                end = Offset(chartWidth, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val incomePath = Path().apply {
            moveTo(0f, chartHeight * 0.72f)

            cubicTo(
                chartWidth * 0.10f, chartHeight * 0.68f,
                chartWidth * 0.12f, chartHeight * 0.30f,
                chartWidth * 0.25f, chartHeight * 0.38f
            )

            cubicTo(
                chartWidth * 0.38f, chartHeight * 0.48f,
                chartWidth * 0.40f, chartHeight * 0.65f,
                chartWidth * 0.53f, chartHeight * 0.40f
            )

            cubicTo(
                chartWidth * 0.67f, chartHeight * 0.18f,
                chartWidth * 0.75f, chartHeight * 0.43f,
                chartWidth * 0.85f, chartHeight * 0.20f
            )

            cubicTo(
                chartWidth * 0.92f, chartHeight * 0.08f,
                chartWidth * 0.96f, chartHeight * 0.12f,
                chartWidth, chartHeight * 0.08f
            )
        }

        drawPath(
            path = incomePath,
            color = LightGreen,
            style = Stroke(
                width = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        )

        val expensePath = Path().apply {
            moveTo(0f, chartHeight * 0.90f)

            cubicTo(
                chartWidth * 0.12f, chartHeight * 0.82f,
                chartWidth * 0.15f, chartHeight * 0.70f,
                chartWidth * 0.28f, chartHeight * 0.78f
            )

            cubicTo(
                chartWidth * 0.40f, chartHeight * 0.85f,
                chartWidth * 0.45f, chartHeight * 0.60f,
                chartWidth * 0.57f, chartHeight * 0.72f
            )

            cubicTo(
                chartWidth * 0.70f, chartHeight * 0.82f,
                chartWidth * 0.78f, chartHeight * 0.60f,
                chartWidth * 0.90f, chartHeight * 0.68f
            )

            lineTo(
                chartWidth,
                chartHeight * 0.58f
            )
        }

        drawPath(
            path = expensePath,
            color = AccentYellow,
            style = Stroke(
                width = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        )

        drawCircle(
            color = LightGreen,
            radius = 5.dp.toPx(),
            center = Offset(
                chartWidth,
                chartHeight * 0.08f
            )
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
            color = LightGreen
        )
    }
}

// FINANCIAL AMOUNT
@Composable
private fun FinancialAmount(
    title: String,
    amount: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            color = LightGreen
        )

        Text(
            text = amount,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

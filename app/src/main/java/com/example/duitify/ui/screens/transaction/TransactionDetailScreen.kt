
package com.example.duitify.ui.screens.transaction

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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

@Composable
fun TransactionDetailScreen(
    transaction: TransactionEntity,
    onBack: () -> Unit,
    onEdit: (TransactionEntity) -> Unit,
    onDelete: (TransactionEntity) -> Unit,
    currency: String = "IDR"
) {
    var showDeleteConfirmation by remember {
        mutableStateOf(false)
    }

    val isIncome = transaction.type == "INCOME"

    val transactionColor = if (isIncome) {
        PrimaryGreen
    } else {
        ExpenseRed
    }

    val transactionBackground = if (isIncome) {
        LightGreen
    } else {
        LightRed
    }

    val transactionType = if (isIncome) {
        "Pemasukan"
    } else {
        "Pengeluaran"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .padding(horizontal = 20.dp)
            .padding(top = 32.dp, bottom = 24.dp)
    ) {

        // HEADER
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(44.dp)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = localizedString("Back"),
                    tint = TextPrimary
                )
            }

            Text(
                text = "Detail Transaksi",
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // TRANSACTION AMOUNT CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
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
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(
                            transactionBackground,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Receipt,
                        contentDescription = null,
                        tint = transactionColor,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Text(
                    text = transactionType,
                    fontSize = 14.sp,
                    color = TextSecondary
                )

                Text(
                    text = CurrencyFormatter.format(
                        transaction.amount,
                        currency
                    ),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = transactionColor
                )

                Box(
                    modifier = Modifier
                        .background(
                            transactionBackground,
                            RoundedCornerShape(50)
                        )
                        .padding(
                            horizontal = 16.dp,
                            vertical = 7.dp
                        )
                ) {
                    Text(
                        text = transactionType,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = transactionColor
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // TRANSACTION INFORMATION
        Text(
            text = "Informasi Transaksi",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 1.dp
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TransactionInfoRow(
                    label = localizedString("Category"),
                    value = transaction.title
                )

                Divider(color = BorderColor)

                TransactionInfoRow(
                    label = localizedString("Date"),
                    value = formatTransactionDate(transaction.date)
                )

                Divider(color = BorderColor)

                TransactionInfoRow(
                    label = localizedString("Time"),
                    value = formatTransactionTime(transaction.date)
                )

                if (!transaction.note.isNullOrBlank()) {
                    Divider(color = BorderColor)

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Catatan",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )

                        Text(
                            text = transaction.note,
                            fontSize = 14.sp,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // EDIT BUTTON
        Button(
            onClick = {
                onEdit(transaction)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryGreen
            )
        ) {
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = null
            )

            Text(
                text = "Edit Transaksi",
                modifier = Modifier.padding(start = 8.dp),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // DELETE BUTTON
        OutlinedButton(
            onClick = {
                showDeleteConfirmation = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = ExpenseRed
            )
        ) {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = null
            )

            Text(
                text = "Hapus Transaksi",
                modifier = Modifier.padding(start = 8.dp),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }

    // DELETE CONFIRMATION
    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showDeleteConfirmation = false
            },
            title = {
                Text(
                    text = "Hapus Transaksi?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Transaksi ini akan dihapus secara permanen. Kamu yakin ingin melanjutkan?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                        onDelete(transaction)
                    }
                ) {
                    Text(
                        text = "Hapus",
                        color = ExpenseRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                    }
                ) {
                    Text(
                        text = "Batal",
                        color = TextSecondary
                    )
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
private fun TransactionInfoRow(
    label: String,
    value: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = TextSecondary
        )

        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
    }
}

private fun formatTransactionDate(timestamp: Long): String {
    val formatter = SimpleDateFormat(
        "EEEE, dd MMMM yyyy",
        Locale("id", "ID")
    )

    return formatter.format(Date(timestamp))
}

private fun formatTransactionTime(timestamp: Long): String {
    val formatter = SimpleDateFormat(
        "HH:mm",
        Locale("id", "ID")
    )

    return "${formatter.format(Date(timestamp))} WIB"
}

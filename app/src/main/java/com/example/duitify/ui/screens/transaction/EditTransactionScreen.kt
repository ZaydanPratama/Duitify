
package com.example.duitify.ui.screens.transaction

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.duitify.data.local.entity.TransactionEntity
import com.example.duitify.util.CurrencyFormatter

private val PrimaryGreen = Color(0xFF16A36A)
private val DarkGreen = Color(0xFF087F52)
private val LightGreen = Color(0xFFD9F5E8)
private val BackgroundColor = Color(0xFFF8FAF9)
private val TextPrimary = Color(0xFF172B23)
private val TextSecondary = Color(0xFF718078)
private val ExpenseRed = Color(0xFFE05252)
private val LightRed = Color(0xFFFFE3E3)
private val BorderColor = Color(0xFFE5ECE8)

data class EditTransactionDraft(
    val amount: Long,
    val category: String,
    val type: TransactionType,
    val note: String?
)

@Composable
fun EditTransactionScreen(
    transaction: TransactionEntity,
    incomeCategories: List<String>,
    expenseCategories: List<String>,
    onBack: () -> Unit,
    onSave: (EditTransactionDraft) -> Unit,
    currency: String = "IDR"
) {
    val initialType = if (transaction.type == "INCOME") {
        TransactionType.INCOME
    } else {
        TransactionType.EXPENSE
    }

    var selectedType by remember(transaction.id) {
        mutableStateOf(initialType)
    }

    var amountText by remember(transaction.id) {
        mutableStateOf(transaction.amount.toString())
    }

    var selectedCategory by remember(transaction.id) {
        mutableStateOf(transaction.title)
    }

    var noteText by remember(transaction.id) {
        mutableStateOf(transaction.note.orEmpty())
    }

    var errorMessage by remember(transaction.id) {
        mutableStateOf<String?>(null)
    }

    val availableCategories = if (
        selectedType == TransactionType.INCOME
    ) {
        incomeCategories
    } else {
        expenseCategories
    }

    val categoryIsAvailable = selectedCategory in availableCategories

    val transactionColor = if (
        selectedType == TransactionType.INCOME
    ) {
        PrimaryGreen
    } else {
        ExpenseRed
    }

    val categoryBackground = if (
        selectedType == TransactionType.INCOME
    ) {
        LightGreen
    } else {
        LightRed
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
                onClick = onBack
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = TextPrimary
                )
            }

            Text(
                text = "Edit Transaksi",
                modifier = Modifier.padding(start = 8.dp),
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {

            // JENIS TRANSAKSI
            Text(
                text = "Jenis Transaksi",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TypeSelectionCard(
                    title = "Pemasukan",
                    selected = selectedType == TransactionType.INCOME,
                    selectedColor = PrimaryGreen,
                    modifier = Modifier.weight(1f)
                ) {
                    if (selectedType != TransactionType.INCOME) {
                        selectedType = TransactionType.INCOME
                        selectedCategory = ""
                        errorMessage = null
                    }
                }

                TypeSelectionCard(
                    title = "Pengeluaran",
                    selected = selectedType == TransactionType.EXPENSE,
                    selectedColor = ExpenseRed,
                    modifier = Modifier.weight(1f)
                ) {
                    if (selectedType != TransactionType.EXPENSE) {
                        selectedType = TransactionType.EXPENSE
                        selectedCategory = ""
                        errorMessage = null
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // NOMINAL
            Text(
                text = "Nominal Transaksi",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = { value ->
                    if (value.all { it.isDigit() }) {
                        amountText = value
                        errorMessage = null
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Masukkan nominal")
                },
                prefix = {
                    Text(
                        text = "${CurrencyFormatter.getSymbol(currency)} ",
                        fontWeight = FontWeight.Bold,
                        color = transactionColor
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = transactionColor,
                    unfocusedBorderColor = BorderColor,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = transactionColor
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // KATEGORI
            Text(
                text = "Kategori",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (availableCategories.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color.White,
                            RoundedCornerShape(14.dp)
                        )
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Belum ada kategori untuk jenis transaksi ini.",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableCategories.forEach { category ->
                        CategorySelectionChip(
                            name = category,
                            selected = selectedCategory == category,
                            selectedColor = transactionColor,
                            selectedBackground = categoryBackground,
                            onClick = {
                                selectedCategory = category
                                errorMessage = null
                            }
                        )
                    }
                }

                if (!categoryIsAvailable && selectedCategory.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Pilih kategori yang sesuai dengan jenis transaksi.",
                        fontSize = 11.sp,
                        color = ExpenseRed
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // CATATAN
            Text(
                text = "Catatan",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = noteText,
                onValueChange = {
                    noteText = it
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                placeholder = {
                    Text("Tambahkan catatan (opsional)")
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryGreen,
                    unfocusedBorderColor = BorderColor,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = PrimaryGreen
                )
            )

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = errorMessage.orEmpty(),
                    fontSize = 12.sp,
                    color = ExpenseRed
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // SIMPAN PERUBAHAN
        Button(
            onClick = {
                val amount = amountText.toLongOrNull()

                when {
                    amount == null || amount <= 0L -> {
                        errorMessage = "Masukkan nominal yang valid."
                    }

                    availableCategories.isEmpty() -> {
                        errorMessage = "Belum ada kategori yang tersedia."
                    }

                    selectedCategory.isBlank() ||
                        !categoryIsAvailable -> {
                        errorMessage = "Pilih kategori transaksi terlebih dahulu."
                    }

                    else -> {
                        onSave(
                            EditTransactionDraft(
                                amount = amount,
                                category = selectedCategory,
                                type = selectedType,
                                note = noteText.trim().ifBlank { null }
                            )
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DarkGreen
            )
        ) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null
            )

            Text(
                text = "Simpan Perubahan",
                modifier = Modifier.padding(start = 8.dp),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// KARTU PEMILIHAN JENIS
@Composable
private fun TypeSelectionCard(
    title: String,
    selected: Boolean,
    selectedColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable {
            onClick()
        },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                selectedColor.copy(alpha = 0.10f)
            } else {
                Color.White
            }
        ),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) selectedColor else BorderColor
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) selectedColor else TextSecondary
            )
        }
    }
}

// CHIP PEMILIHAN KATEGORI
@Composable
private fun CategorySelectionChip(
    name: String,
    selected: Boolean,
    selectedColor: Color,
    selectedBackground: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable {
            onClick()
        },
        shape = RoundedCornerShape(50),
        color = if (selected) selectedBackground else Color.White,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) selectedColor else BorderColor
        )
    ) {
        Text(
            text = name,
            modifier = Modifier.padding(
                horizontal = 17.dp,
                vertical = 11.dp
            ),
            fontSize = 13.sp,
            fontWeight = if (selected) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            },
            color = if (selected) selectedColor else TextSecondary
        )
    }
}

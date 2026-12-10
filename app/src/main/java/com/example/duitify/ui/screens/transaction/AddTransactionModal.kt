
package com.example.duitify.ui.screens.transaction

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.duitify.util.CurrencyFormatter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

private val IncomeGreen = Color(0xFF16A36A)
private val ExpenseRed = Color(0xFFE05252)

enum class TransactionType {
    INCOME,
    EXPENSE
}

data class TransactionDraft(
    val type: TransactionType,
    val amount: Long,
    val category: String
)

private data class TransactionCategory(
    val name: String,
    val icon: ImageVector,
    val isCustom: Boolean = false
)

private fun formatAmount(value: String): String {
    val digits = value.filter { it.isDigit() }

    if (digits.isEmpty()) return ""

    val number = digits.toLongOrNull() ?: return digits

    val symbols = DecimalFormatSymbols.getInstance(
        Locale.forLanguageTag("id-ID")
    )

    return DecimalFormat("#,###", symbols).format(number)
}

@Composable
fun AddTransactionModal(
    onDismiss: () -> Unit,
    onSave: (TransactionDraft) -> Unit,
    currency: String = "IDR"
) {
    var selectedType by remember {
        mutableStateOf<TransactionType?>(null)
    }

    var showDetails by remember {
        mutableStateOf(false)
    }

    var amount by remember {
        mutableStateOf("")
    }

    var selectedCategory by remember {
        mutableStateOf("")
    }

    var modalVisible by remember {
        mutableStateOf(true)
    }

    var dismissRequested by remember {
        mutableStateOf(false)
    }

    var showCategoryDialog by remember {
        mutableStateOf(false)
    }

    var editingCategory by remember {
        mutableStateOf<String?>(null)
    }

    var pendingDeleteCategory by remember {
        mutableStateOf<String?>(null)
    }

    var categoryNameInput by remember {
        mutableStateOf("")
    }

    val scope = rememberCoroutineScope()

    val customCategories = remember {
        mutableStateListOf<String>()
    }

    val defaultCategories = when (selectedType) {
        TransactionType.INCOME -> listOf(
            TransactionCategory("Gaji", Icons.Outlined.Work),
            TransactionCategory("Investasi", Icons.Outlined.Savings),
            TransactionCategory("Beasiswa", Icons.Outlined.School)
        )

        TransactionType.EXPENSE -> listOf(
            TransactionCategory("Belanja", Icons.Outlined.ShoppingBag),
            TransactionCategory("Hiburan", Icons.Outlined.Movie),
            TransactionCategory(
                "Tagihan",
                Icons.AutoMirrored.Outlined.ReceiptLong
            )
        )

        null -> emptyList()
    }

    val categories = defaultCategories + customCategories.map {
        TransactionCategory(
            it,
            Icons.Outlined.Payments,
            true
        )
    }

    val accentColor = if (
        selectedType == TransactionType.EXPENSE
    ) ExpenseRed else IncomeGreen

    fun dismissWithAnimation() {
        if (dismissRequested) return

        dismissRequested = true
        modalVisible = false

        scope.launch {
            delay(220)
            onDismiss()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f))
            .clickable(
                enabled = !showDetails &&
                    !showCategoryDialog &&
                    pendingDeleteCategory == null
            ) {
                dismissWithAnimation()
            },
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = modalVisible,
            enter = fadeIn(tween(220)) +
                scaleIn(
                    initialScale = 0.88f,
                    animationSpec = tween(260)
                ),
            exit = fadeOut(tween(180)) +
                scaleOut(
                    targetScale = 0.92f,
                    animationSpec = tween(180)
                )
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .clickable { },
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(
                    1.dp,
                    Color(0xFF252525)
                ),
                shadowElevation = 20.dp
            ) {
                AnimatedContent(
                    targetState = showDetails,
                    transitionSpec = {
                        if (targetState) {
                            (
                                fadeIn(tween(220)) +
                                    slideInHorizontally(tween(260)) {
                                        it / 5
                                    }
                            ).togetherWith(
                                fadeOut(tween(180)) +
                                    slideOutHorizontally(tween(220)) {
                                        -it / 5
                                    }
                            )
                        } else {
                            (
                                fadeIn(tween(220)) +
                                    slideInHorizontally(tween(260)) {
                                        -it / 5
                                    }
                            ).togetherWith(
                                fadeOut(tween(180)) +
                                    slideOutHorizontally(tween(220)) {
                                        it / 5
                                    }
                            )
                        }
                    },
                    label = "transactionStep"
                ) { detailsVisible ->

                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        if (!detailsVisible) {
                            // TAHAP 1: PILIH TIPE TRANSAKSI

                            Text(
                                "Add Transaction",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF202020)
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                "Choose your transaction type",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )

                            Spacer(Modifier.height(28.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                TransactionTypeButton(
                                    title = "Income",
                                    type = TransactionType.INCOME,
                                    selectedType = selectedType,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        if (
                                            selectedType != TransactionType.INCOME
                                        ) {
                                            selectedType = TransactionType.INCOME

                                            scope.launch {
                                                delay(420)

                                                if (!dismissRequested) {
                                                    selectedCategory = ""
                                                    amount = ""
                                                    showDetails = true
                                                }
                                            }
                                        }
                                    }
                                )

                                TransactionTypeButton(
                                    title = "Expense",
                                    type = TransactionType.EXPENSE,
                                    selectedType = selectedType,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        if (
                                            selectedType != TransactionType.EXPENSE
                                        ) {
                                            selectedType = TransactionType.EXPENSE

                                            scope.launch {
                                                delay(420)

                                                if (!dismissRequested) {
                                                    selectedCategory = ""
                                                    amount = ""
                                                    showDetails = true
                                                }
                                            }
                                        }
                                    }
                                )
                            }

                        } else {
                            // TAHAP 2: INPUT TRANSAKSI

                            TextButton(
                                onClick = {
                                    showDetails = false
                                },
                                modifier = Modifier.align(Alignment.Start)
                            ) {
                                Text("← Back")
                            }

                            Text(
                                text = if (
                                    selectedType == TransactionType.INCOME
                                ) {
                                    "Add Income"
                                } else {
                                    "Add Expense"
                                },
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF202020)
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                "Enter transaction amount",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )

                            Spacer(Modifier.height(20.dp))

                            OutlinedTextField(
                                value = formatAmount(amount),
                                onValueChange = {
                                    amount = it.filter(Char::isDigit)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = {
                                    Text("Amount")
                                },
                                prefix = {
                                    Text(
                                        "${CurrencyFormatter.getSymbol(currency)} "
                                    )
                                },
                                placeholder = {
                                    Text("0")
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number
                                )
                            )

                            Spacer(Modifier.height(24.dp))

                            Text(
                                "Category",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF202020)
                            )

                            Spacer(Modifier.height(16.dp))

                            // KATEGORI BAWAAN

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                defaultCategories.forEach { category ->
                                    CategoryItem(
                                        category = category,
                                        selected = selectedCategory == category.name,
                                        accentColor = accentColor,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            selectedCategory = category.name
                                        }
                                    )
                                }
                            }

                            // KATEGORI TAMBAHAN

                            if (customCategories.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    repeat(3) { index ->
                                        if (index < customCategories.size) {
                                            val name = customCategories[index]

                                            CategoryItem(
                                                category = TransactionCategory(
                                                    name,
                                                    Icons.Outlined.Payments,
                                                    true
                                                ),
                                                selected = selectedCategory == name,
                                                accentColor = accentColor,
                                                modifier = Modifier.weight(1f),
                                                onClick = {
                                                    selectedCategory = name
                                                },
                                                onEdit = {
                                                    editingCategory = name
                                                    categoryNameInput = name
                                                    showCategoryDialog = true
                                                }
                                            )
                                        } else {
                                            Spacer(
                                                Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            OutlinedButton(
                                onClick = {
                                    editingCategory = null
                                    categoryNameInput = ""
                                    showCategoryDialog = true
                                },
                                enabled = customCategories.size < 3,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Payments,
                                    contentDescription = null
                                )

                                Spacer(Modifier.size(8.dp))

                                Text(
                                    if (customCategories.size < 3) {
                                        "Tambah Kategori"
                                    } else {
                                        "Maksimal 3 kategori tambahan"
                                    }
                                )
                            }

                            Spacer(Modifier.height(18.dp))

                            Button(
                                onClick = {
                                    val parsedAmount =
                                        amount.toLongOrNull() ?: 0L

                                    val type = selectedType

                                    if (
                                        parsedAmount > 0 &&
                                        selectedCategory.isNotBlank() &&
                                        type != null
                                    ) {
                                        onSave(
                                            TransactionDraft(
                                                type = type,
                                                amount = parsedAmount,
                                                category = selectedCategory
                                            )
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                enabled = amount.toLongOrNull()?.let {
                                    it > 0 && selectedCategory.isNotBlank()
                                } == true,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accentColor
                                )
                            ) {
                                Text(
                                    "Tambahkan Transaksi",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // DIALOG TAMBAH DAN EDIT KATEGORI

        if (showCategoryDialog) {
            AlertDialog(
                onDismissRequest = {
                    showCategoryDialog = false
                },
                icon = {
                    Icon(
                        Icons.Outlined.Payments,
                        contentDescription = null
                    )
                },
                title = {
                    Text(
                        if (editingCategory == null) {
                            "Tambah Kategori"
                        } else {
                            "Edit Kategori"
                        }
                    )
                },
                text = {
                    OutlinedTextField(
                        value = categoryNameInput,
                        onValueChange = {
                            categoryNameInput = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text("Nama kategori")
                        },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val newName = categoryNameInput.trim()
                            val oldName = editingCategory

                            val duplicate = categories.any {
                                it.name.equals(
                                    newName,
                                    ignoreCase = true
                                ) && it.name != oldName
                            }

                            if (newName.isNotEmpty() && !duplicate) {
                                if (oldName == null) {
                                    customCategories.add(newName)
                                } else {
                                    val index = customCategories.indexOf(oldName)

                                    if (index >= 0) {
                                        customCategories[index] = newName
                                    }

                                    if (selectedCategory == oldName) {
                                        selectedCategory = newName
                                    }
                                }

                                showCategoryDialog = false
                            }
                        },
                        enabled = categoryNameInput.isNotBlank()
                    ) {
                        Text(
                            if (editingCategory == null) {
                                "Tambah"
                            } else {
                                "Simpan"
                            }
                        )
                    }
                },
                dismissButton = {
                    Row {
                        if (editingCategory != null) {
                            TextButton(
                                onClick = {
                                    pendingDeleteCategory = editingCategory
                                    showCategoryDialog = false
                                }
                            ) {
                                Icon(
                                    Icons.Outlined.DeleteOutline,
                                    contentDescription = null
                                )

                                Text("Hapus")
                            }
                        }

                        TextButton(
                            onClick = {
                                showCategoryDialog = false
                            }
                        ) {
                            Text("Batal")
                        }
                    }
                }
            )
        }

        // KONFIRMASI PENGHAPUSAN KATEGORI

        if (pendingDeleteCategory != null) {
            AlertDialog(
                onDismissRequest = {
                    pendingDeleteCategory = null
                },
                title = {
                    Text("Hapus kategori?")
                },
                text = {
                    Text("Apakah kamu yakin ingin menghapus kategori ini?")
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val name = pendingDeleteCategory

                            if (name != null) {
                                customCategories.remove(name)

                                if (selectedCategory == name) {
                                    selectedCategory = ""
                                }
                            }

                            pendingDeleteCategory = null
                        }
                    ) {
                        Text("Ya")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            pendingDeleteCategory = null
                        }
                    ) {
                        Text("Tidak")
                    }
                }
            )
        }
    }
}

@Composable
private fun TransactionTypeButton(
    title: String,
    type: TransactionType,
    selectedType: TransactionType?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isSelected = selectedType == type

    val selectedColor = if (
        type == TransactionType.INCOME
    ) IncomeGreen else ExpenseRed

    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) selectedColor else Color.White,
        animationSpec = tween(350),
        label = "transactionBackground"
    )

    val contentColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color.Black,
        animationSpec = tween(350),
        label = "transactionContent"
    )

    Surface(
        modifier = modifier
            .height(130.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor,
        border = BorderStroke(
            1.5.dp,
            if (isSelected) selectedColor else Color.Black
        )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (
                        type == TransactionType.INCOME
                    ) {
                        Icons.AutoMirrored.Outlined.TrendingUp
                    } else {
                        Icons.AutoMirrored.Outlined.TrendingDown
                    },
                    contentDescription = null,
                    modifier = Modifier.size(42.dp),
                    tint = contentColor
                )

                Icon(
                    imageVector = Icons.Outlined.Payments,
                    contentDescription = null,
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.BottomEnd),
                    tint = contentColor
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = contentColor
            )
        }
    }
}

@Composable
private fun CategoryItem(
    category: TransactionCategory,
    selected: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onEdit: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .aspectRatio(1f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accentColor else Color.White,
        border = BorderStroke(
            1.dp,
            if (selected) accentColor else Color(0xFFDDDDDD)
        )
    ) {
        Box {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    category.icon,
                    contentDescription = null,
                    modifier = Modifier.size(30.dp),
                    tint = if (selected) Color.White else Color(0xFF333333)
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    category.name,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (selected) Color.White else Color(0xFF333333),
                    maxLines = 2
                )
            }

            if (category.isCustom && onEdit != null) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(30.dp)
                ) {
                    Icon(
                        Icons.Outlined.Edit,
                        contentDescription = "Edit kategori",
                        modifier = Modifier.size(16.dp),
                        tint = if (selected) Color.White else Color.DarkGray
                    )
                }
            }
        }
    }
}

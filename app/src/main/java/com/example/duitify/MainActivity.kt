
package com.example.duitify

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.duitify.data.local.entity.TransactionEntity
import com.example.duitify.ui.components.BottomNavDestination
import com.example.duitify.ui.components.FloatingBottomNavigationBar
import com.example.duitify.ui.screens.categories.CategoryScreen
import com.example.duitify.ui.screens.currency.CurrencyInformationScreen
import com.example.duitify.ui.screens.dashboard.DashboardScreen
import com.example.duitify.ui.screens.editprofile.EditProfileScreen
import com.example.duitify.ui.screens.history.HistoryScreen
import com.example.duitify.ui.screens.profile.ProfileScreen
import com.example.duitify.ui.screens.profile.RegisterScreen
import com.example.duitify.ui.screens.personalinformation.PersonalInformationScreen
import com.example.duitify.ui.screens.preferences.AppPreferencesScreen
import com.example.duitify.ui.screens.statistics.StatisticsScreen
import com.example.duitify.ui.screens.report.MonthlyReportScreen
import com.example.duitify.ui.screens.transaction.AddTransactionModal
import com.example.duitify.ui.screens.transaction.EditTransactionScreen
import com.example.duitify.ui.screens.transaction.EditTransactionDraft
import com.example.duitify.ui.screens.transaction.TransactionDetailScreen
import com.example.duitify.ui.screens.transaction.TransactionDraft
import com.example.duitify.ui.screens.transaction.TransactionType
import com.example.duitify.ui.theme.DuitifyTheme
import com.example.duitify.viewmodel.AccountViewModel
import com.example.duitify.viewmodel.AppPreferencesViewModel
import com.example.duitify.viewmodel.CategoryViewModel
import com.example.duitify.viewmodel.DuitifyViewModelFactory
import com.example.duitify.viewmodel.MonthlyReportViewModel
import com.example.duitify.viewmodel.StatisticsViewModel
import com.example.duitify.viewmodel.TransactionViewModel
import kotlinx.coroutines.delay

private val SuccessGreen = Color(0xFF16A36A)
private val SuccessRed = Color(0xFFE05252)

private enum class DuitifyScreen {
    HOME,
    HISTORY,
    STATISTICS,
    MONTHLY_REPORT,
    PROFILE,
    REGISTER,
    CATEGORIES,
    DETAIL,
    EDIT,
    EDIT_PROFILE,
    PERSONAL_INFORMATION,
    CURRENCY_INFORMATION,
    APP_PREFERENCES
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DuitifyApp()
        }
    }
}

@Composable
fun DuitifyApp() {

    val context = LocalContext.current

    // VIEWMODEL FACTORY
    val factory = remember(context) {
        DuitifyViewModelFactory(context)
    }

    // VIEWMODEL
    val accountViewModel: AccountViewModel = viewModel(
        factory = factory
    )

    val transactionViewModel: TransactionViewModel = viewModel(
        factory = factory
    )

    val categoryViewModel: CategoryViewModel = viewModel(
        factory = factory
    )

    val statisticsViewModel: StatisticsViewModel = viewModel(
        factory = factory
    )

    val monthlyReportViewModel: MonthlyReportViewModel = viewModel(
        factory = factory
    )

    val appPreferencesViewModel: AppPreferencesViewModel = viewModel(
        factory = factory
    )

    // DATA AKUN
    val account by accountViewModel.account.collectAsState()
    val registrationState by accountViewModel.registrationState.collectAsState()
    val profileState by accountViewModel.profileState.collectAsState()

    // DATA APP PREFERENCES
    val appPreferences by appPreferencesViewModel.preferences.collectAsState()

    // MATA UANG AKUN
    val accountCurrency = account?.currency ?: "IDR"

    // DATA DASHBOARD
    val monthlyIncome by transactionViewModel.monthlyIncome.collectAsState()
    val monthlyExpense by transactionViewModel.monthlyExpense.collectAsState()
    val allTimeIncome by transactionViewModel.allTimeIncome.collectAsState()
    val allTimeExpense by transactionViewModel.allTimeExpense.collectAsState()

    // DATA TRANSAKSI DAN KATEGORI
    val transactions by transactionViewModel.transactions.collectAsState()
    val categories by categoryViewModel.categories.collectAsState()

    // DATA STATISTICS
    val selectedGraph by statisticsViewModel.selectedGraph.collectAsState()
    val statisticsFilter by statisticsViewModel.filter.collectAsState()
    val statisticsSummary by statisticsViewModel.summary.collectAsState()
    val statisticsTransactions by statisticsViewModel.transactions.collectAsState()
    val monthlySummaries by statisticsViewModel.monthlySummaries.collectAsState()
    val categorySummaries by statisticsViewModel.categorySummaries.collectAsState()

    // DATA MONTHLY REPORT
    val monthlyReport by monthlyReportViewModel.report.collectAsState()

    // KATEGORI BERDASARKAN JENIS TRANSAKSI
    val incomeCategories = categories
        .filter { it.type == "INCOME" }
        .map { it.name }

    val expenseCategories = categories
        .filter { it.type == "EXPENSE" }
        .map { it.name }

    // NAVIGASI
    var selectedDestination by remember {
        mutableStateOf(BottomNavDestination.HOME)
    }

    var currentScreen by remember {
        mutableStateOf(DuitifyScreen.HOME)
    }

    var selectedTransaction by remember {
        mutableStateOf<TransactionEntity?>(null)
    }

    // MENYIMPAN HALAMAN ASAL DETAIL TRANSAKSI
    var detailReturnScreen by remember {
        mutableStateOf(DuitifyScreen.HISTORY)
    }

    // MODAL DAN OVERLAY
    var showAddTransaction by remember {
        mutableStateOf(false)
    }

    var showSuccess by remember {
        mutableStateOf(false)
    }

    var successType by remember {
        mutableStateOf(TransactionType.INCOME)
    }

    var successMessage by remember {
        mutableStateOf("Transaksi berhasil!")
    }

    var successDestination by remember {
        mutableStateOf(BottomNavDestination.HOME)
    }

    // HASIL REGISTRASI
    LaunchedEffect(registrationState) {
        when {
            registrationState.isSuccess -> {
                Toast.makeText(
                    context,
                    "Akun berhasil dibuat!",
                    Toast.LENGTH_SHORT
                ).show()

                currentScreen = DuitifyScreen.PROFILE
                selectedDestination = BottomNavDestination.PROFILE

                accountViewModel.resetRegistrationState()
            }

            registrationState.errorMessage != null -> {
                Toast.makeText(
                    context,
                    registrationState.errorMessage,
                    Toast.LENGTH_LONG
                ).show()

                accountViewModel.resetRegistrationState()
            }
        }
    }

    // HASIL PERUBAHAN PROFIL
    LaunchedEffect(profileState) {
        when {
            profileState.isSuccess -> {
                Toast.makeText(
                    context,
                    "Profil berhasil diperbarui!",
                    Toast.LENGTH_SHORT
                ).show()
            }

            profileState.errorMessage != null -> {
                Toast.makeText(
                    context,
                    profileState.errorMessage,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // OVERLAY TRANSAKSI BERHASIL
    LaunchedEffect(showSuccess) {
        if (showSuccess) {
            delay(2_000)

            showSuccess = false

            selectedDestination = successDestination

            currentScreen = when (successDestination) {
                BottomNavDestination.HOME -> DuitifyScreen.HOME
                BottomNavDestination.HISTORY -> DuitifyScreen.HISTORY
                BottomNavDestination.STATISTICS -> DuitifyScreen.STATISTICS
                BottomNavDestination.PROFILE -> DuitifyScreen.PROFILE
            }
        }
    }

    val successColor = if (
        successType == TransactionType.INCOME
    ) {
        SuccessGreen
    } else {
        SuccessRed
    }

    val screenBlurred = showAddTransaction || showSuccess

    // VISIBILITAS BOTTOM NAVIGATION
    val showBottomNavigation = currentScreen in listOf(
        DuitifyScreen.HOME,
        DuitifyScreen.HISTORY,
        DuitifyScreen.STATISTICS,
        DuitifyScreen.PROFILE
    )

    DuitifyTheme(
        themeMode = appPreferences.themeMode
    ) {
        Box(Modifier.fillMaxSize()) {

            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .blur(
                        if (screenBlurred) 8.dp else 0.dp
                    ),
                bottomBar = {
                    if (showBottomNavigation) {
                        FloatingBottomNavigationBar(
                            selectedDestination = selectedDestination,
                            onDestinationSelected = { destination ->

                                selectedDestination = destination

                                currentScreen = when (destination) {
                                    BottomNavDestination.HOME ->
                                        DuitifyScreen.HOME

                                    BottomNavDestination.HISTORY ->
                                        DuitifyScreen.HISTORY

                                    BottomNavDestination.STATISTICS ->
                                        DuitifyScreen.STATISTICS

                                    BottomNavDestination.PROFILE ->
                                        DuitifyScreen.PROFILE
                                }
                            },
                            onAddClick = {
                                if (!showSuccess) {
                                    showAddTransaction = true
                                }
                            }
                        )
                    }
                }
            ) { innerPadding ->

                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {

                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            slideInHorizontally(
                                initialOffsetX = { it },
                                animationSpec = tween(300)
                            ) + fadeIn(
                                animationSpec = tween(250)
                            ) togetherWith
                                slideOutHorizontally(
                                    targetOffsetX = { -it / 4 },
                                    animationSpec = tween(250)
                                ) + fadeOut(
                                    animationSpec = tween(200)
                                )
                        },
                        label = "MainNavigation"
                    ) { screen ->

                        when (screen) {

                            // DASHBOARD
                            DuitifyScreen.HOME -> {
                                DashboardScreen(
                                    monthlyIncome = monthlyIncome,
                                    monthlyExpense = monthlyExpense,
                                    allTimeIncome = allTimeIncome,
                                    allTimeExpense = allTimeExpense,
                                    currency = accountCurrency
                                )
                            }

                            // HISTORY
                            DuitifyScreen.HISTORY -> {
                                HistoryScreen(
                                    transactions = transactions,
                                    currency = accountCurrency,
                                    onManageCategories = {
                                        currentScreen = DuitifyScreen.CATEGORIES
                                    },
                                    onTransactionClick = { transaction ->
                                        selectedTransaction = transaction
                                        detailReturnScreen = DuitifyScreen.HISTORY
                                        currentScreen = DuitifyScreen.DETAIL
                                    }
                                )
                            }

                            // STATISTICS
                            DuitifyScreen.STATISTICS -> {
                                StatisticsScreen(
                                    selectedGraph = selectedGraph,
                                    filter = statisticsFilter,
                                    summary = statisticsSummary,
                                    monthlySummaries = monthlySummaries,
                                    categorySummaries = categorySummaries,
                                    transactions = statisticsTransactions,
                                    categories = categories,
                                    currency = accountCurrency,

                                    onGraphSelected = { graph ->
                                        statisticsViewModel.selectGraph(graph)
                                    },

                                    onTypeSelected = { type ->
                                        statisticsViewModel.setTransactionType(type)
                                    },

                                    onCategorySelected = { categoryId ->
                                        statisticsViewModel.setCategory(categoryId)
                                    },

                                    onMonthSelected = { month ->
                                        statisticsViewModel.setMonth(month)
                                    },

                                    onSearchChanged = { keyword ->
                                        statisticsViewModel.setSearchKeyword(keyword)
                                    },

                                    onResetFilters = {
                                        statisticsViewModel.resetFilters()
                                    },

                                    onTransactionClick = { transaction ->
                                        selectedTransaction = transaction
                                        detailReturnScreen = DuitifyScreen.STATISTICS
                                        currentScreen = DuitifyScreen.DETAIL
                                    },

                                    onMonthlyReportClick = {
                                        currentScreen = DuitifyScreen.MONTHLY_REPORT
                                    }
                                )
                            }

                            // MONTHLY REPORT
                            DuitifyScreen.MONTHLY_REPORT -> {
                                MonthlyReportScreen(
                                    report = monthlyReport,
                                    currency = accountCurrency,
                                    onBack = {
                                        currentScreen = DuitifyScreen.STATISTICS
                                    },
                                    onPreviousMonth = {
                                        monthlyReportViewModel.goToPreviousMonth()
                                    },
                                    onNextMonth = {
                                        monthlyReportViewModel.goToNextMonth()
                                    }
                                )
                            }

                            // PROFILE
                            DuitifyScreen.PROFILE -> {
                                ProfileScreen(
                                    isLoggedIn = account != null,
                                    userName = account?.name.orEmpty(),
                                    userEmail = account?.email.orEmpty(),
                                    currency = accountCurrency,

                                    onCreateAccount = {
                                        accountViewModel.resetRegistrationState()
                                        currentScreen = DuitifyScreen.REGISTER
                                    },

                                    onEditProfile = {
                                        accountViewModel.resetProfileState()
                                        currentScreen = DuitifyScreen.EDIT_PROFILE
                                    },

                                    onPersonalInformation = {
                                        currentScreen = DuitifyScreen.PERSONAL_INFORMATION
                                    },

                                    onPreferences = {
                                        currentScreen = DuitifyScreen.APP_PREFERENCES
                                    },

                                    onCurrencyInformation = {
                                        currentScreen = DuitifyScreen.CURRENCY_INFORMATION
                                    },

                                    onAbout = {
                                        Toast.makeText(
                                            context,
                                            "About Duitify akan segera dibuat.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },

                                    onLogout = {
                                        Toast.makeText(
                                            context,
                                            "Fitur keluar akun belum tersedia.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                            }

                            // REGISTER
                            DuitifyScreen.REGISTER -> {
                                RegisterScreen(
                                    onBack = {
                                        accountViewModel.resetRegistrationState()
                                        currentScreen = DuitifyScreen.PROFILE
                                    },
                                    onRegister = { name, email, password, currency ->
                                        accountViewModel.register(
                                            name = name,
                                            email = email,
                                            password = password,
                                            currency = currency
                                        )
                                    }
                                )
                            }

                            // KATEGORI
                            DuitifyScreen.CATEGORIES -> {
                                CategoryScreen(
                                    categories = categories,
                                    transactions = transactions,
                                    currency = accountCurrency,
                                    onBack = {
                                        currentScreen = DuitifyScreen.HISTORY
                                    }
                                )
                            }

                            // DETAIL TRANSAKSI
                            DuitifyScreen.DETAIL -> {
                                val transaction = selectedTransaction

                                if (transaction != null) {
                                    TransactionDetailScreen(
                                        transaction = transaction,
                                        currency = accountCurrency,
                                        onBack = {
                                            currentScreen = detailReturnScreen
                                        },
                                        onEdit = { selected ->
                                            selectedTransaction = selected
                                            currentScreen = DuitifyScreen.EDIT
                                        },
                                        onDelete = { selected ->

                                            transactionViewModel.deleteTransaction(
                                                transaction = selected
                                            ) { result ->

                                                result.onSuccess {

                                                    Toast.makeText(
                                                        context,
                                                        "Transaksi berhasil dihapus.",
                                                        Toast.LENGTH_SHORT
                                                    ).show()

                                                    selectedTransaction = null

                                                    selectedDestination =
                                                        if (detailReturnScreen == DuitifyScreen.STATISTICS) {
                                                            BottomNavDestination.STATISTICS
                                                        } else {
                                                            BottomNavDestination.HISTORY
                                                        }

                                                    currentScreen = detailReturnScreen
                                                }

                                                result.onFailure { exception ->

                                                    Toast.makeText(
                                                        context,
                                                        "Gagal menghapus transaksi: ${
                                                            exception.message ?: "Terjadi kesalahan."
                                                        }",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                }
                                            }
                                        }
                                    )
                                }
                            }

                            // EDIT TRANSAKSI
                            DuitifyScreen.EDIT -> {
                                val transaction = selectedTransaction

                                if (transaction != null) {
                                    EditTransactionScreen(
                                        transaction = transaction,
                                        incomeCategories = incomeCategories,
                                        expenseCategories = expenseCategories,
                                        currency = accountCurrency,
                                        onBack = {
                                            currentScreen = DuitifyScreen.DETAIL
                                        },
                                        onSave = { draft: EditTransactionDraft ->

                                            val transactionType = when (draft.type) {
                                                TransactionType.INCOME -> "INCOME"
                                                TransactionType.EXPENSE -> "EXPENSE"
                                            }

                                            transactionViewModel.updateTransaction(
                                                transaction = transaction,
                                                categoryName = draft.category,
                                                type = transactionType,
                                                amount = draft.amount,
                                                note = draft.note
                                            ) { result ->

                                                result.onSuccess {

                                                    successType = draft.type
                                                    successMessage =
                                                        "Perubahan transaksi berhasil disimpan!"

                                                    successDestination =
                                                        if (detailReturnScreen == DuitifyScreen.STATISTICS) {
                                                            BottomNavDestination.STATISTICS
                                                        } else {
                                                            BottomNavDestination.HISTORY
                                                        }

                                                    showSuccess = true
                                                }

                                                result.onFailure { exception ->

                                                    Toast.makeText(
                                                        context,
                                                        "Gagal memperbarui transaksi: ${
                                                            exception.message ?: "Terjadi kesalahan."
                                                        }",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                }
                                            }
                                        }
                                    )
                                }
                            }

                            // EDIT PROFILE
                            DuitifyScreen.EDIT_PROFILE -> {
                                val currentAccount = account

                                if (currentAccount != null) {
                                    EditProfileScreen(
                                        userName = currentAccount.name,
                                        userEmail = currentAccount.email,
                                        isLoading = profileState.isLoading,
                                        isSuccess = profileState.isSuccess,
                                        errorMessage = profileState.errorMessage,

                                        onBack = {
                                            accountViewModel.resetProfileState()
                                            currentScreen = DuitifyScreen.PROFILE
                                        },

                                        onSave = { newName ->
                                            accountViewModel.updateProfile(newName)
                                        },

                                        onResetState = {
                                            accountViewModel.resetProfileState()
                                        }
                                    )
                                } else {
                                    currentScreen = DuitifyScreen.PROFILE
                                }
                            }

                            // PERSONAL INFORMATION
                            DuitifyScreen.PERSONAL_INFORMATION -> {
                                val currentAccount = account

                                if (currentAccount != null) {
                                    PersonalInformationScreen(
                                        userName = currentAccount.name,
                                        userEmail = currentAccount.email,
                                        createdAt = currentAccount.createdAt,
                                        onBack = {
                                            currentScreen = DuitifyScreen.PROFILE
                                        }
                                    )
                                } else {
                                    currentScreen = DuitifyScreen.PROFILE
                                }
                            }

                            // CURRENCY INFORMATION
                            DuitifyScreen.CURRENCY_INFORMATION -> {
                                if (account != null) {
                                    CurrencyInformationScreen(
                                        currency = accountCurrency,
                                        onBack = {
                                            currentScreen = DuitifyScreen.PROFILE
                                        }
                                    )
                                } else {
                                    currentScreen = DuitifyScreen.PROFILE
                                }
                            }

                            // APP PREFERENCES
                            DuitifyScreen.APP_PREFERENCES -> {
                                AppPreferencesScreen(
                                    themeMode = appPreferences.themeMode,
                                    notificationsEnabled = appPreferences.notificationsEnabled,

                                    onThemeChange = { themeMode ->
                                        appPreferencesViewModel.updateThemeMode(themeMode)
                                    },

                                    onNotificationsChange = { enabled ->
                                        appPreferencesViewModel.updateNotifications(enabled)
                                    },

                                    onBack = {
                                        currentScreen = DuitifyScreen.PROFILE
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // MODAL TAMBAH TRANSAKSI
            AnimatedVisibility(
                visible = showAddTransaction,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(180))
            ) {
                AddTransactionModal(
                    currency = accountCurrency,
                    onDismiss = {
                        showAddTransaction = false
                    },
                    onSave = { transaction: TransactionDraft ->

                        val transactionType = when (transaction.type) {
                            TransactionType.INCOME -> "INCOME"
                            TransactionType.EXPENSE -> "EXPENSE"
                        }

                        transactionViewModel.saveTransaction(
                            amount = transaction.amount,
                            categoryName = transaction.category,
                            type = transactionType
                        ) { result ->

                            result.onSuccess {

                                successType = transaction.type
                                successMessage =
                                    "Penambahan transaksi berhasil!"

                                successDestination =
                                    BottomNavDestination.HOME

                                showAddTransaction = false
                                showSuccess = true
                            }

                            result.onFailure { exception ->

                                Toast.makeText(
                                    context,
                                    "Gagal menyimpan transaksi: ${
                                        exception.message ?: "Terjadi kesalahan."
                                    }",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                )
            }

            // OVERLAY TRANSAKSI BERHASIL
            AnimatedVisibility(
                visible = showSuccess,
                enter = fadeIn(tween(250)),
                exit = fadeOut(tween(250))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            successColor.copy(alpha = 0.28f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        AnimatedVisibility(
                            visible = showSuccess,
                            enter = fadeIn(tween(650)) +
                                scaleIn(
                                    initialScale = 0.35f,
                                    animationSpec = tween(850)
                                )
                        ) {
                            Surface(
                                modifier = Modifier.size(88.dp),
                                shape = CircleShape,
                                color = Color.White,
                                shadowElevation = 12.dp
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Berhasil",
                                        tint = successColor,
                                        modifier = Modifier.size(54.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = successMessage,
                            modifier = Modifier.padding(top = 22.dp),
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

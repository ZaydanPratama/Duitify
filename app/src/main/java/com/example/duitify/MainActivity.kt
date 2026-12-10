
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import com.example.duitify.ui.components.LocalizedText as Text
import com.example.duitify.ui.components.localizedString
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.duitify.data.local.entity.CategoryEntity
import com.example.duitify.data.local.entity.TransactionEntity
import com.example.duitify.ui.components.BottomNavDestination
import com.example.duitify.ui.components.FloatingBottomNavigationBar
import com.example.duitify.ui.screens.about.AboutScreen
import com.example.duitify.ui.screens.categories.CategoryScreen
import com.example.duitify.ui.screens.currency.CurrencyInformationScreen
import com.example.duitify.ui.screens.dashboard.DashboardScreen
import com.example.duitify.ui.screens.editprofile.EditProfileScreen
import com.example.duitify.ui.screens.history.HistoryScreen
import com.example.duitify.ui.screens.profile.ProfileScreen
import com.example.duitify.ui.screens.profile.LoginScreen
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
import com.example.duitify.ui.theme.ProvideAppLanguage
import com.example.duitify.ui.theme.DuitifyTheme
import com.example.duitify.ui.theme.ExpenseRed
import com.example.duitify.ui.theme.IncomeGreen
import com.example.duitify.viewmodel.AccountViewModel
import com.example.duitify.viewmodel.AppPreferencesViewModel
import com.example.duitify.viewmodel.CategoryViewModel
import com.example.duitify.viewmodel.DuitifyViewModelFactory
import com.example.duitify.viewmodel.MonthlyReportViewModel
import com.example.duitify.viewmodel.StatisticsViewModel
import com.example.duitify.viewmodel.TransactionViewModel
import kotlinx.coroutines.delay

private enum class DuitifyScreen {
    HOME,
    HISTORY,
    STATISTICS,
    MONTHLY_REPORT,
    PROFILE,
    REGISTER,
    LOGIN,
    ABOUT,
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
    val account by accountViewModel.account.collectAsStateWithLifecycle()
    val registrationState by accountViewModel.registrationState.collectAsState()
    val profileState by accountViewModel.profileState.collectAsState()
    val isLoggedIn by accountViewModel.isLoggedIn.collectAsStateWithLifecycle()
    val sessionOperationState by accountViewModel.sessionOperationState.collectAsState()

    // DATA APP PREFERENCES
    val appPreferences by appPreferencesViewModel.preferences.collectAsState()

    // MATA UANG AKUN
    val accountCurrency = account?.currency ?: "IDR"

    // DATA DASHBOARD
    val monthlyIncome by transactionViewModel.monthlyIncome
        .collectAsStateWithLifecycle()
    val monthlyExpense by transactionViewModel.monthlyExpense
        .collectAsStateWithLifecycle()
    val dashboardMonthSummary by transactionViewModel.dashboardMonthSummary
        .collectAsStateWithLifecycle()
    val allTimeIncome by transactionViewModel.allTimeIncome.collectAsState()
    val allTimeExpense by transactionViewModel.allTimeExpense.collectAsState()

    // DATA TRANSAKSI DAN KATEGORI
    val transactions by transactionViewModel.transactions.collectAsState()
    val recentTransactions by transactionViewModel.recentTransactions
        .collectAsStateWithLifecycle()
    val weeklyCashFlow by transactionViewModel.weeklyCashFlow
        .collectAsStateWithLifecycle()
    val categories by categoryViewModel.categories.collectAsState()

    // DATA STATISTICS
    val selectedGraph by statisticsViewModel.selectedGraph.collectAsState()
    val statisticsFilter by statisticsViewModel.filter.collectAsState()
    val statisticsSummary by statisticsViewModel.summary.collectAsState()
    val statisticsTransactions by statisticsViewModel.transactions.collectAsState()
    val monthlySummaries by statisticsViewModel.monthlySummaries
        .collectAsStateWithLifecycle()
    val categorySummaries by statisticsViewModel.categorySummaries.collectAsState()

    // DATA MONTHLY REPORT
    val monthlyReport by monthlyReportViewModel.report.collectAsStateWithLifecycle()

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

    var categoriesReturnScreen by remember {
        mutableStateOf(DuitifyScreen.HISTORY)
    }

    var monthlyReportReturnScreen by remember {
        mutableStateOf(DuitifyScreen.STATISTICS)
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
                    localizedString("Akun berhasil dibuat!", appPreferences.language),
                    Toast.LENGTH_SHORT
                ).show()

                currentScreen = DuitifyScreen.PROFILE
                selectedDestination = BottomNavDestination.PROFILE

                accountViewModel.resetRegistrationState()
            }

            registrationState.errorMessage != null -> {
                Toast.makeText(
                    context,
                    localizedString(registrationState.errorMessage ?: "", appPreferences.language),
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
                    localizedString("Profil berhasil diperbarui!", appPreferences.language),
                    Toast.LENGTH_SHORT
                ).show()
            }

            profileState.errorMessage != null -> {
                Toast.makeText(
                    context,
                    localizedString(profileState.errorMessage ?: "", appPreferences.language),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    LaunchedEffect(sessionOperationState) {
        when {
            sessionOperationState.isSuccess -> {
                currentScreen = DuitifyScreen.PROFILE
                selectedDestination = BottomNavDestination.PROFILE
                accountViewModel.resetSessionOperationState()
            }

            sessionOperationState.errorMessage != null -> {
                if (currentScreen != DuitifyScreen.LOGIN) {
                    Toast.makeText(
                        context,
                        localizedString(sessionOperationState.errorMessage ?: "", appPreferences.language),
                        Toast.LENGTH_LONG
                    ).show()
                    accountViewModel.resetSessionOperationState()
                }
            }
        }
    }

    LaunchedEffect(isLoggedIn) {
        if (
            !isLoggedIn &&
            currentScreen in listOf(
                DuitifyScreen.EDIT_PROFILE,
                DuitifyScreen.PERSONAL_INFORMATION,
                DuitifyScreen.CURRENCY_INFORMATION
            )
        ) {
            currentScreen = DuitifyScreen.PROFILE
            selectedDestination = BottomNavDestination.PROFILE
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
        IncomeGreen
    } else {
        ExpenseRed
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
        ProvideAppLanguage(
            language = appPreferences.language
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
                                    currency = accountCurrency,
                                    userName = account?.name
                                        ?.takeIf { isLoggedIn && it.isNotBlank() }
                                        ?: "Guest",
                                    recentTransactions = recentTransactions,
                                    weeklyCashFlow = weeklyCashFlow,
                                    dashboardMonthSummary = dashboardMonthSummary,
                                    onHistoryClick = {
                                        selectedDestination = BottomNavDestination.HISTORY
                                        currentScreen = DuitifyScreen.HISTORY
                                    },
                                    onCategoriesClick = {
                                        categoriesReturnScreen = DuitifyScreen.HOME
                                        currentScreen = DuitifyScreen.CATEGORIES
                                    },
                                    onStatisticsClick = {
                                        selectedDestination = BottomNavDestination.STATISTICS
                                        currentScreen = DuitifyScreen.STATISTICS
                                    },
                                    onMonthlyReportClick = {
                                        monthlyReportReturnScreen = DuitifyScreen.HOME
                                        currentScreen = DuitifyScreen.MONTHLY_REPORT
                                    }
                                )
                            }

                            // HISTORY
                            DuitifyScreen.HISTORY -> {
                                HistoryScreen(
                                    transactions = transactions,
                                    currency = accountCurrency,
                                    onManageCategories = {
                                        categoriesReturnScreen = DuitifyScreen.HISTORY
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
                                        monthlyReportReturnScreen = DuitifyScreen.STATISTICS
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
                                        currentScreen = monthlyReportReturnScreen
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
                                    isLoggedIn = isLoggedIn,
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

                                    onLogin = {
                                        accountViewModel.resetSessionOperationState()
                                        currentScreen = DuitifyScreen.LOGIN
                                    },

                                    onAbout = {
                                        currentScreen = DuitifyScreen.ABOUT
                                    },

                                    onLogout = {
                                        accountViewModel.logout()
                                    }
                                )
                            }

                            // LOGIN
                            DuitifyScreen.LOGIN -> {
                                LoginScreen(
                                    isLoading = sessionOperationState.isLoading,
                                    errorMessage = sessionOperationState.errorMessage,
                                    onBack = {
                                        accountViewModel.resetSessionOperationState()
                                        currentScreen = DuitifyScreen.PROFILE
                                    },
                                    onLogin = { email, password ->
                                        accountViewModel.login(email, password)
                                    }
                                )
                            }

                            // ABOUT
                            DuitifyScreen.ABOUT -> {
                                AboutScreen(
                                    onBack = {
                                        currentScreen = DuitifyScreen.PROFILE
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
                                        currentScreen = categoriesReturnScreen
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
                                                        localizedString(
                                                            "Transaksi berhasil dihapus.",
                                                            appPreferences.language
                                                        ),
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

                                if (isLoggedIn && currentAccount != null) {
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

                                if (isLoggedIn && currentAccount != null) {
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
                                if (isLoggedIn && account != null) {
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
                                    language = appPreferences.language,
                                    notificationsEnabled = appPreferences.notificationsEnabled,

                                    onThemeChange = { themeMode ->
                                        appPreferencesViewModel.updateThemeMode(themeMode)
                                    },

                                    onLanguageChange = { language ->
                                        appPreferencesViewModel.updateLanguage(language)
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
            }

            // MODAL TAMBAH TRANSAKSI
            AnimatedVisibility(
                visible = showAddTransaction,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(180))
            ) {
                AddTransactionModal(
                    currency = accountCurrency,
                    storedCategories = categories,
                    onDismiss = {
                        showAddTransaction = false
                    },
                    onCreateCategory = { category, onResult ->
                        categoryViewModel.insertCategory(category) { result ->
                            onResult(result)
                            result.onFailure {
                                Toast.makeText(
                                    context,
                                    localizedString(
                                        "Failed to save category.",
                                        appPreferences.language
                                    ),
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    },
                    onUpdateCategory = { category, onResult ->
                        categoryViewModel.updateCategory(category) { result ->
                            onResult(result)
                            result.onFailure {
                                Toast.makeText(
                                    context,
                                    localizedString(
                                        "Failed to update category.",
                                        appPreferences.language
                                    ),
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    },
                    onDeleteCategory = { category, onResult ->
                        categoryViewModel.deleteCategory(category) { result ->
                            onResult(result)
                            result.onFailure {
                                Toast.makeText(
                                    context,
                                    localizedString(
                                        "Failed to delete category. It may be in use by existing transactions.",
                                        appPreferences.language
                                    ),
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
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
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 12.dp
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = localizedString(
                                            "Success",
                                            appPreferences.language
                                        ),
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

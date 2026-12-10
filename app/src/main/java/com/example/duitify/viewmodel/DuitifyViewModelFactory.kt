
package com.example.duitify.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.duitify.data.local.database.DuitifyDatabase
import com.example.duitify.data.preferences.AppPreferencesDataStore
import com.example.duitify.data.repository.AccountRepository
import com.example.duitify.data.repository.CategoryRepository
import com.example.duitify.data.repository.TransactionRepository

class DuitifyViewModelFactory(
    context: Context
) : ViewModelProvider.Factory {

    private val appContext = context.applicationContext

    private val database = DuitifyDatabase.getDatabase(appContext)

    private val accountRepository =
        AccountRepository(database.accountDao())

    private val categoryRepository =
        CategoryRepository(database.categoryDao())

    private val transactionRepository =
        TransactionRepository(database.transactionDao())

    private val preferencesDataStore =
        AppPreferencesDataStore(appContext)

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        return when {

            modelClass.isAssignableFrom(AccountViewModel::class.java) -> {
                AccountViewModel(
                    accountRepository,
                    preferencesDataStore
                ) as T
            }

            modelClass.isAssignableFrom(CategoryViewModel::class.java) -> {
                CategoryViewModel(categoryRepository) as T
            }

            modelClass.isAssignableFrom(TransactionViewModel::class.java) -> {
                TransactionViewModel(
                    transactionRepository,
                    categoryRepository
                ) as T
            }

            modelClass.isAssignableFrom(StatisticsViewModel::class.java) -> {
                StatisticsViewModel(
                    transactionRepository,
                    categoryRepository
                ) as T
            }

            modelClass.isAssignableFrom(MonthlyReportViewModel::class.java) -> {
                MonthlyReportViewModel(transactionRepository) as T
            }

            modelClass.isAssignableFrom(AppPreferencesViewModel::class.java) -> {
                AppPreferencesViewModel(preferencesDataStore) as T
            }

            else -> throw IllegalArgumentException(
                "Unknown ViewModel class: ${modelClass.name}"
            )
        }
    }
}

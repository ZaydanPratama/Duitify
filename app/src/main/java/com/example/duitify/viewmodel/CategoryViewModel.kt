
package com.example.duitify.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duitify.data.local.entity.CategoryEntity
import com.example.duitify.data.repository.CategoryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

class CategoryViewModel(
    private val repository: CategoryRepository
) : ViewModel() {

    // Mengambil seluruh kategori
    val categories: StateFlow<List<CategoryEntity>> =
        repository.getAllCategories().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // Mengambil kategori berdasarkan jenis transaksi
    fun getCategoriesByType(type: String): StateFlow<List<CategoryEntity>> {
        return repository.getCategoriesByType(type).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
    }

    // Menambahkan kategori
    fun insertCategory(
        category: CategoryEntity,
        onResult: (Result<Long>) -> Unit
    ) {
        viewModelScope.launch {
            try {
                onResult(Result.success(repository.insertCategory(category)))
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                onResult(Result.failure(exception))
            }
        }
    }

    // Mengubah kategori
    fun updateCategory(
        category: CategoryEntity,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.updateCategory(category)
                onResult(Result.success(Unit))
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                onResult(Result.failure(exception))
            }
        }
    }

    // Menghapus kategori
    fun deleteCategory(
        category: CategoryEntity,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.deleteCategory(category)
                onResult(Result.success(Unit))
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                onResult(Result.failure(exception))
            }
        }
    }
}

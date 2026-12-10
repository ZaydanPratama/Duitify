
package com.example.duitify.data.repository

import com.example.duitify.data.local.dao.CategoryDao
import com.example.duitify.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

class CategoryRepository(
    private val categoryDao: CategoryDao
) {

    // Mengambil seluruh kategori
    fun getAllCategories(): Flow<List<CategoryEntity>> =
        categoryDao.getAllCategories()

    // Mengambil kategori berdasarkan jenis transaksi
    fun getCategoriesByType(type: String): Flow<List<CategoryEntity>> =
        categoryDao.getCategoriesByType(type)

    // Mengambil kategori berdasarkan ID
    suspend fun getCategoryById(categoryId: Long): CategoryEntity? =
        categoryDao.getCategoryById(categoryId)

    // Mengambil kategori berdasarkan nama dan jenis transaksi
    suspend fun getCategoryByNameAndType(
        name: String,
        type: String
    ): CategoryEntity? =
        categoryDao.getCategoryByNameAndType(name, type)

    // Menambahkan kategori baru
    suspend fun insertCategory(category: CategoryEntity): Long =
        categoryDao.insertCategory(category)

    // Mengubah kategori
    suspend fun updateCategory(category: CategoryEntity) =
        categoryDao.updateCategory(category)

    // Menghapus kategori
    suspend fun deleteCategory(category: CategoryEntity) =
        categoryDao.deleteCategory(category)
}


package com.example.duitify.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.duitify.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    // Mengambil seluruh kategori
    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    // Mengambil kategori berdasarkan jenis transaksi
    @Query("SELECT * FROM categories WHERE type = :type ORDER BY name ASC")
    fun getCategoriesByType(type: String): Flow<List<CategoryEntity>>

    // Mengambil kategori berdasarkan ID
    @Query("SELECT * FROM categories WHERE id = :categoryId")
    suspend fun getCategoryById(categoryId: Long): CategoryEntity?

    // Mengambil kategori berdasarkan nama dan jenis transaksi
    @Query(
        "SELECT * FROM categories " +
        "WHERE name = :name AND type = :type LIMIT 1"
    )
    suspend fun getCategoryByNameAndType(
        name: String,
        type: String
    ): CategoryEntity?

    // Menambahkan kategori baru
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategory(category: CategoryEntity): Long

    // Mengubah kategori
    @Update
    suspend fun updateCategory(category: CategoryEntity)

    // Menghapus kategori
    @Delete
    suspend fun deleteCategory(category: CategoryEntity)
}

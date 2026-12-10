
package com.example.duitify.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.duitify.data.local.entity.AccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {

    @Query("SELECT * FROM accounts WHERE id = 1 LIMIT 1")
    fun getAccount(): Flow<AccountEntity?>

    @Query("SELECT * FROM accounts WHERE id = 1 LIMIT 1")
    suspend fun getAccountOnce(): AccountEntity?

    @Query("SELECT * FROM accounts WHERE email = :email LIMIT 1")
    suspend fun getAccountByEmail(email: String): AccountEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: AccountEntity)

    @Query("UPDATE accounts SET name = :name WHERE id = 1")
    suspend fun updateName(name: String)
}

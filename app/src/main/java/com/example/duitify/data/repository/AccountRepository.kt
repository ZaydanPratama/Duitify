
package com.example.duitify.data.repository

import com.example.duitify.data.local.dao.AccountDao
import com.example.duitify.data.local.entity.AccountEntity
import com.example.duitify.data.security.PasswordHasher
import kotlinx.coroutines.flow.Flow

class AccountRepository(
    private val accountDao: AccountDao
) {

    fun getAccount(): Flow<AccountEntity?> {
        return accountDao.getAccount()
    }

    suspend fun getAccountOnce(): AccountEntity? {
        return accountDao.getAccountOnce()
    }

    suspend fun createAccount(
        name: String,
        email: String,
        password: String,
        currency: String
    ): Result<Unit> {
        return runCatching {
            val normalizedName = name.trim()
            val normalizedEmail = email.trim().lowercase()

            require(normalizedName.isNotBlank()) {
                "Nama lengkap wajib diisi."
            }

            require(normalizedEmail.isNotBlank()) {
                "Email wajib diisi."
            }

            require(password.length >= 8) {
                "Password minimal 8 karakter."
            }

            require(currency in listOf("IDR", "USD", "SGD", "MYR")) {
                "Mata uang tidak valid."
            }

            check(accountDao.getAccountOnce() == null) {
                "Akun sudah terdaftar di perangkat ini."
            }

            check(accountDao.getAccountByEmail(normalizedEmail) == null) {
                "Email sudah digunakan."
            }

            val hashedPassword = PasswordHasher.hash(password)

            val account = AccountEntity(
                id = 1,
                name = normalizedName,
                email = normalizedEmail,
                passwordHash = hashedPassword.hash,
                passwordSalt = hashedPassword.salt,
                currency = currency
            )

            accountDao.insertAccount(account)
        }
    }

    suspend fun authenticate(
        email: String,
        password: String
    ): Result<AccountEntity?> {
        return runCatching {
            val account = accountDao.getAccountByEmail(
                email.trim().lowercase()
            ) ?: return@runCatching null

            val isValid = PasswordHasher.verify(
                password = password,
                expectedHash = account.passwordHash,
                saltString = account.passwordSalt
            )

            if (isValid) account else null
        }
    }

    suspend fun updateProfile(
        name: String
    ): Result<Unit> {
        return runCatching {
            val normalizedName = name.trim()

            require(normalizedName.isNotBlank()) {
                "Nama lengkap tidak boleh kosong."
            }

            check(accountDao.getAccountOnce() != null) {
                "Data akun tidak ditemukan."
            }

            accountDao.updateName(normalizedName)
        }
    }
}

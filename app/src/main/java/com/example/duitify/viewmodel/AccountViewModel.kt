
package com.example.duitify.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duitify.data.local.entity.AccountEntity
import com.example.duitify.data.preferences.AppPreferencesDataStore
import com.example.duitify.data.repository.AccountRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AccountRegistrationState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

data class AccountProfileState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

data class AccountSessionOperationState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

class AccountViewModel(
    private val repository: AccountRepository,
    private val preferencesDataStore: AppPreferencesDataStore
) : ViewModel() {

    // Data akun yang tersimpan di Room
    val account: StateFlow<AccountEntity?> =
        repository.getAccount().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    val isLoggedIn: StateFlow<Boolean> =
        preferencesDataStore.sessionActive.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    // Status proses registrasi
    private val _registrationState =
        MutableStateFlow(AccountRegistrationState())

    val registrationState: StateFlow<AccountRegistrationState> =
        _registrationState.asStateFlow()

    // Status proses perubahan profil
    private val _profileState =
        MutableStateFlow(AccountProfileState())

    val profileState: StateFlow<AccountProfileState> =
        _profileState.asStateFlow()

    private val _sessionOperationState =
        MutableStateFlow(AccountSessionOperationState())

    val sessionOperationState: StateFlow<AccountSessionOperationState> =
        _sessionOperationState.asStateFlow()

    // Membuat akun baru
    fun register(
        name: String,
        email: String,
        password: String,
        currency: String
    ) {
        if (_registrationState.value.isLoading) return

        viewModelScope.launch {
            _registrationState.value = AccountRegistrationState(
                isLoading = true
            )

            val result = repository.createAccount(
                name = name,
                email = email,
                password = password,
                currency = currency
            )

            if (result.isSuccess) {
                val sessionResult =
                    preferencesDataStore.updateSessionActive(true)

                _registrationState.value = sessionResult.fold(
                    onSuccess = {
                        AccountRegistrationState(isSuccess = true)
                    },
                    onFailure = { exception ->
                        AccountRegistrationState(
                            errorMessage = "Akun dibuat, tetapi sesi tidak dapat disimpan. Silakan masuk kembali. ${exception.message.orEmpty()}"
                        )
                    }
                )
            } else {
                _registrationState.value = AccountRegistrationState(
                    errorMessage = result.exceptionOrNull()?.message
                        ?: "Registrasi gagal. Silakan coba lagi."
                )
            }
        }
    }

    fun login(email: String, password: String) {
        if (_sessionOperationState.value.isLoading) return

        viewModelScope.launch {
            _sessionOperationState.value = AccountSessionOperationState(
                isLoading = true
            )

            val authenticationResult = repository.authenticate(email, password)

            val accountResult = authenticationResult.fold(
                onSuccess = { account ->
                    if (account == null) {
                        Result.failure(
                            IllegalArgumentException("Email atau password salah.")
                        )
                    } else {
                        preferencesDataStore.updateSessionActive(true)
                            .map { account }
                    }
                },
                onFailure = { exception ->
                    Result.failure(exception)
                }
            )

            _sessionOperationState.value = accountResult.fold(
                onSuccess = {
                    AccountSessionOperationState(isSuccess = true)
                },
                onFailure = { exception ->
                    AccountSessionOperationState(
                        errorMessage = exception.message
                            ?: "Login gagal. Silakan coba lagi."
                    )
                }
            )
        }
    }

    fun logout() {
        if (_sessionOperationState.value.isLoading) return

        viewModelScope.launch {
            _sessionOperationState.value = AccountSessionOperationState(
                isLoading = true
            )

            _sessionOperationState.value =
                preferencesDataStore.updateSessionActive(false).fold(
                    onSuccess = {
                        AccountSessionOperationState(isSuccess = true)
                    },
                    onFailure = { exception ->
                        AccountSessionOperationState(
                            errorMessage = exception.message
                                ?: "Logout gagal. Silakan coba lagi."
                        )
                    }
                )
        }
    }

    // Mengatur ulang status registrasi
    fun resetRegistrationState() {
        _registrationState.value = AccountRegistrationState()
    }

    // Memperbarui nama profil
    fun updateProfile(name: String) {
        if (_profileState.value.isLoading) return

        viewModelScope.launch {
            _profileState.value = AccountProfileState(
                isLoading = true
            )

            val result = repository.updateProfile(name)

            _profileState.value = result.fold(
                onSuccess = {
                    AccountProfileState(
                        isSuccess = true
                    )
                },
                onFailure = { exception ->
                    AccountProfileState(
                        errorMessage = exception.message
                            ?: "Gagal memperbarui profil."
                    )
                }
            )
        }
    }

    // Mengatur ulang status perubahan profil
    fun resetProfileState() {
        _profileState.value = AccountProfileState()
    }

    fun resetSessionOperationState() {
        _sessionOperationState.value = AccountSessionOperationState()
    }
}


package com.example.duitify.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duitify.data.local.entity.AccountEntity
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

class AccountViewModel(
    private val repository: AccountRepository
) : ViewModel() {

    // Data akun yang tersimpan di Room
    val account: StateFlow<AccountEntity?> =
        repository.getAccount().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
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

            _registrationState.value = result.fold(
                onSuccess = {
                    AccountRegistrationState(
                        isSuccess = true
                    )
                },
                onFailure = { exception ->
                    AccountRegistrationState(
                        errorMessage = exception.message
                            ?: "Registrasi gagal. Silakan coba lagi."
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
}

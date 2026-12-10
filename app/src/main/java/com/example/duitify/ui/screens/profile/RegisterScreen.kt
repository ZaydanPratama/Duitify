
package com.example.duitify.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import com.example.duitify.ui.components.LocalizedText as Text
import com.example.duitify.ui.components.localizedString
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val RegisterGreen: Color @Composable get() = MaterialTheme.colorScheme.primary
private val RegisterDarkGreen: Color @Composable get() = MaterialTheme.colorScheme.secondary
private val RegisterBackground: Color @Composable get() = MaterialTheme.colorScheme.background
private val RegisterText: Color @Composable get() = MaterialTheme.colorScheme.onSurface
private val RegisterSecondary: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
private val RegisterBorder: Color @Composable get() = MaterialTheme.colorScheme.outlineVariant
private val RegisterRed: Color @Composable get() = MaterialTheme.colorScheme.error

private data class CurrencyOption(
    val code: String,
    val name: String,
    val symbol: String
)

private val currencyOptions = listOf(
    CurrencyOption("IDR", "Indonesian Rupiah", "Rp"),
    CurrencyOption("USD", "US Dollar", "$"),
    CurrencyOption("SGD", "Singapore Dollar", "S$"),
    CurrencyOption("MYR", "Malaysian Ringgit", "RM")
)

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onRegister: (
        name: String,
        email: String,
        password: String,
        currency: String
    ) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }

    var selectedCurrency by rememberSaveable {
        mutableStateOf("IDR")
    }

    var currencyExpanded by remember {
        mutableStateOf(false)
    }

    var passwordVisible by rememberSaveable {
        mutableStateOf(false)
    }

    var confirmPasswordVisible by rememberSaveable {
        mutableStateOf(false)
    }

    var submitted by remember {
        mutableStateOf(false)
    }

    val normalizedEmail = email.trim()

    val nameError = when {
        submitted && name.isBlank() -> "Nama lengkap wajib diisi."
        else -> null
    }

    val emailError = when {
        submitted && normalizedEmail.isBlank() ->
            "Email wajib diisi."

        submitted && !android.util.Patterns.EMAIL_ADDRESS
            .matcher(normalizedEmail)
            .matches() ->
            "Format email tidak valid."

        else -> null
    }

    val passwordError = when {
        submitted && password.isBlank() ->
            "Password wajib diisi."

        submitted && password.length < 8 ->
            "Password minimal 8 karakter."

        else -> null
    }

    val confirmPasswordError = when {
        submitted && confirmPassword.isBlank() ->
            "Konfirmasi password wajib diisi."

        submitted && confirmPassword != password ->
            "Password tidak cocok."

        else -> null
    }

    val selectedCurrencyOption = currencyOptions.first {
        it.code == selectedCurrency
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RegisterBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 20.dp, bottom = 32.dp)
    ) {

        // BACK BUTTON
        IconButton(
            onClick = onBack,
            modifier = Modifier
            .size(44.dp)
            .background(
                MaterialTheme.colorScheme.surface,
                    RoundedCornerShape(14.dp)
                )
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = localizedString("Back"),
                tint = RegisterText
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // HEADER
        Box(
            modifier = Modifier
                .size(58.dp)
                .background(
                    MaterialTheme.colorScheme.secondaryContainer,
                    RoundedCornerShape(18.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.AccountBalanceWallet,
                contentDescription = null,
                tint = RegisterGreen,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Create Your Account",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = RegisterText
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Start taking control of your money with Duitify.",
            fontSize = 14.sp,
            color = RegisterSecondary,
            lineHeight = 21.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        // FORM CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 1.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {

                Text(
                    text = "Personal Information",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = RegisterText
                )

                // FULL NAME
                RegisterFieldLabel("Full Name")

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Enter your full name")
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.Person,
                            contentDescription = null
                        )
                    },
                    singleLine = true,
                    isError = nameError != null,
                    supportingText = nameError?.let {
                        { Text(it) }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = registerFieldColors()
                )

                // EMAIL
                RegisterFieldLabel("Email Address")

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("example@email.com")
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.Email,
                            contentDescription = null
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    ),
                    isError = emailError != null,
                    supportingText = emailError?.let {
                        { Text(it) }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = registerFieldColors()
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Security",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = RegisterText
                )

                // PASSWORD
                RegisterFieldLabel("Password")

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Create a password")
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.Lock,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                passwordVisible = !passwordVisible
                            }
                        ) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    Icons.Filled.VisibilityOff
                                } else {
                                    Icons.Filled.Visibility
                                },
                                contentDescription = localizedString("Show password")
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    isError = passwordError != null,
                    supportingText = {
                        if (passwordError != null) {
                            Text(passwordError)
                        } else {
                            Text("Use at least 8 characters.")
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = registerFieldColors()
                )

                // CONFIRM PASSWORD
                RegisterFieldLabel("Confirm Password")

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Re-enter your password")
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.Lock,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                confirmPasswordVisible =
                                    !confirmPasswordVisible
                            }
                        ) {
                            Icon(
                                imageVector = if (confirmPasswordVisible) {
                                    Icons.Filled.VisibilityOff
                                } else {
                                    Icons.Filled.Visibility
                                },
                                contentDescription = localizedString("Show password")
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (confirmPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    isError = confirmPasswordError != null,
                    supportingText = confirmPasswordError?.let {
                        { Text(it) }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = registerFieldColors()
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Account Preferences",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = RegisterText
                )

                // CURRENCY
                RegisterFieldLabel("Preferred Currency")

                Box {
                    OutlinedTextField(
                        value = "${selectedCurrencyOption.code}  •  ${selectedCurrencyOption.name}",
                        onValueChange = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                currencyExpanded = true
                            },
                        readOnly = true,
                        leadingIcon = {
                            Icon(
                                Icons.Filled.AccountBalanceWallet,
                                contentDescription = null
                            )
                        },
                        trailingIcon = {
                            Icon(
                                Icons.Filled.KeyboardArrowDown,
                                contentDescription = localizedString("Choose currency")
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = registerFieldColors()
                    )

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable {
                                currencyExpanded = true
                            }
                    )

                    DropdownMenu(
                        expanded = currencyExpanded,
                        onDismissRequest = {
                            currencyExpanded = false
                        },
                        modifier = Modifier
                            .fillMaxWidth(0.82f)
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        currencyOptions.forEach { currency ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = "${currency.code} (${currency.symbol})",
                                            fontWeight = FontWeight.SemiBold,
                                            color = RegisterText
                                        )

                                        Text(
                                            text = currency.name,
                                            fontSize = 12.sp,
                                            color = RegisterSecondary
                                        )
                                    }
                                },
                                onClick = {
                                    selectedCurrency = currency.code
                                    currencyExpanded = false
                                }
                            )
                        }
                    }
                }

                Text(
                    text = "Your currency will be fixed after account creation.",
                    fontSize = 12.sp,
                    color = RegisterSecondary,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                // REGISTER BUTTON
                Button(
                    onClick = {
                        submitted = true

                        val validName = name.isNotBlank()
                        val validEmail = android.util.Patterns.EMAIL_ADDRESS
                            .matcher(normalizedEmail)
                            .matches()
                        val validPassword = password.length >= 8
                        val validConfirmation =
                            confirmPassword == password &&
                                confirmPassword.isNotBlank()

                        if (
                            validName &&
                            validEmail &&
                            validPassword &&
                            validConfirmation
                        ) {
                            onRegister(
                                name.trim(),
                                normalizedEmail,
                                password,
                                selectedCurrency
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RegisterGreen,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = "Create Account",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // FOOTER
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Already have an account? ",
                fontSize = 13.sp,
                color = RegisterSecondary
            )

            Text(
                text = "Go Back",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable {
                    onBack()
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Duitify • Take Control of Your Money.",
            fontSize = 11.sp,
            color = RegisterSecondary,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun RegisterFieldLabel(
    text: String
) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = RegisterText
    )
}

@Composable
private fun registerFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = RegisterGreen,
        unfocusedBorderColor = RegisterBorder,
        focusedLabelColor = RegisterGreen,
        cursorColor = RegisterGreen,
        errorBorderColor = RegisterRed,
        focusedLeadingIconColor = RegisterGreen,
        unfocusedLeadingIconColor = RegisterSecondary
    )

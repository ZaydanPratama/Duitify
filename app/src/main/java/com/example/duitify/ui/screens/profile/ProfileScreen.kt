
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ProfileGreen = Color(0xFF16A36A)
private val ProfileDarkGreen = Color(0xFF087F52)
private val ProfileLightGreen = Color(0xFFD9F5E8)
private val ProfileBackground = Color(0xFFF8FAF9)
private val ProfileText = Color(0xFF172B23)
private val ProfileSecondary = Color(0xFF718078)
private val ProfileRed = Color(0xFFE05252)
private val ProfileLightRed = Color(0xFFFFE3E3)

@Composable
fun ProfileScreen(
    isLoggedIn: Boolean,
    userName: String = "",
    userEmail: String = "",
    currency: String = "IDR",
    onCreateAccount: () -> Unit,
    onEditProfile: () -> Unit,
    onPersonalInformation: () -> Unit,
    onPreferences: () -> Unit,
    onCurrencyInformation: () -> Unit,
    onAbout: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfileBackground)
            .padding(horizontal = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 20.dp)
        ) {
            Text(
                text = "Profile",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = ProfileText
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Manage your account and preferences",
                fontSize = 12.sp,
                color = ProfileSecondary
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (isLoggedIn) {
                LoggedInProfile(
                    userName = userName,
                    userEmail = userEmail,
                    currency = currency,
                    onEditProfile = onEditProfile,
                    onPersonalInformation = onPersonalInformation,
                    onPreferences = onPreferences,
                    onCurrencyInformation = onCurrencyInformation,
                    onAbout = onAbout,
                    onLogout = onLogout
                )
            } else {
                GuestProfile(
                    onCreateAccount = onCreateAccount,
                    onAbout = onAbout
                )
            }
        }
    }
}

@Composable
private fun GuestProfile(
    onCreateAccount: () -> Unit,
    onAbout: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.size(86.dp),
                    shape = CircleShape,
                    color = ProfileLightGreen
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = ProfileDarkGreen,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Welcome to Duitify!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProfileText
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Create an account to personalize your experience and keep your financial journey organized.",
                    fontSize = 12.sp,
                    lineHeight = 19.sp,
                    color = ProfileSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = onCreateAccount,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ProfileGreen
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.size(8.dp))

                    Text(
                        text = "Create Account",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Your financial journey starts here.",
                    fontSize = 11.sp,
                    color = ProfileSecondary
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = ProfileLightGreen
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    text = "Why create an account?",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProfileDarkGreen
                )

                Spacer(modifier = Modifier.height(12.dp))

                BenefitItem("Personalize your profile")
                BenefitItem("Choose your preferred currency")
                BenefitItem("Manage your financial information")
            }
        }

        SettingsSection(title = "More") {
            SettingsItem(
                icon = Icons.Default.Info,
                title = "About Duitify",
                subtitle = "Learn more about our application",
                onClick = onAbout
            )
        }
    }
}

@Composable
private fun LoggedInProfile(
    userName: String,
    userEmail: String,
    currency: String,
    onEditProfile: () -> Unit,
    onPersonalInformation: () -> Unit,
    onPreferences: () -> Unit,
    onCurrencyInformation: () -> Unit,
    onAbout: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = ProfileDarkGreen
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(66.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.18f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = userName.firstOrNull()
                                ?.uppercase() ?: "U",
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.size(15.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = userName.ifBlank { "Duitify User" },
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = userEmail,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(7.dp))

                    Text(
                        text = "Duitify Member",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = ProfileLightGreen
                    )
                }

                IconButton(onClick = onEditProfile) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit profile",
                        tint = Color.White
                    )
                }
            }
        }

        SettingsSection(title = "Account") {
            SettingsItem(
                icon = Icons.Default.Person,
                title = "Personal Information",
                subtitle = "Manage your personal details",
                onClick = onPersonalInformation
            )

            HorizontalDivider(
                color = Color(0xFFF0F2F1),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            SettingsItem(
                icon = Icons.Default.CurrencyExchange,
                title = "Currency",
                subtitle = "Your account currency: $currency",
                onClick = onCurrencyInformation
            )
        }

        SettingsSection(title = "Preferences") {
            SettingsItem(
                icon = Icons.Default.Settings,
                title = "App Preferences",
                subtitle = "Manage your application settings",
                onClick = onPreferences
            )
        }

        SettingsSection(title = "More") {
            SettingsItem(
                icon = Icons.Default.Info,
                title = "About Duitify",
                subtitle = "Version 1.0 • Learn about Duitify",
                onClick = onAbout
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onLogout)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ProfileLightRed
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = null,
                        tint = ProfileRed,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(21.dp)
                    )
                }

                Spacer(modifier = Modifier.size(13.dp))

                Text(
                    text = "Logout",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ProfileRed
                )

                Spacer(modifier = Modifier.weight(1f))

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = ProfileSecondary
                )
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = ProfileText
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column {
                content()
            }
        }
    }
}

@Composable
private fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = ProfileLightGreen
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ProfileDarkGreen,
                modifier = Modifier
                    .padding(10.dp)
                    .size(21.dp)
            )
        }

        Spacer(modifier = Modifier.size(13.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = ProfileText
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = ProfileSecondary
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = ProfileSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun BenefitItem(text: String) {
    Row(
        modifier = Modifier.padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = ProfileDarkGreen
        ) {
            Box(modifier = Modifier.size(6.dp))
        }

        Spacer(modifier = Modifier.size(10.dp))

        Text(
            text = text,
            fontSize = 12.sp,
            color = ProfileDarkGreen
        )
    }
}

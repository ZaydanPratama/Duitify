
package com.example.duitify.ui.screens.personalinformation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PrimaryGreen = Color(0xFF16A36A)
private val DarkGreen = Color(0xFF087F52)
private val LightGreen = Color(0xFFD9F5E8)
private val Background = Color(0xFFF8FAF9)
private val TextPrimary = Color(0xFF172B23)
private val TextSecondary = Color(0xFF718078)

@Composable
fun PersonalInformationScreen(
    userName: String,
    userEmail: String,
    createdAt: Long,
    onBack: () -> Unit
) {
    val dateFormatter = SimpleDateFormat(
        "dd MMMM yyyy",
        Locale("id", "ID")
    )

    val formattedDate = dateFormatter.format(Date(createdAt))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(horizontal = 20.dp)
    ) {
        // HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp, bottom = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }

            Column(
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text(
                    text = "Personal Information",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Text(
                    text = "View your account details",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        // PROFILE AVATAR
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(86.dp),
                shape = CircleShape,
                color = LightGreen
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = userName.firstOrNull()
                            ?.uppercase() ?: "U",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = userName.ifBlank { "Duitify User" },
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Duitify Member",
                fontSize = 12.sp,
                color = TextSecondary
            )
        }

        // INFORMATION CARD
        Text(
            text = "Account Details",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                InformationItem(
                    icon = Icons.Default.Person,
                    title = "Full Name",
                    value = userName
                )

                InformationDivider()

                InformationItem(
                    icon = Icons.Default.Email,
                    title = "Email Address",
                    value = userEmail
                )

                InformationDivider()

                InformationItem(
                    icon = Icons.Default.CalendarMonth,
                    title = "Account Created",
                    value = formattedDate
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // INFORMATION NOTE
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = LightGreen
            )
        ) {
            Text(
                text = "Your personal information is stored locally on this device. You can update your name through the Edit Profile feature.",
                modifier = Modifier.padding(16.dp),
                fontSize = 12.sp,
                lineHeight = 19.sp,
                color = DarkGreen
            )
        }
    }
}

@Composable
private fun InformationItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = LightGreen
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DarkGreen,
                modifier = Modifier
                    .padding(11.dp)
                    .size(21.dp)
            )
        }

        Spacer(modifier = Modifier.size(14.dp))

        Column {
            Text(
                text = title,
                fontSize = 11.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun InformationDivider() {
    androidx.compose.material3.HorizontalDivider(
        color = Color(0xFFF0F2F1)
    )
}

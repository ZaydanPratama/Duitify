
package com.example.duitify.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle

private val defaultTypography = Typography()
private val duitifyFontFamily = FontFamily(
    Font(DeviceFontFamilyName("sans-serif-rounded"), FontWeight.Normal),
    Font(DeviceFontFamilyName("sans-serif-rounded"), FontWeight.Medium),
    Font(DeviceFontFamilyName("sans-serif-rounded"), FontWeight.Bold)
)

private fun TextStyle.withDuitifyFont() = copy(
    fontFamily = duitifyFontFamily
)

val AppTypography = defaultTypography.copy(
    displayLarge = defaultTypography.displayLarge.withDuitifyFont(),
    displayMedium = defaultTypography.displayMedium.withDuitifyFont(),
    displaySmall = defaultTypography.displaySmall.withDuitifyFont(),
    headlineLarge = defaultTypography.headlineLarge.withDuitifyFont(),
    headlineMedium = defaultTypography.headlineMedium.withDuitifyFont(),
    headlineSmall = defaultTypography.headlineSmall.withDuitifyFont(),
    titleLarge = defaultTypography.titleLarge.withDuitifyFont(),
    titleMedium = defaultTypography.titleMedium.withDuitifyFont(),
    titleSmall = defaultTypography.titleSmall.withDuitifyFont(),
    bodyLarge = defaultTypography.bodyLarge.withDuitifyFont(),
    bodyMedium = defaultTypography.bodyMedium.withDuitifyFont(),
    bodySmall = defaultTypography.bodySmall.withDuitifyFont(),
    labelLarge = defaultTypography.labelLarge.withDuitifyFont(),
    labelMedium = defaultTypography.labelMedium.withDuitifyFont(),
    labelSmall = defaultTypography.labelSmall.withDuitifyFont()
)

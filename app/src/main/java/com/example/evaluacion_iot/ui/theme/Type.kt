package com.example.evaluacion_iot.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Set of Material typography styles to start with
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
)

private fun TextStyle.negrita() = copy(fontWeight = FontWeight.Bold)

val TypographyNegrita = Typography(
    displayLarge = Typography.displayLarge.negrita(),
    displayMedium = Typography.displayMedium.negrita(),
    displaySmall = Typography.displaySmall.negrita(),
    headlineLarge = Typography.headlineLarge.negrita(),
    headlineMedium = Typography.headlineMedium.negrita(),
    headlineSmall = Typography.headlineSmall.negrita(),
    titleLarge = Typography.titleLarge.negrita(),
    titleMedium = Typography.titleMedium.negrita(),
    titleSmall = Typography.titleSmall.negrita(),
    bodyLarge = Typography.bodyLarge.negrita(),
    bodyMedium = Typography.bodyMedium.negrita(),
    bodySmall = Typography.bodySmall.negrita(),
    labelLarge = Typography.labelLarge.negrita(),
    labelMedium = Typography.labelMedium.negrita(),
    labelSmall = Typography.labelSmall.negrita()
)

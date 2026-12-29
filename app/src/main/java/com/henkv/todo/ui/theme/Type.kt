package com.henkv.todo.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private fun TextStyle.asSerif(): TextStyle = copy(fontFamily = FontFamily.Serif)

val Typography = Typography().run {
    copy(
        displayLarge = displayLarge.asSerif(),
        displayMedium = displayMedium.asSerif(),
        displaySmall = displaySmall.asSerif(),
        headlineLarge = headlineLarge.asSerif(),
        headlineMedium = headlineMedium.asSerif(),
        headlineSmall = headlineSmall.asSerif(),
        titleLarge = titleLarge.asSerif().copy(fontWeight = FontWeight.SemiBold),
        titleMedium = titleMedium.asSerif().copy(fontWeight = FontWeight.SemiBold),
        titleSmall = titleSmall.asSerif(),
        bodyLarge = bodyLarge.asSerif().copy(fontSize = 17.sp, lineHeight = 24.sp),
        bodyMedium = bodyMedium.asSerif().copy(fontSize = 16.sp, lineHeight = 22.sp),
        bodySmall = bodySmall.asSerif(),
        labelLarge = labelLarge.asSerif(),
        labelMedium = labelMedium.asSerif(),
        labelSmall = labelSmall.asSerif()
    )
}

package com.henkv.todo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = ParchmentPrimaryLight,
    onPrimary = ParchmentOnPrimaryLight,
    primaryContainer = ParchmentPrimaryContainerLight,
    onPrimaryContainer = ParchmentOnSurfaceLight,
    secondary = ParchmentSecondaryLight,
    onSecondary = ParchmentOnPrimaryLight,
    background = ParchmentBackgroundLight,
    onBackground = ParchmentOnSurfaceLight,
    surface = ParchmentSurfaceLight,
    onSurface = ParchmentOnSurfaceLight,
    surfaceVariant = ParchmentSurfaceVariantLight,
    onSurfaceVariant = ParchmentOnSurfaceVariantLight,
    surfaceDim = ParchmentSurfaceVariantLight,
    surfaceBright = ParchmentSurfaceLight,
    surfaceContainerLowest = ParchmentSurfaceLight,
    surfaceContainerLow = ParchmentSurfaceLight,
    surfaceContainer = ParchmentSurfaceLight,
    surfaceContainerHigh = ParchmentSurfaceLight,
    surfaceContainerHighest = ParchmentSurfaceVariantLight,
    outline = ParchmentOutlineLight,
    outlineVariant = ParchmentOutlineVariantLight
)

private val DarkColorScheme = darkColorScheme(
    primary = ParchmentPrimaryDark,
    onPrimary = ParchmentOnPrimaryDark,
    primaryContainer = ParchmentPrimaryContainerDark,
    onPrimaryContainer = ParchmentOnSurfaceDark,
    secondary = ParchmentSecondaryDark,
    onSecondary = ParchmentOnPrimaryDark,
    background = ParchmentBackgroundDark,
    onBackground = ParchmentOnSurfaceDark,
    surface = ParchmentSurfaceDark,
    onSurface = ParchmentOnSurfaceDark,
    surfaceVariant = ParchmentSurfaceVariantDark,
    onSurfaceVariant = ParchmentOnSurfaceVariantDark,
    surfaceDim = ParchmentBackgroundDark,
    surfaceBright = ParchmentSurfaceVariantDark,
    surfaceContainerLowest = ParchmentBackgroundDark,
    surfaceContainerLow = ParchmentSurfaceDark,
    surfaceContainer = ParchmentSurfaceDark,
    surfaceContainerHigh = ParchmentSurfaceDark,
    surfaceContainerHighest = ParchmentSurfaceVariantDark,
    outline = ParchmentOutlineDark,
    outlineVariant = ParchmentOutlineVariantDark
)

@Composable
fun TodoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}

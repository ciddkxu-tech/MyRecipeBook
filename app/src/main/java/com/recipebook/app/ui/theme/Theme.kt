package com.recipebook.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val WarmTerracotta = Color(0xFFD8572A)
val WarmAmber = Color(0xFFF09D51)
val SoftCreamBg = Color(0xFFFFFDF9)
val WarmCardSurface = Color(0xFFFFF6EE)
val HerbGreen = Color(0xFF2E7D4F)
val InkDark = Color(0xFF2B2118)
val InkMuted = Color(0xFF7A6A5D)

private val RecipeColorScheme = lightColorScheme(
    primary = WarmTerracotta,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBD0),
    onPrimaryContainer = Color(0xFF3E1200),
    secondary = WarmAmber,
    onSecondary = Color(0xFF3B2200),
    secondaryContainer = Color(0xFFFFE5CC),
    onSecondaryContainer = Color(0xFF331C00),
    background = SoftCreamBg,
    onBackground = InkDark,
    surface = SoftCreamBg,
    onSurface = InkDark,
    surfaceVariant = WarmCardSurface,
    onSurfaceVariant = InkMuted,
    outline = Color(0xFFE5D4C5)
)

@Composable
fun MyRecipeBookTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RecipeColorScheme,
        content = content
    )
}

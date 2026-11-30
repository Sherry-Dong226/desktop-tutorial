package com.maison.dining.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** MAISON 品牌色：深黑 + 暖金 */
val MaisonBlack = Color(0xFF0D0D0D)
val MaisonSurface = Color(0xFF151412)
val MaisonSurfaceHigh = Color(0xFF1E1C18)
val MaisonGold = Color(0xFFC5A46D)
val MaisonGoldSoft = Color(0xFFE7D3AC)
val MaisonIvory = Color(0xFFF3EEE5)
val MaisonMuted = Color(0xFFA79F92)
val MaisonLine = Color(0xFF332F28)
val MaisonError = Color(0xFFE57373)
val MaisonSuccess = Color(0xFF8FBF8F)

val CategoryColors = mapOf(
    "starter" to Color(0xFF9CC5A1),
    "main" to Color(0xFFE0A96D),
    "steak" to Color(0xFFC97C6C),
    "dessert" to Color(0xFFD8A7C4),
    "drink" to Color(0xFF9FB4D8)
)

private val MaisonColorScheme = darkColorScheme(
    primary = MaisonGold,
    onPrimary = Color(0xFF1A1409),
    primaryContainer = Color(0xFF3A2F1C),
    onPrimaryContainer = MaisonGoldSoft,
    secondary = MaisonGoldSoft,
    onSecondary = Color(0xFF1A1409),
    background = MaisonBlack,
    onBackground = MaisonIvory,
    surface = MaisonSurface,
    onSurface = MaisonIvory,
    surfaceVariant = MaisonSurfaceHigh,
    onSurfaceVariant = MaisonMuted,
    outline = MaisonLine,
    error = MaisonError,
    onError = Color(0xFF2A0A0A)
)

val MaisonTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 44.sp,
        lineHeight = 52.sp,
        letterSpacing = 3.sp
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 1.5.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontSize = 26.sp,
        lineHeight = 34.sp,
        letterSpacing = 0.5.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontSize = 22.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontSize = 13.sp,
        lineHeight = 21.sp
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        letterSpacing = 0.4.sp
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        letterSpacing = 1.2.sp
    )
)

@Composable
fun MaisonTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // 产品本身就是暗色品牌，忽略系统浅色模式
    MaterialTheme(
        colorScheme = MaisonColorScheme,
        typography = MaisonTypography,
        content = content
    )
}

package com.shwezay.calculator.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val GoldPrimary = Color(0xFFB8860B)
val GoldBright = Color(0xFFD4AF37)
val GoldSoft = Color(0xFFF6E7B8)
val DeepTeal = Color(0xFF14363A)
val DeepTealLight = Color(0xFF1F4E54)
val CreamBg = Color(0xFFFAF7F0)
val CreamSurface = Color(0xFFFFFFFF)
val CreamSurfaceVariant = Color(0xFFF3ECE0)
val EmeraldGreen = Color(0xFF1B7A4B)
val EmeraldSoft = Color(0xFFE6F4EC)
val WarmBorder = Color(0xFFE6D7B2)

val DarkBg = Color(0xFF101718)
val DarkSurface = Color(0xFF182224)
val DarkSurfaceVariant = Color(0xFF212E30)
val DarkGoldBorder = Color(0xFF53431B)
val DarkEmeraldSoft = Color(0xFF163325)
val DarkEmeraldText = Color(0xFF6EE7A8)

private val LightColors = lightColorScheme(
    primary = GoldPrimary,
    onPrimary = Color.White,
    primaryContainer = GoldSoft,
    onPrimaryContainer = Color(0xFF3E2B00),
    secondary = DeepTeal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9EAEB),
    onSecondaryContainer = DeepTeal,
    tertiary = EmeraldGreen,
    onTertiary = Color.White,
    background = CreamBg,
    onBackground = Color(0xFF1C1B18),
    surface = CreamSurface,
    onSurface = Color(0xFF1C1B18),
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = Color(0xFF544E43),
    outline = WarmBorder
)

private val DarkColors = darkColorScheme(
    primary = GoldBright,
    onPrimary = Color(0xFF241A00),
    primaryContainer = Color(0xFF4A3706),
    onPrimaryContainer = Color(0xFFFFE08A),
    secondary = Color(0xFF7FC4CA),
    onSecondary = Color(0xFF0A2427),
    secondaryContainer = DeepTealLight,
    onSecondaryContainer = Color(0xFFD4F0F2),
    tertiary = DarkEmeraldText,
    onTertiary = Color(0xFF052E18),
    background = DarkBg,
    onBackground = Color(0xFFF3EFE6),
    surface = DarkSurface,
    onSurface = Color(0xFFF3EFE6),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFBDB6A8),
    outline = DarkGoldBorder
)

private val MyanmarTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.Bold
    ),
    titleLarge = TextStyle(
        fontSize = 19.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Medium
    )
)

@Composable
fun ShweZayTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = MyanmarTypography,
        content = content
    )
}

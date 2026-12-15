package com.nurodash.braingame.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.nurodash.braingame.domain.AccentPalette
import com.nurodash.braingame.domain.AppThemeMode

val BrandBlue = Color(0xFF2563EB)
val BrandSky = Color(0xFF38BDF8)
val BrandGold = Color(0xFFFACC15)
val BrandEmerald = Color(0xFF10B981)
val BrandRose = Color(0xFFEF4444)
val BrandViolet = Color(0xFF7C3AED)
val BrandOrange = Color(0xFFF97316)

private val NuroDashTypography = Typography(
    headlineLarge = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 34.sp),
    headlineMedium = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 28.sp),
    titleLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp),
    titleMedium = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal, lineHeight = 21.sp),
    bodyMedium = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Normal, lineHeight = 18.sp),
    labelLarge = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, lineHeight = 17.sp)
)

@Composable
fun NuroDashTheme(
    themeMode: AppThemeMode,
    accentPalette: AccentPalette = AccentPalette.OCEAN,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val primaryLight = Color(accentPalette.primaryHex)
    val secondaryLight = Color(accentPalette.secondaryHex)
    val primaryDark = Color(accentPalette.darkPrimaryHex)

    val colors = if (useDark) {
        darkColorScheme(
            primary = primaryDark,
            onPrimary = Color(0xFF082F49),
            primaryContainer = primaryLight.copy(alpha = 0.28f),
            onPrimaryContainer = Color(0xFFF1F5F9),
            secondary = secondaryLight,
            onSecondary = Color.White,
            secondaryContainer = secondaryLight.copy(alpha = 0.24f),
            onSecondaryContainer = Color(0xFFF1F5F9),
            tertiary = BrandEmerald,
            onTertiary = Color(0xFF064E3B),
            background = Color(0xFF0B1120),
            onBackground = Color(0xFFF8FAFC),
            surface = Color(0xFF162033),
            onSurface = Color(0xFFF8FAFC),
            surfaceVariant = Color(0xFF25324B),
            onSurfaceVariant = Color(0xFFCBD5E1),
            error = Color(0xFFF87171),
            onError = Color(0xFF450A0A)
        )
    } else {
        lightColorScheme(
            primary = primaryLight,
            onPrimary = Color.White,
            primaryContainer = primaryLight.copy(alpha = 0.13f),
            onPrimaryContainer = primaryLight,
            secondary = secondaryLight,
            onSecondary = Color.White,
            secondaryContainer = secondaryLight.copy(alpha = 0.13f),
            onSecondaryContainer = secondaryLight,
            tertiary = BrandEmerald,
            onTertiary = Color.White,
            background = Color(0xFFF4F7FB),
            onBackground = Color(0xFF0F172A),
            surface = Color.White,
            onSurface = Color(0xFF0F172A),
            surfaceVariant = Color(0xFFE2E8F0),
            onSurfaceVariant = Color(0xFF475569),
            error = BrandRose,
            onError = Color.White
        )
    }

    MaterialTheme(
        colorScheme = colors,
        typography = NuroDashTypography,
        content = content
    )
}

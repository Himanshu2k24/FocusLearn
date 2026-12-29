package com.focuslearn.app.ui.theme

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
import com.focuslearn.app.domain.model.ThemeMode

private val IndigoPrimary = Color(0xFF3949AB)
private val IndigoPrimaryDark = Color(0xFF9FA8DA)
private val TealSecondary = Color(0xFF00897B)
private val TealSecondaryDark = Color(0xFF80CBC4)
private val AmberTertiary = Color(0xFFF57C00)
private val LightBg = Color(0xFFF6F7FB)
private val LightSurface = Color(0xFFFFFFFF)
private val DarkBg = Color(0xFF0F1117)
private val DarkSurface = Color(0xFF1A1D26)

private val LightColors = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E4FB),
    onPrimaryContainer = Color(0xFF1A237E),
    secondary = TealSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6F1ED),
    onSecondaryContainer = Color(0xFF003831),
    tertiary = AmberTertiary,
    background = LightBg,
    surface = LightSurface,
    surfaceVariant = Color(0xFFEBEEF7)
)

private val DarkColors = darkColorScheme(
    primary = IndigoPrimaryDark,
    onPrimary = Color(0xFF1A237E),
    primaryContainer = Color(0xFF283593),
    onPrimaryContainer = Color(0xFFE8EAF6),
    secondary = TealSecondaryDark,
    onSecondary = Color(0xFF00332D),
    secondaryContainer = Color(0xFF004D40),
    onSecondaryContainer = Color(0xFFB2DFDB),
    tertiary = Color(0xFFFFB74D),
    background = DarkBg,
    surface = DarkSurface,
    surfaceVariant = Color(0xFF242836)
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 13.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun FocusLearnTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}

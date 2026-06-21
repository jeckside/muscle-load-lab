package com.muscleloadlab.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val MuscleLoadColors: ColorScheme = darkColorScheme(
    primary = Color(0xFF28E0B8),
    onPrimary = Color(0xFF002A22),
    primaryContainer = Color(0xFF073F36),
    onPrimaryContainer = Color(0xFF8CFBE0),
    secondary = Color(0xFF93A7FF),
    onSecondary = Color(0xFF101A45),
    secondaryContainer = Color(0xFF26305F),
    onSecondaryContainer = Color(0xFFDDE3FF),
    tertiary = Color(0xFFFFC96A),
    onTertiary = Color(0xFF342200),
    tertiaryContainer = Color(0xFF5A3B00),
    onTertiaryContainer = Color(0xFFFFDDA0),
    background = Color(0xFF080B0F),
    onBackground = Color(0xFFEAF1EE),
    surface = Color(0xFF121820),
    onSurface = Color(0xFFEAF1EE),
    surfaceVariant = Color(0xFF1B242D),
    onSurfaceVariant = Color(0xFFB7C4C0),
    outline = Color(0xFF51605F),
    outlineVariant = Color(0xFF26333A),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF5A1C1E),
    onErrorContainer = Color(0xFFFFDAD6),
)

private val MuscleLoadTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Black,
        fontSize = 34.sp,
        lineHeight = 38.sp,
        letterSpacing = 0.sp,
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
    ),
)

@Composable
fun MuscleLoadLabTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MuscleLoadColors,
        typography = MuscleLoadTypography,
        content = content,
    )
}

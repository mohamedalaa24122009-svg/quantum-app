package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.LocalAppLanguage
import com.example.core.LocalQuantumStrings
import com.example.core.QuantumStrings
import com.example.core.ThemeMode

private val QuantumDarkColorScheme = darkColorScheme(
    primary = QuantumCyan,
    onPrimary = MidnightNavy,
    primaryContainer = QuantumSurfaceVariantDark,
    onPrimaryContainer = QuantumCyan,
    secondary = ScholarGold,
    onSecondary = MidnightNavy,
    secondaryContainer = Color(0xFF332600),
    onSecondaryContainer = ScholarGold,
    tertiary = IndigoAccent,
    onTertiary = Color.White,
    background = MidnightNavy,
    onBackground = DarkOnSurface,
    surface = DeepSpace,
    onSurface = DarkOnSurface,
    surfaceVariant = QuantumSurfaceDark,
    onSurfaceVariant = DarkOnSurfaceMuted,
    error = CoralAlert,
    onError = Color.White
)

private val QuantumLightColorScheme = lightColorScheme(
    primary = QuantumCyanDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6F4FF),
    onPrimaryContainer = MidnightNavy,
    secondary = ScholarGoldDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFF1CC),
    onSecondaryContainer = Color(0xFF4D2E00),
    tertiary = IndigoAccent,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    error = CoralAlert,
    onError = Color.White
)

val QuantumShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun QuantumTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    language: AppLanguage = AppLanguage.EN,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> QuantumDarkColorScheme
        else -> QuantumLightColorScheme
    }

    val layoutDirection = if (language.isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    val strings = QuantumStrings(isArabic = language.isArabic)

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalAppLanguage provides language,
        LocalQuantumStrings provides strings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildQuantumTypography(language.isArabic),
            shapes = QuantumShapes,
            content = content
        )
    }
}

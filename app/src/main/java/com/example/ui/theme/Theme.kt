package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.core.ui.DeviceFormFactor
import com.example.core.ui.ScreenClassifier
import com.example.core.ui.rememberScreenClassifier

// Premium Deep Blue and Dark Slate color scheme
val DeepBlue = Color(0xFF0066FF)
val ElectricBlue = Color(0xFF3B82F6)
val PremiumBg = Color(0xFF0F1115)
val PremiumSurface = Color(0xFF161920)
val PremiumSurfaceVariant = Color(0xFF1F2430)

private val DarkColorScheme = darkColorScheme(
    primary = DeepBlue,
    secondary = ElectricBlue,
    tertiary = Color(0xFF10B981), // Premium emerald accents
    background = PremiumBg,
    surface = PremiumSurface,
    surfaceVariant = PremiumSurfaceVariant,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFFECEFF4),
    onSurface = Color(0xFFECEFF4),
    onSurfaceVariant = Color(0xFFBAC2DE)
)

private val LightColorScheme = lightColorScheme(
    primary = DeepBlue,
    secondary = ElectricBlue,
    tertiary = Color(0xFF10B981),
    background = Color(0xFFFAFBFC),
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF1E222A),
    onSurface = Color(0xFF1E222A)
)

// CompositionLocal to easily read screen metadata globally within screens
val LocalScreenClassifier = staticCompositionLocalOf<ScreenClassifier> {
    error("No ScreenClassifier provided")
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force Dark Theme by default for the premium dark IPTV experience
    dynamicColor: Boolean = false, // Disable dynamic colors to preserve our branded Premium Deep Blue theme
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val screenClassifier = rememberScreenClassifier()

    CompositionLocalProvider(
        LocalScreenClassifier provides screenClassifier
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

// Convenient helper extension properties for reading device metadata
val MaterialTheme.screenClassifier: ScreenClassifier
    @Composable
    @ReadOnlyComposable
    get() = LocalScreenClassifier.current

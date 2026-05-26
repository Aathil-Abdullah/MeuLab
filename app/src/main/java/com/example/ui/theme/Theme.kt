package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = StemTeal,
    secondary = StemCoral,
    tertiary = StemYellow,
    background = DarkBg,
    surface = DarkCardBg,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFFF8F9FA),
    onSurface = Color(0xFFE9ECEF)
)

private val LightColorScheme = lightColorScheme(
    primary = StemTeal,
    secondary = StemCoral,
    tertiary = StemYellow,
    background = LightBg,
    surface = SoftCardBg,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF264653),
    onSurface = Color(0xFF2D3748)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set to false to prioritize our gorgeous brand colors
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

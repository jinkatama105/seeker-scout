package com.seeker_scout.ui.theme

import android.app.Activity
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

// Fixed brand palette — dynamic color is disabled so the app keeps the
// mytips.fun-style near-white + violet identity on every device.
private val BrandLight = lightColorScheme(
    primary = Accent,
    onPrimary = CardWhite,
    secondary = AccentDeep,
    onSecondary = CardWhite,
    tertiary = PinkInk,
    background = Bg,
    onBackground = Ink,
    surface = CardWhite,
    onSurface = Ink,
    surfaceVariant = Tint,
    onSurfaceVariant = Slate,
    outline = Line,
    outlineVariant = Line,
)

private val BrandDark = darkColorScheme(
    primary = Accent,
    onPrimary = CardWhite,
    secondary = AccentDeep,
    background = Ink,
    surface = Color(0xFF1F1F33),
    onSurface = CardWhite,
)

@Composable
fun SeekerScoutTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BrandDark else BrandLight
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

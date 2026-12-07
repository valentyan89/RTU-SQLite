package ru.mirea.sqlite.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF075D63),
    onPrimary = Color.White,
    secondaryContainer = Color(0xFFD4ECEA),
    onSecondaryContainer = Color(0xFF102E31),
    tertiaryContainer = Color(0xFFF9E5BB),
    onTertiaryContainer = Color(0xFF432D06),
    background = Color(0xFFF4F8F7),
    onBackground = Color(0xFF182824),
    surface = Color(0xFFF4F8F7),
    onSurface = Color(0xFF182824),
    onSurfaceVariant = Color(0xFF455954),
    surfaceContainerHigh = Color(0xFFE3EEEB),
    outline = Color(0xFF687D77),
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF82D9D5),
    onPrimary = Color(0xFF003638),
    secondaryContainer = Color(0xFF224548),
    onSecondaryContainer = Color(0xFFD3EEEE),
    tertiaryContainer = Color(0xFF533D16),
    onTertiaryContainer = Color(0xFFFFDEA1),
    background = Color(0xFF111C1C),
    onBackground = Color(0xFFDEECE9),
    surface = Color(0xFF111C1C),
    onSurface = Color(0xFFDEECE9),
    onSurfaceVariant = Color(0xFFBACDC7),
    surfaceContainerHigh = Color(0xFF243431),
    outline = Color(0xFF8FA69F),
)

/** Применяет светлую или тёмную палитру складского интерфейса. */
@Composable
fun SQLiteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content,
    )
}

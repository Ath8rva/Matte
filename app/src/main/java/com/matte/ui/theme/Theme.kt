package com.matte.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = MatteBlue,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = MatteBlueLight,
    secondary = MatteGreen,
    error = MatteRed,
    surface = MatteSurface,
)

private val DarkColorScheme = darkColorScheme(
    primary = MatteBlueLight,
    onPrimary = androidx.compose.ui.graphics.Color.Black,
    primaryContainer = MatteBlueDark,
    secondary = MatteGreen,
    error = MatteRed,
    surface = MatteSurfaceDark,
)

@Composable
fun MatteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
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
        typography = MatteTypography,
        content = content,
    )
}

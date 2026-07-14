package com.leroyfabbri.wfbuildrecommender.ui.theme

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

private val WarframeDark = darkColorScheme(
    primary = Color(0xFF4FC3F7),
    secondary = Color(0xFF80CBC4),
    tertiary = Color(0xFFCE93D8)
)

private val WarframeLight = lightColorScheme(
    primary = Color(0xFF0288D1),
    secondary = Color(0xFF00796B),
    tertiary = Color(0xFF8E24AA)
)

@Composable
fun WarframeBuildsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true, // Material You su Android 12+, disattivabile dalle impostazioni app
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> WarframeDark
        else -> WarframeLight
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

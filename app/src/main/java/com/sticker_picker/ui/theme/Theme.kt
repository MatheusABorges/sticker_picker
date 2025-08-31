package com.sticker_picker.ui.theme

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

// Paleta de cores para o modo escuro
private val DarkGreenColors = darkColorScheme(
    primary = Color(0xFF468B61), // Seu verde
    secondary = Color(0xFF6C9E7D), // Um tom de verde para o secundário no modo escuro
    tertiary = Color(0xFFD6F6E0), // Um tom mais claro para o terciário
    background = Color(0xFF1C1B1F),
    surface = Color(0xFF1C1B1F),
    onPrimary = Color.White
)

// Paleta de cores para o modo claro
private val LightGreenColors = lightColorScheme(
    primary = Color(0xFF468B61), // Seu verde
    secondary = Color(0xFF8B8B61), // Um tom de verde para o secundário no modo claro
    onPrimary = Color.White,
    onSecondary = Color.Black,
    background = Color.White,
    surface = Color.White,
    // Adicione outras cores conforme necessário
)

@Composable
fun Sticker_pickerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false, // Desabilitado para usar as cores manuais
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        // Use a nova paleta de cores para o modo escuro
        darkTheme -> DarkGreenColors
        else -> LightGreenColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
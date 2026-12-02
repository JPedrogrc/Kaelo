package com.mobile.kaelo.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Todas as funções de cor definidas explicitamente: sem isso o Material 3 completa
// containers, contornos e superfícies com o roxo padrão, fora da marca do Kaelo.
private val DarkColorScheme = darkColorScheme(
    primary = VerdeKairos,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1F4D24),
    onPrimaryContainer = Color(0xFFC8E6C9),
    inversePrimary = Color(0xFF2E7D32),
    secondary = Color(0xFF81C784),
    onSecondary = Color(0xFF0B2E10),
    secondaryContainer = Color(0xFF24402A),
    onSecondaryContainer = Color(0xFFC8E6C9),
    tertiary = AmareloAurora,
    onTertiary = TextoLight,
    tertiaryContainer = Color(0xFF4A3D10),
    onTertiaryContainer = Color(0xFFFFE8A3),
    background = FundoDark,
    onBackground = TextoDark,
    surface = SuperficieDark,
    onSurface = TextoDark,
    surfaceVariant = Color(0xFF282F2B),
    onSurfaceVariant = Color(0xFFA9B5AD),
    surfaceTint = VerdeKairos,
    surfaceContainerLowest = Color(0xFF0D110E),
    surfaceContainerLow = Color(0xFF181D1A),
    surfaceContainer = Color(0xFF1C221E),
    surfaceContainerHigh = Color(0xFF232A25),
    surfaceContainerHighest = Color(0xFF2B332D),
    outline = Color(0xFF7D8A81),
    outlineVariant = Color(0xFF3A443D),
    error = ErroVermelho,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = VerdeKairos,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF0B3D12),
    inversePrimary = Color(0xFFA5D6A7),
    secondary = Color(0xFF2E7D32),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCEFDD),
    onSecondaryContainer = Color(0xFF0B3D12),
    tertiary = AmareloChama,
    onTertiary = TextoLight,
    tertiaryContainer = Color(0xFFFFF3C4),
    onTertiaryContainer = Color(0xFF4A3800),
    background = FundoLight,
    onBackground = TextoLight,
    surface = SuperficieLight,
    onSurface = TextoLight,
    surfaceVariant = VerdeFolha,
    onSurfaceVariant = Color(0xFF55625A),
    surfaceTint = VerdeKairos,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF6FAF6),
    surfaceContainer = Color(0xFFF0F5F1),
    surfaceContainerHigh = Color(0xFFEAF1EB),
    surfaceContainerHighest = Color(0xFFE4ECE5),
    outline = Color(0xFF8A968E),
    outlineVariant = Color(0xFFD3DED6),
    error = ErroVermelho,
    onError = Color.White
)

@Composable
fun KaeloTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
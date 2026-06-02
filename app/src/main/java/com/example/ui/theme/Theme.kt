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
import androidx.compose.ui.graphics.toArgb

private val LightColorScheme =
  lightColorScheme(
      primary = TechPrimary,
      onPrimary = Color.White,
      secondary = TechPrimaryLight,
      onSecondary = TechPrimaryVariant,
      tertiary = TechBalanceCardBg,
      onTertiary = Color.White,
      background = TechBackground,
      onBackground = TechText,
      surface = TechSurface,
      onSurface = TechText,
      surfaceVariant = TechSurface,
      onSurfaceVariant = TechTextSecondary,
      outline = TechBorder,
      error = TechExpense
  )

private val DarkColorScheme =
  darkColorScheme(
      primary = TechPrimary,
      onPrimary = Color.White,
      secondary = Color(0xFF1E293B),
      onSecondary = Color(0xFF94A3B8),
      tertiary = Color(0xFF0F172A),
      onTertiary = Color.White,
      background = Color(0xFF0F172A),
      onBackground = Color(0xFFF8FAFC),
      surface = Color(0xFF1E293B),
      onSurface = Color(0xFFF8FAFC),
      surfaceVariant = Color(0xFF1E293B),
      onSurfaceVariant = Color(0xFF94A3B8),
      outline = Color(0xFF334155),
      error = TechExpense
  )

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    appTheme: String = "default",
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val isDark = when(appTheme) {
        "black", "forest_dark", "ocean_dark" -> true
        else -> false
    }

    val colorScheme = when (appTheme) {
        "black" -> DarkColorScheme.copy(
            background = Color.Black,
            surface = Color(0xFF121212),
            surfaceVariant = Color(0xFF1E1E1E)
        )
        "forest" -> lightColorScheme(
            primary = ForestPrimary,
            onPrimary = Color.White,
            secondary = ForestPrimaryLight,
            onSecondary = ForestBalanceCard,
            tertiary = ForestBalanceCard,
            onTertiary = Color.White,
            background = Color(0xFFECFDF5),
            onBackground = Color(0xFF064E3B),
            surface = Color.White,
            onSurface = Color(0xFF064E3B),
            surfaceVariant = Color(0xFFD1FAE5),
            onSurfaceVariant = Color(0xFF064E3B),
            outline = Color(0xFFA7F3D0),
            error = TechExpense
        )
        "lavender" -> lightColorScheme(
            primary = LavenderPrimary,
            onPrimary = Color.White,
            secondary = LavenderPrimaryLight,
            onSecondary = LavenderBalanceCard,
            tertiary = LavenderBalanceCard,
            onTertiary = Color.White,
            background = Color(0xFFF5F3FF),
            onBackground = Color(0xFF4C1D95),
            surface = Color.White,
            onSurface = Color(0xFF4C1D95),
            surfaceVariant = Color(0xFFEDE9FE),
            onSurfaceVariant = Color(0xFF4C1D95),
            outline = Color(0xFFDDD6FE),
            error = TechExpense
        )
        "sunset" -> lightColorScheme(
            primary = SunsetPrimary,
            onPrimary = Color.White,
            secondary = SunsetPrimaryLight,
            onSecondary = SunsetBalanceCard,
            tertiary = SunsetBalanceCard,
            onTertiary = Color.White,
            background = Color(0xFFFFF7ED),
            onBackground = Color(0xFF7C2D12),
            surface = Color.White,
            onSurface = Color(0xFF7C2D12),
            surfaceVariant = Color(0xFFFFEDD5),
            onSurfaceVariant = Color(0xFF7C2D12),
            outline = Color(0xFFFDBA74),
            error = TechExpense
        )
        "ocean" -> lightColorScheme(
            primary = OceanPrimary,
            onPrimary = Color.White,
            secondary = OceanPrimaryLight,
            onSecondary = OceanBalanceCard,
            tertiary = OceanBalanceCard,
            onTertiary = Color.White,
            background = Color(0xFFECFEFF),
            onBackground = Color(0xFF164E63),
            surface = Color.White,
            onSurface = Color(0xFF164E63),
            surfaceVariant = Color(0xFFCFFAFE),
            onSurfaceVariant = Color(0xFF164E63),
            outline = Color(0xFFA5F3FC),
            error = TechExpense
        )
        else -> LightColorScheme.copy(
            background = Color.White,
            surface = Color.White
        )
    }

    val view = androidx.compose.ui.platform.LocalView.current
    if (!view.isInEditMode) {
        androidx.compose.runtime.SideEffect {
            val window = (view.context as android.app.Activity).window
            window.statusBarColor = androidx.compose.ui.graphics.Color.Transparent.toArgb()
            androidx.core.view.WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
        }
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

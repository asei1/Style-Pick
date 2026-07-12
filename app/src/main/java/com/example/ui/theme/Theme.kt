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

private val DarkColorScheme =
  darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
  )

// Warm Honey & Cream Yellow theme for cozy, high-readability light mode
private val LightColorScheme =
  lightColorScheme(
    primary = Color(0xFF825E00),        // Deep golden honey
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDF9D), // Soft buttery gold container
    onPrimaryContainer = Color(0xFF2A1C00),
    secondary = Color(0xFF6D5E40),      // Warm bronze-taupe
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF7E2BA),
    onSecondaryContainer = Color(0xFF251B04),
    tertiary = Color(0xFF4E6543),       // Cozy sage green
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD0ECC0),
    onTertiaryContainer = Color(0xFF0C2006),
    background = Color(0xFFFFFCEE),     // Soft warm pastel cream yellow
    onBackground = Color(0xFF211B0F),   // Dark warm charcoal brown
    surface = Color(0xFFFFFBEA),        // Slightly deeper warm cream for cards/surfaces
    onSurface = Color(0xFF211B0F),
    surfaceVariant = Color(0xFFEDE1CF), // Sandy stone color for borders/details
    onSurfaceVariant = Color(0xFF4E4638),
    outline = Color(0xFF807667)
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Set default to false to showcase our custom light yellow theme!
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

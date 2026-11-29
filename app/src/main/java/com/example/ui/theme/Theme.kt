package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val GameColorScheme = darkColorScheme(
    primary = TurquoisePrimary,
    onPrimary = Color.White,
    primaryContainer = TurquoiseDark,
    onPrimaryContainer = SandCream,
    secondary = SaffronGold,
    onSecondary = MidnightBlue,
    secondaryContainer = DeepLapisLight,
    onSecondaryContainer = SandCream,
    tertiary = TerracottaAccent,
    onTertiary = Color.White,
    background = MidnightBlue,
    onBackground = SandCream,
    surface = DeepLapis,
    onSurface = SandCream,
    surfaceVariant = DeepLapisLight,
    onSurfaceVariant = MutedSlate,
    error = CrimsonTrap,
    onError = Color.White
)

private val GameShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun IranAdventureTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = GameColorScheme,
            typography = AppTypography,
            shapes = GameShapes,
            content = content
        )
    }
}

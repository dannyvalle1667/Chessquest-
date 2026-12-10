package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val ChessQuestLightScheme = lightColorScheme(
    primary = RoyalCobalt,
    onPrimary = Color.White,
    primaryContainer = RoyalCobaltContainer,
    onPrimaryContainer = DeepNavy,
    secondary = MeadowEmerald,
    onSecondary = Color.White,
    secondaryContainer = MeadowEmeraldContainer,
    onSecondaryContainer = Color(0xFF0E3C26),
    tertiary = SunlitGold,
    onTertiary = Color.White,
    tertiaryContainer = SunlitGoldContainer,
    onTertiaryContainer = WarmAmberText,
    error = CheckCrimson,
    onError = Color.White,
    errorContainer = CheckCrimsonContainer,
    onErrorContainer = Color(0xFF5D0D0D),
    background = ParchmentCream,
    onBackground = DeepSlateInk,
    surface = PureIvory,
    onSurface = DeepSlateInk,
    surfaceVariant = WarmSand,
    onSurfaceVariant = MutedSlate,
    outline = Color(0xFFD4C9B8)
)

private val ChessQuestDarkScheme = darkColorScheme(
    primary = RoyalCobaltDark,
    onPrimary = Color(0xFF0A2750),
    primaryContainer = Color(0xFF1B3B6B),
    onPrimaryContainer = Color(0xFFDCE8FA),
    secondary = MeadowEmeraldLight,
    onSecondary = Color(0xFF063820),
    secondaryContainer = Color(0xFF194E35),
    onSecondaryContainer = Color(0xFFD5F2E2),
    tertiary = Color(0xFFF6B756),
    onTertiary = Color(0xFF452800),
    tertiaryContainer = Color(0xFF603B04),
    onTertiaryContainer = Color(0xFFFFEBC8),
    error = Color(0xFFFF897D),
    onError = Color(0xFF680005),
    errorContainer = Color(0xFF93000B),
    onErrorContainer = Color(0xFFFFDAD6),
    background = MidnightBg,
    onBackground = Color(0xFFF2ECE1),
    surface = MidnightSurface,
    onSurface = Color(0xFFF2ECE1),
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = Color(0xFFB5C0D4),
    outline = MidnightOutline
)

val ChessQuestShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ChessQuestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> ChessQuestDarkScheme
        else -> ChessQuestLightScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ChessQuestTypography,
        shapes = ChessQuestShapes,
        content = content
    )
}

package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.firebase.BoardThemeOption

// ChessQuest Storybook Kingdom Palette
val ParchmentCream = Color(0xFFFFF9F0)
val WarmSand = Color(0xFFF3ECE0)
val PureIvory = Color(0xFFFFFFFF)
val DeepSlateInk = Color(0xFF1A2233)
val MutedSlate = Color(0xFF5A657A)

val RoyalCobalt = Color(0xFF1E4D8C)
val RoyalCobaltDark = Color(0xFF8DB7F7)
val RoyalCobaltContainer = Color(0xFFDCE8FA)
val DeepNavy = Color(0xFF142A4C)

val MeadowEmerald = Color(0xFF2A7B57)
val MeadowEmeraldLight = Color(0xFF7AD3A5)
val MeadowEmeraldContainer = Color(0xFFD5F2E2)

val SunlitGold = Color(0xFFE09121)
val SunlitGoldContainer = Color(0xFFFFEBC8)
val WarmAmberText = Color(0xFF7D4900)

val CheckCrimson = Color(0xFFC93B3B)
val CheckCrimsonContainer = Color(0xFFFFDAD6)

// Dark Mode surfaces
val MidnightBg = Color(0xFF111824)
val MidnightSurface = Color(0xFF1A2434)
val MidnightSurfaceVariant = Color(0xFF253248)
val MidnightOutline = Color(0xFF3E4C63)

data class BoardPalette(
    val lightSquare: Color,
    val darkSquare: Color,
    val borderColor: Color,
    val labelOnLight: Color,
    val labelOnDark: Color
)

fun BoardThemeOption.toPalette(): BoardPalette = when (this) {
    BoardThemeOption.WOOD -> BoardPalette(
        lightSquare = Color(0xFFF3DEC0),
        darkSquare = Color(0xFFB57C4A),
        borderColor = Color(0xFF7B4E28),
        labelOnLight = Color(0xFF7B4E28),
        labelOnDark = Color(0xFFFDF3E3)
    )
    BoardThemeOption.EMERALD -> BoardPalette(
        lightSquare = Color(0xFFEEEED2),
        darkSquare = Color(0xFF63914B),
        borderColor = Color(0xFF426830),
        labelOnLight = Color(0xFF426830),
        labelOnDark = Color(0xFFF6F7E4)
    )
    BoardThemeOption.SKY -> BoardPalette(
        lightSquare = Color(0xFFE8F1FA),
        darkSquare = Color(0xFF5B8EC9),
        borderColor = Color(0xFF355E91),
        labelOnLight = Color(0xFF355E91),
        labelOnDark = Color(0xFFF2F7FC)
    )
    BoardThemeOption.ROYAL -> BoardPalette(
        lightSquare = Color(0xFFF1EBF7),
        darkSquare = Color(0xFF7D60A6),
        borderColor = Color(0xFF4F3873),
        labelOnLight = Color(0xFF4F3873),
        labelOnDark = Color(0xFFF7F2FC)
    )
}

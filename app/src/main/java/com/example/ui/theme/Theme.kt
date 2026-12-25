package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BeltLedgerDarkColorScheme = darkColorScheme(
    primary = ChampionshipGold,
    onPrimary = ObsidianDeep,
    primaryContainer = DeepBronzeContainer,
    onPrimaryContainer = ChampionshipGoldLight,
    secondary = OctagonCrimson,
    onSecondary = IvoryText,
    secondaryContainer = CrimsonContainer,
    onSecondaryContainer = Color(0xFFFFB4B4),
    tertiary = SteelIce,
    onTertiary = ObsidianDeep,
    tertiaryContainer = SteelContainer,
    onTertiaryContainer = Color(0xFFBDE0F5),
    background = ObsidianBg,
    onBackground = IvoryText,
    surface = SlateSurface,
    onSurface = IvoryText,
    surfaceVariant = SlateElevated,
    onSurfaceVariant = MutedSlateText,
    surfaceContainerLowest = ObsidianDeep,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateElevated,
    surfaceContainerHigh = SlateHighest,
    surfaceContainerHighest = Color(0xFF2E3340),
    outline = HairlineBorder,
    outlineVariant = Color(0xFF20242E),
    error = OctagonCrimson,
    onError = IvoryText,
)

private val BeltLedgerLightColorScheme = lightColorScheme(
    primary = LightGoldPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF5E6BE),
    onPrimaryContainer = Color(0xFF2E2000),
    secondary = OctagonCrimson,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDAD6),
    onSecondaryContainer = Color(0xFF410002),
    tertiary = Color(0xFF21668E),
    onTertiary = Color.White,
    background = LightPaperBg,
    onBackground = LightInkText,
    surface = LightCardSurface,
    onSurface = LightInkText,
    surfaceVariant = Color(0xFFECE8DE),
    onSurfaceVariant = LightMutedText,
    outline = LightBorder,
)

val BeltLedgerShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun BeltLedgerTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) BeltLedgerDarkColorScheme else BeltLedgerLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BeltLedgerTypography,
        shapes = BeltLedgerShapes,
        content = content,
    )
}

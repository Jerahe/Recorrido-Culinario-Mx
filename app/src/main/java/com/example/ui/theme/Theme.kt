package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class MesaExtendedColors(
    val openText: Color,
    val openBackground: Color,
    val closedText: Color,
    val closedBackground: Color,
    val starColor: Color,
    val cardElevated: Color,
    val hairline: Color,
    val scrimBottom: Color,
    val scrimTop: Color,
    val matchBadgeBg: Color,
    val matchBadgeContent: Color,
    val brandYellow: Color,
    val brandRed: Color,
    val brandBlack: Color,
)

private val LightExtendedColors = MesaExtendedColors(
    openText = StatusOpenLight,
    openBackground = StatusOpenBgLight,
    closedText = StatusClosedLight,
    closedBackground = StatusClosedBgLight,
    starColor = StarGold,
    cardElevated = BrandWhite,
    hairline = LightHairline,
    scrimBottom = HeroScrimBottom,
    scrimTop = HeroScrimTop,
    matchBadgeBg = BrandYellow,
    matchBadgeContent = BrandBlack,
    brandYellow = BrandYellow,
    brandRed = BrandRed,
    brandBlack = BrandBlack,
)

private val DarkExtendedColors = MesaExtendedColors(
    openText = StatusOpenDark,
    openBackground = StatusOpenBgDark,
    closedText = StatusClosedDark,
    closedBackground = StatusClosedBgDark,
    starColor = BrandYellow,
    cardElevated = DarkCard,
    hairline = DarkOutline,
    scrimBottom = HeroScrimBottom,
    scrimTop = HeroScrimTop,
    matchBadgeBg = BrandYellow,
    matchBadgeContent = BrandBlack,
    brandYellow = BrandYellow,
    brandRed = BrandRedOnDark,
    brandBlack = BrandBlack,
)

val LocalMesaColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = BrandRed,
    onPrimary = BrandWhite,
    primaryContainer = BrandYellow,
    onPrimaryContainer = BrandBlack,
    secondary = BrandBlack,
    onSecondary = BrandYellow,
    secondaryContainer = BrandYellowSoft,
    onSecondaryContainer = BrandBlack,
    tertiary = BrandYellowDeep,
    onTertiary = BrandBlack,
    tertiaryContainer = BrandYellowSoft,
    onTertiaryContainer = BrandBlack,
    background = LightCanvas,
    onBackground = BrandBlack,
    surface = LightCanvas,
    onSurface = BrandBlack,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightMutedText,
    surfaceContainerLowest = BrandWhite,
    surfaceContainerLow = BrandWhite,
    surfaceContainer = LightSurfaceVariant,
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = Color(0xFFE3E3E3),
    outline = LightOutline,
    outlineVariant = LightHairline,
)

private val DarkColorScheme = darkColorScheme(
    primary = BrandYellow,
    onPrimary = BrandBlack,
    primaryContainer = BrandYellowContainerDark,
    onPrimaryContainer = BrandYellow,
    secondary = BrandRedOnDark,
    onSecondary = BrandWhite,
    secondaryContainer = BrandRedContainerDark,
    onSecondaryContainer = Color(0xFFFFDBD9),
    tertiary = BrandYellow,
    onTertiary = BrandBlack,
    tertiaryContainer = BrandYellowContainerDark,
    onTertiaryContainer = BrandYellow,
    background = DarkCanvas,
    onBackground = DarkTextPrimary,
    surface = DarkCanvas,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = Color(0xFF0A0A0A),
    surfaceContainerLow = DarkCard,
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = Color(0xFF3E3824),
    outline = DarkOutline,
    outlineVariant = Color(0xFF2E2A1E),
)

val MesaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

object MesaTheme {
    val colors: MesaExtendedColors
        @Composable get() = LocalMesaColors.current
}

@Composable
fun MesaVivaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalMesaColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MesaTypography,
            shapes = MesaShapes,
            content = content,
        )
    }
}

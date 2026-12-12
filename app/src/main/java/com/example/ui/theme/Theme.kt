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
data class ImpactExtraColors(
    val isDark: Boolean,
    val accent: Color,
    val onAccent: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val warning: Color,
    // Tactile Duolingo + Premium tokens (3D face & shadow lips)
    val featherGreen: Color,
    val featherGreenDark: Color,
    val featherGreenText: Color,
    val gold: Color,
    val goldDark: Color,
    val goldText: Color,
    val goldSoft: Color,
    val flame: Color,
    val flameDark: Color,
    val flameText: Color,
    val flameSoft: Color,
    val skyBlue: Color,
    val skyBlueDark: Color,
    val skyBlueText: Color,
    val skyBlueSoft: Color,
    val purple: Color,
    val purpleDark: Color,
    val purpleText: Color,
    val purpleSoft: Color,
    val cardBorder: Color,
    val cardLip: Color,
    val obsidianHero: Color,
    val obsidianHeroMid: Color,
    val obsidianHeroShadow: Color,
)

val LocalImpactColors = staticCompositionLocalOf {
    ImpactExtraColors(
        isDark = false,
        accent = SunGold,
        onAccent = DeepForestGreen,
        accentContainer = SunGoldSoft,
        onAccentContainer = OnAccentContainer,
        surfaceContainerLow = SurfaceContainerLow,
        surfaceContainer = SurfaceContainer,
        surfaceContainerHigh = SurfaceContainerHigh,
        warning = Warning,
        featherGreen = FeatherGreen,
        featherGreenDark = FeatherGreenDark,
        featherGreenText = FeatherGreenDark,
        gold = SunGold,
        goldDark = SunGoldDark,
        goldText = SunGoldDark,
        goldSoft = SunGoldSoft,
        flame = StreakFlame,
        flameDark = StreakFlameDark,
        flameText = StreakFlameDark,
        flameSoft = StreakFlameSoft,
        skyBlue = SkyBlue,
        skyBlueDark = SkyBlueDark,
        skyBlueText = SkyBlueDark,
        skyBlueSoft = SkyBlueSoft,
        purple = BerryPurple,
        purpleDark = BerryPurpleDark,
        purpleText = BerryPurpleDark,
        purpleSoft = BerryPurpleSoft,
        cardBorder = OutlineVariant,
        cardLip = CardShadowBorder,
        obsidianHero = DeepForestGreen,
        obsidianHeroMid = DeepForestMid,
        obsidianHeroShadow = DeepForestShadow,
    )
}

private val LightColorScheme = lightColorScheme(
    primary = FeatherGreen,
    onPrimary = PureWhite,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = SkyBlue,
    onSecondary = PureWhite,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    tertiary = SunGold,
    onTertiary = DeepForestGreen,
    tertiaryContainer = AccentContainer,
    onTertiaryContainer = OnAccentContainer,
    background = WarmOffWhite,
    onBackground = DarkCharcoal,
    surface = PureWhite,
    onSurface = DarkCharcoal,
    surfaceVariant = SurfaceContainerLow,
    onSurfaceVariant = OnSurfaceVariant,
    outline = Outline,
    outlineVariant = OutlineVariant,
    error = ErrorRed,
    onError = PureWhite,
)

private val DarkColorScheme = darkColorScheme(
    primary = FeatherGreen,
    onPrimary = PureWhite,
    primaryContainer = Color(0xFF1A3A22),
    onPrimaryContainer = Color(0xFFD8FFC0),
    secondary = SkyBlue,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFF0E3A54),
    onSecondaryContainer = SkyBlueSoft,
    tertiary = SunGold,
    onTertiary = DeepForestGreen,
    tertiaryContainer = Color(0xFF4A3800),
    onTertiaryContainer = SunGoldSoft,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceLow,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = Outline,
    outlineVariant = DarkOutlineVariant,
    error = CoralRed,
    onError = PureWhite,
)

val ImpactForestShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun ImpactForestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) {
        ImpactExtraColors(
            isDark = true,
            accent = SunGold,
            onAccent = DeepForestGreen,
            accentContainer = Color(0xFF4A3800),
            onAccentContainer = SunGoldSoft,
            surfaceContainerLow = DarkSurfaceLow,
            surfaceContainer = DarkSurfaceHigh,
            surfaceContainerHigh = Color(0xFF334E59),
            warning = StreakFlame,
            featherGreen = FeatherGreen,
            featherGreenDark = FeatherGreenDark,
            featherGreenText = FeatherGreenHighlight,
            gold = SunGold,
            goldDark = SunGoldDark,
            goldText = Color(0xFFFFD84D),
            goldSoft = Color(0xFF332808),
            flame = StreakFlame,
            flameDark = StreakFlameDark,
            flameText = Color(0xFFFFAE33),
            flameSoft = Color(0xFF362208),
            skyBlue = SkyBlue,
            skyBlueDark = SkyBlueDark,
            skyBlueText = Color(0xFF49C0F8),
            skyBlueSoft = Color(0xFF0C2E42),
            purple = BerryPurple,
            purpleDark = BerryPurpleDark,
            purpleText = Color(0xFFC2A3FF),
            purpleSoft = Color(0xFF291D42),
            cardBorder = DarkOutlineVariant,
            cardLip = DarkCardShadow,
            obsidianHero = DeepForestGreen,
            obsidianHeroMid = DeepForestMid,
            obsidianHeroShadow = DeepForestShadow,
        )
    } else {
        ImpactExtraColors(
            isDark = false,
            accent = SunGold,
            onAccent = DeepForestGreen,
            accentContainer = SunGoldSoft,
            onAccentContainer = OnAccentContainer,
            surfaceContainerLow = SurfaceContainerLow,
            surfaceContainer = SurfaceContainer,
            surfaceContainerHigh = SurfaceContainerHigh,
            warning = Warning,
            featherGreen = FeatherGreen,
            featherGreenDark = FeatherGreenDark,
            featherGreenText = FeatherGreenDark,
            gold = SunGold,
            goldDark = SunGoldDark,
            goldText = SunGoldDark,
            goldSoft = SunGoldSoft,
            flame = StreakFlame,
            flameDark = StreakFlameDark,
            flameText = StreakFlameDark,
            flameSoft = StreakFlameSoft,
            skyBlue = SkyBlue,
            skyBlueDark = SkyBlueDark,
            skyBlueText = SkyBlueDark,
            skyBlueSoft = SkyBlueSoft,
            purple = BerryPurple,
            purpleDark = BerryPurpleDark,
            purpleText = BerryPurpleDark,
            purpleSoft = BerryPurpleSoft,
            cardBorder = OutlineVariant,
            cardLip = CardShadowBorder,
            obsidianHero = DeepForestGreen,
            obsidianHeroMid = DeepForestMid,
            obsidianHeroShadow = DeepForestShadow,
        )
    }

    CompositionLocalProvider(LocalImpactColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ImpactForestTypography,
            shapes = ImpactForestShapes,
            content = content,
        )
    }
}

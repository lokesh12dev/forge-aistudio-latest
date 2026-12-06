package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.AppThemeMode

// Locked FORGE Crimson Design System Tokens
val ForgeBackground = Color(0xFF141414)
val ForgeSurface = Color(0xFF1C1C1C)
val ForgeElevated = Color(0xFF262626)
val ForgeInput = Color(0xFF333333)
val ForgeBorder = Color(0xFF424242)
val ForgeNavSurface = Color(0xFF151515)

val ForgeCrimson = Color(0xFF801B16)
val ForgeActiveCrimson = Color(0xFFAD2720)
val ForgeDeepCrimson = Color(0xFF4A1310)
val ForgeCrimsonGlow = Color(0xFF9C2019)

val ForgePrimaryText = Color(0xFFF5F3F2)
val ForgeSecondaryText = Color(0xFFA3A3A3)
val ForgeMutedText = Color(0xFF727272)

val ForgeSuccess = Color(0xFF078348)
val ForgeWarning = Color(0xFFC99B43)
val ForgeProgramViolet = Color(0xFF7561C8)

// Coordinated Light Mode Tokens
val OffWhiteBg = Color(0xFFF8F6F5)
val PureWhiteCard = Color(0xFFFFFFFF)
val WarmSurfaceVariant = Color(0xFFEEEAE8)
val CharcoalInk = Color(0xFF141414)
val MutedInkLight = Color(0xFF5D5755)
val MutedInkDark = ForgeSecondaryText

// Backward-compatible semantic aliases unified to FORGE Crimson
val ElectricLime = ForgeActiveCrimson
val SoftLime = Color(0xFFF8DCDA)
val ObsidianBg = ForgeBackground
val ObsidianCard = ForgeSurface
val ObsidianElevated = ForgeElevated
val ObsidianBorder = ForgeBorder

val CoralAccent = Color(0xFFD9534F)
val ProteinBlue = Color(0xFF4C8BF5)
val CarbsAmber = ForgeWarning
val FatEmerald = ForgeSuccess
val DangerRed = Color(0xFFDC3545)

// Locked FORGE Crimson Gradients
val ForgeSelectedGradient: Brush = Brush.linearGradient(
    colors = listOf(Color(0xFF9C2019), Color(0xFF45120F))
)

val ForgeAmbienceGradient: Brush = Brush.verticalGradient(
    colors = listOf(Color(0xFF541916), Color(0xFF211817), Color(0xFF141414))
)

val ForgeElevatedGradient: Brush = Brush.verticalGradient(
    colors = listOf(Color(0xFF383838), Color(0xFF202020))
)

val ForgeHeroGradient: Brush = Brush.verticalGradient(
    colors = listOf(Color(0xFF354650), Color(0xFF15191B))
)

data class ForgeSemanticColors(
    val lime: Color,
    val onLime: Color,
    val crimson: Color,
    val activeCrimson: Color,
    val deepCrimson: Color,
    val success: Color,
    val warning: Color,
    val programViolet: Color,
    val inputSurface: Color,
    val navSurface: Color,
    val mutedText: Color,
    val coral: Color,
    val protein: Color,
    val carbs: Color,
    val fat: Color,
    val fiber: Color,
    val cardBorder: Color,
    val elevatedSurface: Color
)

val LocalForgeColors = staticCompositionLocalOf {
    ForgeSemanticColors(
        lime = ForgeActiveCrimson,
        onLime = ForgePrimaryText,
        crimson = ForgeCrimson,
        activeCrimson = ForgeActiveCrimson,
        deepCrimson = ForgeDeepCrimson,
        success = ForgeSuccess,
        warning = ForgeWarning,
        programViolet = ForgeProgramViolet,
        inputSurface = ForgeInput,
        navSurface = ForgeNavSurface,
        mutedText = ForgeMutedText,
        coral = CoralAccent,
        protein = ProteinBlue,
        carbs = CarbsAmber,
        fat = FatEmerald,
        fiber = ForgeSuccess,
        cardBorder = ForgeBorder,
        elevatedSurface = ForgeElevated
    )
}

private val ForgeDarkColorScheme = darkColorScheme(
    primary = ForgeActiveCrimson,
    onPrimary = ForgePrimaryText,
    primaryContainer = ForgeDeepCrimson,
    onPrimaryContainer = ForgePrimaryText,
    secondary = ForgeCrimson,
    onSecondary = ForgePrimaryText,
    secondaryContainer = Color(0xFF341412),
    onSecondaryContainer = Color(0xFFF3C6C3),
    tertiary = ForgeProgramViolet,
    onTertiary = ForgePrimaryText,
    background = ForgeBackground,
    onBackground = ForgePrimaryText,
    surface = ForgeSurface,
    onSurface = ForgePrimaryText,
    surfaceVariant = ForgeElevated,
    onSurfaceVariant = ForgeSecondaryText,
    outline = ForgeBorder,
    error = DangerRed,
    onError = Color.White
)

private val ForgeLightColorScheme = lightColorScheme(
    primary = ForgeCrimson,
    onPrimary = Color.White,
    primaryContainer = SoftLime,
    onPrimaryContainer = ForgeDeepCrimson,
    secondary = ForgeActiveCrimson,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF9E5E4),
    onSecondaryContainer = ForgeDeepCrimson,
    tertiary = ForgeProgramViolet,
    onTertiary = Color.White,
    background = OffWhiteBg,
    onBackground = CharcoalInk,
    surface = PureWhiteCard,
    onSurface = CharcoalInk,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = MutedInkLight,
    outline = Color(0xFFDAD2CF),
    error = DangerRed,
    onError = Color.White
)

val ForgeShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ForgeFitnessTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (isDark) ForgeDarkColorScheme else ForgeLightColorScheme
    val semanticColors = if (isDark) {
        ForgeSemanticColors(
            lime = ForgeActiveCrimson,
            onLime = ForgePrimaryText,
            crimson = ForgeCrimson,
            activeCrimson = ForgeActiveCrimson,
            deepCrimson = ForgeDeepCrimson,
            success = ForgeSuccess,
            warning = ForgeWarning,
            programViolet = ForgeProgramViolet,
            inputSurface = ForgeInput,
            navSurface = ForgeNavSurface,
            mutedText = ForgeMutedText,
            coral = CoralAccent,
            protein = ProteinBlue,
            carbs = CarbsAmber,
            fat = FatEmerald,
            fiber = ForgeSuccess,
            cardBorder = ForgeBorder,
            elevatedSurface = ForgeElevated
        )
    } else {
        ForgeSemanticColors(
            lime = ForgeCrimson,
            onLime = Color.White,
            crimson = ForgeCrimson,
            activeCrimson = ForgeActiveCrimson,
            deepCrimson = ForgeDeepCrimson,
            success = ForgeSuccess,
            warning = Color(0xFFB3822B),
            programViolet = ForgeProgramViolet,
            inputSurface = WarmSurfaceVariant,
            navSurface = PureWhiteCard,
            mutedText = MutedInkLight,
            coral = CoralAccent,
            protein = ProteinBlue,
            carbs = Color(0xFFB3822B),
            fat = ForgeSuccess,
            fiber = ForgeSuccess,
            cardBorder = Color(0xFFE2DAD7),
            elevatedSurface = Color(0xFFF2ECEA)
        )
    }

    CompositionLocalProvider(LocalForgeColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ForgeTypography,
            shapes = ForgeShapes,
            content = content
        )
    }
}

package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.AppLang
import com.example.core.ThemeMode

@Immutable
data class BrainArcadeColors(
    val isLight: Boolean,
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val onSurface: Color,
    val muted: Color,
    val primary: Color,
    val primaryEnd: Color,
    val primary2: Color,
    val onPrimary: Color,
    val success: Color,
    val danger: Color,
    val warn: Color,
    val warnBg: Color,
    val onWarn: Color,
    val onStatus: Color,
    val scrim: Color,
    val border: Color,
    val zoneMemory: Color,
    val zoneFocus: Color,
    val zoneLogic: Color,
    val zoneWords: Color,
    val zoneSpeed: Color,
    val bevelDark: Color,
    val bevelSoft: Color,
    val bevelLight: Color,
    val onAccentSymbol: Color,
    val tileSat: Float,
    val tileLight: Float,
    val sky1: Color,
    val sky2: Color,
    val ruleInkBg: Color,
    val ruleInkFg: Color,
    val ruleWordBg: Color,
    val ruleWordFg: Color,
    val lightOn1: Color,
    val lightOn2: Color,
    val lightGlow: Color,
)

val DarkBrainColors = BrainArcadeColors(
    isLight = false,
    bg = Color(0xFF0F1226),
    surface = Color(0xFF1B1F3F),
    surface2 = Color(0xFF262B57),
    onSurface = Color(0xFFF5F6FF),
    muted = Color(0xFFA6AEDE),
    primary = Color(0xFF704EF8),
    primaryEnd = Color(0xFF3B6DE8),
    primary2 = Color(0xFF22D3EE),
    onPrimary = Color(0xFFFFFFFF),
    success = Color(0xFF34D399),
    danger = Color(0xFFFB7185),
    warn = Color(0xFFFBBF24),
    warnBg = Color(0xFFFBBF24),
    onWarn = Color(0xFF2B1D00),
    onStatus = Color(0xFF0F1226),
    scrim = Color(0xD6050614),
    border = Color(0x1AFFFFFF),
    zoneMemory = Color(0xFF7C5CFF),
    zoneFocus = Color(0xFF22D3EE),
    zoneLogic = Color(0xFF34D399),
    zoneWords = Color(0xFFF472B6),
    zoneSpeed = Color(0xFFFB923C),
    bevelDark = Color(0x38000000),
    bevelSoft = Color(0x24000000),
    bevelLight = Color(0x47FFFFFF),
    onAccentSymbol = Color(0xB80F1226),
    tileSat = 0.40f,
    tileLight = 0.26f,
    sky1 = Color(0xFF171A3C),
    sky2 = Color(0xFF2B2466),
    ruleInkBg = Color(0xFF0E4A5A),
    ruleInkFg = Color(0xFF67E8F9),
    ruleWordBg = Color(0xFF5B1F4A),
    ruleWordFg = Color(0xFFF9A8D4),
    lightOn1 = Color(0xFFFDE047),
    lightOn2 = Color(0xFFFB923C),
    lightGlow = Color(0xFFFBBF24),
)

val LightBrainColors = BrainArcadeColors(
    isLight = true,
    bg = Color(0xFFF4F1FF),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFECE9FF),
    onSurface = Color(0xFF1D1A3A),
    muted = Color(0xFF50557F),
    primary = Color(0xFF5E3BE8),
    primaryEnd = Color(0xFF2C5CD6),
    primary2 = Color(0xFF0B7F9A),
    onPrimary = Color(0xFFFFFFFF),
    success = Color(0xFF047454),
    danger = Color(0xFFBE123C),
    warn = Color(0xFF9A4D00),
    warnBg = Color(0xFFFCD34D),
    onWarn = Color(0xFF2B1D00),
    onStatus = Color(0xFFFFFFFF),
    scrim = Color(0x801E1946),
    border = Color(0x24281E6E),
    zoneMemory = Color(0xFF6D4AFF),
    zoneFocus = Color(0xFF0EA5C6),
    zoneLogic = Color(0xFF059669),
    zoneWords = Color(0xFFDB2777),
    zoneSpeed = Color(0xFFEA580C),
    bevelDark = Color(0x38000000),
    bevelSoft = Color(0x24000000),
    bevelLight = Color(0x47FFFFFF),
    onAccentSymbol = Color(0xB80F1226),
    tileSat = 0.70f,
    tileLight = 0.88f,
    sky1 = Color(0xFFBFE3FF),
    sky2 = Color(0xFFE3D6FF),
    ruleInkBg = Color(0xFFCFFAFE),
    ruleInkFg = Color(0xFF0E7490),
    ruleWordBg = Color(0xFFFCE7F3),
    ruleWordFg = Color(0xFFBE185D),
    lightOn1 = Color(0xFFFDE047),
    lightOn2 = Color(0xFFFB923C),
    lightGlow = Color(0xFFFBBF24),
)

val LocalBrainColors = staticCompositionLocalOf { DarkBrainColors }

val OutfitFontFamily = FontFamily(
    Font(R.font.outfit, FontWeight.Normal),
    Font(R.font.outfit, FontWeight.Medium),
    Font(R.font.outfit, FontWeight.SemiBold),
    Font(R.font.outfit, FontWeight.Bold),
    Font(R.font.outfit, FontWeight.ExtraBold),
    Font(R.font.outfit, FontWeight.Black),
)

val CairoFontFamily = FontFamily(
    Font(R.font.cairo, FontWeight.Normal),
    Font(R.font.cairo, FontWeight.Medium),
    Font(R.font.cairo, FontWeight.SemiBold),
    Font(R.font.cairo, FontWeight.Bold),
    Font(R.font.cairo, FontWeight.ExtraBold),
    Font(R.font.cairo, FontWeight.Black),
)

private fun buildTypography(fontFamily: FontFamily): Typography = Typography(
    displayLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Black, fontSize = 52.sp, lineHeight = 56.sp),
    headlineLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Black, fontSize = 29.sp, lineHeight = 34.sp),
    headlineMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, lineHeight = 30.sp),
    headlineSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 24.sp),
    titleMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp),
)

@Composable
fun BrainArcadeTheme(
    themeMode: ThemeMode,
    lang: AppLang,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val useLight = when (themeMode) {
        ThemeMode.LIGHT -> true
        ThemeMode.DARK -> false
        ThemeMode.SYSTEM -> !systemDark
    }
    val brainColors = if (useLight) LightBrainColors else DarkBrainColors
    val m3Scheme = if (useLight) {
        lightColorScheme(
            primary = brainColors.primary,
            onPrimary = brainColors.onPrimary,
            secondary = brainColors.primary2,
            background = brainColors.bg,
            onBackground = brainColors.onSurface,
            surface = brainColors.surface,
            onSurface = brainColors.onSurface,
            surfaceVariant = brainColors.surface2,
            onSurfaceVariant = brainColors.muted,
            error = brainColors.danger,
            outline = brainColors.border,
        )
    } else {
        darkColorScheme(
            primary = brainColors.primary,
            onPrimary = brainColors.onPrimary,
            secondary = brainColors.primary2,
            background = brainColors.bg,
            onBackground = brainColors.onSurface,
            surface = brainColors.surface,
            onSurface = brainColors.onSurface,
            surfaceVariant = brainColors.surface2,
            onSurfaceVariant = brainColors.muted,
            error = brainColors.danger,
            outline = brainColors.border,
        )
    }
    val layoutDir = if (lang == AppLang.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
    val typography = buildTypography(if (lang == AppLang.AR) CairoFontFamily else OutfitFontFamily)

    CompositionLocalProvider(
        LocalBrainColors provides brainColors,
        LocalLayoutDirection provides layoutDir,
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = typography,
            content = content,
        )
    }
}

fun Color.mixWith(other: Color, ratio: Float): Color {
    val r = ratio.coerceIn(0f, 1f)
    return Color(
        red = red * (1f - r) + other.red * r,
        green = green * (1f - r) + other.green * r,
        blue = blue * (1f - r) + other.blue * r,
        alpha = alpha * (1f - r) + other.alpha * r,
    )
}

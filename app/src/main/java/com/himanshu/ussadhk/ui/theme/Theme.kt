package com.himanshu.ussadhk.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalIsDarkTheme = staticCompositionLocalOf { false }

@Immutable
data class UssadhkSemanticColors(
    val isDark: Boolean,
    val background: Color,
    val cardBg: Color,
    val cardBorder: Color,
    val headerBgLight: Color,
    val headerEmerald: Color,
    val brandTitleGreen: Color,
    val brandAccentGreen: Color,
    val searchPillBg: Color,
    val inputPillBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val mintHighlightBg: Color,
    val mintHighlightBorder: Color,
    val ownerCardBg: Color,
    val navPillBg: Color,
    val navPillBorder: Color,
    val navActivePillBg: Color,
    val navActiveContent: Color,
    val navInactiveContent: Color,
    val wallpaperBg: Color,
    val wallpaperDoodle: Color,
    val bubbleSent: Color,
    val bubbleReceived: Color,
    val timeRevealPill: Color,
    val dividerColor: Color
)

private val LightSemanticColors = UssadhkSemanticColors(
    isDark = false,
    background = Color(0xFFF8FAF9),
    cardBg = Color(0xFFFFFFFF),
    cardBorder = Color(0xFFEAEEF2),
    headerBgLight = Color(0xFFFFFFFF),
    headerEmerald = UssadhkHeaderEmerald,
    brandTitleGreen = UssadhkBrandDarkGreen,
    brandAccentGreen = UssadhkBrandGreen,
    searchPillBg = Color(0xFFF1F3F5),
    inputPillBg = Color(0xFFF6F7F8),
    textPrimary = Color(0xFF111827),
    textSecondary = Color(0xFF6B7280),
    mintHighlightBg = Color(0xFFE7F7EB),
    mintHighlightBorder = Color(0xFF28A745),
    ownerCardBg = Color(0xFFE6F4EA),
    navPillBg = Color(0xFFFFFFFF),
    navPillBorder = Color(0xFFE6EAEF),
    navActivePillBg = Color(0xFFDFF2E4),
    navActiveContent = Color(0xFF0E8A2F),
    navInactiveContent = Color(0xFF1F2937),
    wallpaperBg = Color(0xFFEFEAE2),
    wallpaperDoodle = Color(0xFFE1DBD0),
    bubbleSent = BubbleSentLight,
    bubbleReceived = BubbleReceivedLight,
    timeRevealPill = Color(0xFFD2D5DA),
    dividerColor = Color(0xFFEAECEF)
)

private val DarkSemanticColors = UssadhkSemanticColors(
    isDark = true,
    background = Color(0xFF0D1113),
    cardBg = Color(0xFF151B1E),
    cardBorder = Color(0xFF273035),
    headerBgLight = Color(0xFF12171A),
    headerEmerald = Color(0xFF0D4A2C),
    brandTitleGreen = Color(0xFFF6F8FA),
    brandAccentGreen = UssadhkBrightGreen,
    searchPillBg = Color(0xFF1B2327),
    inputPillBg = Color(0xFF1A2226),
    textPrimary = Color(0xFFF3F6F8),
    textSecondary = Color(0xFF8E9BA3),
    mintHighlightBg = Color(0xFF173522),
    mintHighlightBorder = Color(0xFF25C157),
    ownerCardBg = Color(0xFF13291C),
    navPillBg = Color(0xFF151C20),
    navPillBorder = Color(0xFF263036),
    navActivePillBg = Color(0xFF1A4B2A),
    navActiveContent = Color(0xFF2FE066),
    navInactiveContent = Color(0xFFD1D9DE),
    wallpaperBg = Color(0xFF0B141A),
    wallpaperDoodle = Color(0xFF142129),
    bubbleSent = BubbleSentDark,
    bubbleReceived = BubbleReceivedDark,
    timeRevealPill = Color(0xFF26333B),
    dividerColor = Color(0xFF242D32)
)

val LocalUssadhkColors = staticCompositionLocalOf { LightSemanticColors }

object UssadhkThemeTokens {
    val colors: UssadhkSemanticColors
        @Composable
        get() = LocalUssadhkColors.current
}

private val UssadhkDarkColorScheme = darkColorScheme(
    primary = UssadhkBrightGreen,
    onPrimary = Color(0xFF05240E),
    primaryContainer = Color(0xFF173522),
    onPrimaryContainer = Color(0xFFB7F4C8),
    secondary = UssadhkBlue,
    onSecondary = Color.White,
    tertiary = UssadhkOwnerRed,
    background = Color(0xFF0D1113),
    onBackground = Color(0xFFF3F6F8),
    surface = Color(0xFF151B1E),
    onSurface = Color(0xFFF3F6F8),
    surfaceVariant = Color(0xFF1C2428),
    onSurfaceVariant = Color(0xFF8E9BA3),
    outline = Color(0xFF273035),
    error = UssadhkOwnerRed,
    onError = Color.White
)

private val UssadhkLightColorScheme = lightColorScheme(
    primary = UssadhkBrandGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDFF2E4),
    onPrimaryContainer = Color(0xFF094E1E),
    secondary = UssadhkBlue,
    onSecondary = Color.White,
    tertiary = UssadhkOwnerRed,
    background = Color(0xFFF8FAF9),
    onBackground = Color(0xFF111827),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFF1F3F5),
    onSurfaceVariant = Color(0xFF6B7280),
    outline = Color(0xFFE5E9EE),
    error = UssadhkOwnerRed,
    onError = Color.White
)

@Composable
fun UssadhkTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    val semantic = if (darkTheme) DarkSemanticColors else LightSemanticColors
    CompositionLocalProvider(
        LocalIsDarkTheme provides darkTheme,
        LocalUssadhkColors provides semantic
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) UssadhkDarkColorScheme else UssadhkLightColorScheme,
            typography = UssadhkTypography,
            content = content
        )
    }
}

package com.himanshu.ussadhk.ui.theme
import androidx.compose.material3.*
import androidx.compose.runtime.*

val LocalIsDarkTheme = staticCompositionLocalOf { true }

private val UssadhkDarkColorScheme = darkColorScheme(
    primary = UssadhkBlue, onPrimary = UssadhkWhite, secondary = UssadhkPurple, onSecondary = UssadhkWhite,
    tertiary = UssadhkOwnerRed, background = UssadhkBlack, onBackground = UssadhkWhite,
    surface = UssadhkSurface, onSurface = UssadhkWhite, surfaceVariant = UssadhkSurfaceElevated,
    onSurfaceVariant = UssadhkGrey, outline = UssadhkOutline, error = UssadhkOwnerRed, onError = UssadhkWhite
)
private val UssadhkLightColorScheme = lightColorScheme(
    primary = UssadhkBlue, onPrimary = UssadhkWhite, secondary = UssadhkPurple, onSecondary = UssadhkWhite,
    tertiary = UssadhkOwnerRed, background = UssadhkLightBg, onBackground = UssadhkLightText,
    surface = UssadhkLightSurface, onSurface = UssadhkLightText, surfaceVariant = UssadhkLightSurfaceElevated,
    onSurfaceVariant = UssadhkLightSubtext, outline = UssadhkLightOutline, error = UssadhkOwnerRed, onError = UssadhkWhite
)

@Composable
fun UssadhkTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        MaterialTheme(colorScheme = if (darkTheme) UssadhkDarkColorScheme else UssadhkLightColorScheme, typography = UssadhkTypography, content = content)
    }
}

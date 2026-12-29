package io.github.yakayna.garenaavatar.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

private val LightColors = lightColorScheme().copy(
    primary = Color(0xFFB64E1B),
    onPrimary = Color(0xFFFFFFFF),
    primaryVariant = Color(0xFFB64E1B),
    onPrimaryVariant = Color(0xFFFFDCC8),
    primaryContainer = Color(0xFFF2D8C4),
    onPrimaryContainer = Color(0xFF3E1A07),
    secondary = Color(0xFFEDE5DF),
    onSecondary = Color(0xFF28211D),
    secondaryVariant = Color(0xFFEFE8E2),
    onSecondaryVariant = Color(0xFF2F2622),
    disabledSecondaryVariant = Color(0xFFF3EEE9),
    disabledOnSecondaryVariant = Color(0xFFB7ADA5),
    secondaryContainer = Color(0xFFF0EAE5),
    onSecondaryContainer = Color(0xFF6E625B),
    secondaryContainerVariant = Color(0xFFF0EAE5),
    onSecondaryContainerVariant = Color(0xFF756A63),
    tertiaryContainer = Color(0xFFFCE6D6),
    onTertiaryContainer = Color(0xFFAD4C1A),
    background = Color(0xFFF6F3EF),
    onBackground = Color(0xFF201B18),
    onBackgroundVariant = Color(0xFF746A63),
    surface = Color(0xFFF6F3EF),
    onSurface = Color(0xFF201B18),
    surfaceVariant = Color(0xFFFFFFFF),
    onSurfaceSecondary = Color(0xCC201B18),
    onSurfaceVariantSummary = Color(0x99201B18),
    onSurfaceVariantActions = Color(0x661D1814),
    disabledOnSurface = Color(0xFFB4ABA4),
    surfaceContainer = Color(0xFFFFFFFF),
    onSurfaceContainer = Color(0xFF201B18),
    onSurfaceContainerVariant = Color(0xFF756A63),
    surfaceContainerHigh = Color(0xFFEFEAE5),
    onSurfaceContainerHigh = Color(0xFF6F655F),
    surfaceContainerHighest = Color(0xFFE8E1DB),
    onSurfaceContainerHighest = Color(0xFF201B18),
    outline = Color(0xFFE5DDD6),
    dividerLine = Color(0xFFECE6E0),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFE9E6),
    onErrorContainer = Color(0xFF5D1714),
    disabledPrimary = Color(0xFFE8D6CA),
    disabledOnPrimary = Color(0xFFFFF8F4),
    disabledPrimaryButton = Color(0xFFE8D6CA),
    disabledOnPrimaryButton = Color(0xFF927F72),
    windowDimming = Color(0x66000000),
)

private val DarkColors = darkColorScheme().copy(
    primary = Color(0xFFFF9D62),
    onPrimary = Color(0xFF3D1C08),
    primaryVariant = Color(0xFFFF9D62),
    onPrimaryVariant = Color(0xFFFFD6BD),
    primaryContainer = Color(0xFF4E2B18),
    onPrimaryContainer = Color(0xFFFFDCC8),
    secondary = Color(0xFF2B2825),
    onSecondary = Color(0xFFF2ECE6),
    secondaryVariant = Color(0xFF292522),
    onSecondaryVariant = Color(0xFFEFE6E0),
    disabledSecondaryVariant = Color(0xFF2C2825),
    disabledOnSecondaryVariant = Color(0xFF7B7169),
    secondaryContainer = Color(0xFF23201D),
    onSecondaryContainer = Color(0xFFB8ABA2),
    secondaryContainerVariant = Color(0xFF26221F),
    onSecondaryContainerVariant = Color(0xFFB0A39A),
    tertiaryContainer = Color(0xFF3B271A),
    onTertiaryContainer = Color(0xFFFFB184),
    background = Color(0xFF0D0C0B),
    onBackground = Color(0xFFF3EEE9),
    onBackgroundVariant = Color(0xFFB3A89F),
    surface = Color(0xFF0D0C0B),
    onSurface = Color(0xFFF3EEE9),
    surfaceVariant = Color(0xFF1B1917),
    onSurfaceSecondary = Color(0xCCF3EEE9),
    onSurfaceVariantSummary = Color(0x99F3EEE9),
    onSurfaceVariantActions = Color(0x66F3EEE9),
    disabledOnSurface = Color(0xFF6F665F),
    surfaceContainer = Color(0xFF1B1917),
    onSurfaceContainer = Color(0xFFF3EEE9),
    onSurfaceContainerVariant = Color(0xFFB0A39A),
    surfaceContainerHigh = Color(0xFF24211E),
    onSurfaceContainerHigh = Color(0xFFB8ADA4),
    surfaceContainerHighest = Color(0xFF2D2925),
    onSurfaceContainerHighest = Color(0xFFF3EEE9),
    outline = Color(0xFF3B3530),
    dividerLine = Color(0xFF332E29),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF3B1210),
    onErrorContainer = Color(0xFFFFDAD6),
    disabledPrimary = Color(0xFF4A3326),
    disabledOnPrimary = Color(0xFF9F8D80),
    disabledPrimaryButton = Color(0xFF4A3326),
    disabledOnPrimaryButton = Color(0xFF9F8D80),
    windowDimming = Color(0x99000000),
)

@Composable
fun AvatarTheme(content: @Composable () -> Unit) {
    val controller = remember {
        ThemeController(
            colorSchemeMode = ColorSchemeMode.System,
            lightColors = LightColors,
            darkColors = DarkColors,
        )
    }
    MiuixTheme(controller = controller, content = content)
}

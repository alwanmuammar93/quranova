package id.quranova.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = PureWhite,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = NavyInk,
    secondary = SlateSecondary,
    onSecondary = PureWhite,
    secondaryContainer = SecondaryContainerLight,
    onSecondaryContainer = NavyPrimary,
    tertiary = EmeraldTertiary,
    onTertiary = PureWhite,
    tertiaryContainer = TertiaryContainerLight,
    onTertiaryContainer = OnTertiaryContainerLight,
    background = CoolOffWhite,
    onBackground = NavyInk,
    surface = PureWhite,
    onSurface = NavyInk,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = SlateMuted,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = ErrorRed,
    onError = PureWhite,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    scrim = Color(0x66081A2E),
)

val DarkColorScheme = darkColorScheme(
    primary = OutlineLight,
    onPrimary = NavyInk,
    primaryContainer = SlateSecondary,
    onPrimaryContainer = CoolOffWhite,
    secondary = SlateSecondary,
    onSecondary = CoolOffWhite,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = OutlineLight,
    tertiary = EmeraldTertiary,
    onTertiary = PureWhite,
    tertiaryContainer = OnTertiaryContainerLight,
    onTertiaryContainer = TertiaryContainerLight,
    background = NavyInk,
    onBackground = CoolOffWhite,
    surface = NavyPrimary,
    onSurface = CoolOffWhite,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = OutlineLight,
    outline = SlateSecondary,
    outlineVariant = SlateSecondary,
    error = DarkError,
    onError = DarkOnError,
    scrim = Color(0x88000000),
)

@Composable
fun QTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = QTypography,
            shapes = QShapes,
            content = content,
        )
    }
}

object QuranovaTheme {
    val extendedColors: ExtendedColors
        @Composable
        get() = LocalExtendedColors.current
}

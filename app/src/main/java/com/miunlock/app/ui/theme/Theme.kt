package com.miunlock.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.miunlock.app.domain.AppearanceTheme
import com.miunlock.app.domain.FontSize
import com.miunlock.app.domain.ThemeMode

private val OrangeAccent = Color(0xFFFF6900)
private val OrangeAccentSoft = Color(0xFFFFE2CC)
val PaperDark = Color(0xFF211A16)

/**
 * Accent used by buttons and section marks all over the app.
 * It follows the chosen appearance, so older screens that ask for
 * MiOrange pick up the Material You accent without code changes.
 */
val LocalAccent = staticCompositionLocalOf { OrangeAccent }
val LocalAccentSoft = staticCompositionLocalOf { OrangeAccentSoft }

/** Which appearance is active, for cards/backgrounds that style themselves. */
val LocalAppearance = staticCompositionLocalOf { AppearanceTheme.M3_EXPRESSIVE }

val MiOrange: Color
    @Composable get() = LocalAccent.current

val MiOrangeSoft: Color
    @Composable get() = LocalAccentSoft.current

/** Original look: warm dark background, orange accent. */
private val MiOrangeColors = darkColorScheme(
    primary = Color(0xFFFF8A3D),
    onPrimary = Color(0xFF421700),
    primaryContainer = Color(0xFF633000),
    onPrimaryContainer = Color(0xFFFFDCC4),
    secondary = Color(0xFFFFB780),
    background = PaperDark,
    onBackground = Color(0xFFF2E3D8),
    surface = Color(0xFF2B211B),
    onSurface = Color(0xFFF2E3D8),
    outline = Color(0xFFB99A84),
    error = Color(0xFFFFB4A3),
)

/**
 * Material 3 look for phones without dynamic color (below Android 12):
 * deep violet/teal scheme with the larger corner radii M3 Expressive
 * screens lean on.
 */

/** Mi Orange in light mode: warm paper background, same orange accent. */
private val MiOrangeLightColors = lightColorScheme(
    primary = Color(0xFFE85D00),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE2CC),
    onPrimaryContainer = Color(0xFF5C2400),
    secondary = Color(0xFF9A5B2E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFE8D6),
    onSecondaryContainer = Color(0xFF4A2A10),
    tertiary = Color(0xFF7A5C00),
    background = Color(0xFFFFF7F0),
    onBackground = Color(0xFF2B1B10),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF2B1B10),
    surfaceVariant = Color(0xFFF3E2D3),
    onSurfaceVariant = Color(0xFF5C4633),
    outline = Color(0xFFA98A70),
    error = Color(0xFFBA1A1A),
)

private val MaterialYouFallbackDark = darkColorScheme(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B),
    onPrimaryContainer = Color(0xFFEADDFF),
    secondary = Color(0xFFCCC2DC),
    onSecondary = Color(0xFF332D41),
    secondaryContainer = Color(0xFF4A4458),
    onSecondaryContainer = Color(0xFFE8DEF8),
    tertiary = Color(0xFF7FD8BE),
    onTertiary = Color(0xFF00382B),
    tertiaryContainer = Color(0xFF00513F),
    onTertiaryContainer = Color(0xFF9BF5D8),
    background = Color(0xFF141218),
    onBackground = Color(0xFFE6E0E9),
    surface = Color(0xFF1D1B20),
    onSurface = Color(0xFFE6E0E9),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = Color(0xFF938F99),
    error = Color(0xFFF2B8B5),
)

private val MaterialYouFallbackLight = lightColorScheme(
    primary = Color(0xFF6750A4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEADDFF),
    onPrimaryContainer = Color(0xFF21005D),
    secondary = Color(0xFF625B71),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8DEF8),
    onSecondaryContainer = Color(0xFF1D192B),
    tertiary = Color(0xFF006A5A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF9BF5D8),
    onTertiaryContainer = Color(0xFF002019),
    background = Color(0xFFFEF7FF),
    onBackground = Color(0xFF1D1B20),
    surface = Color(0xFFFEF7FF),
    onSurface = Color(0xFF1D1B20),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFF79747E),
    error = Color(0xFFBA1A1A),
)

private val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)


/**
 * Material 3 Expressive: vibrant tonal palette, bold shapes and
 * emphasized type, the way Google's latest M3 guidance leans.
 * The bundled material3 (1.3.0) has no expressive APIs yet, so the
 * look is built from a custom scheme, shapes and typography.
 */
private val ExpressiveColors = darkColorScheme(
    primary = Color(0xFFFFB4E6),
    onPrimary = Color(0xFF5B0040),
    primaryContainer = Color(0xFF8A0063),
    onPrimaryContainer = Color(0xFFFFD8F0),
    secondary = Color(0xFF9BE7C4),
    onSecondary = Color(0xFF003824),
    secondaryContainer = Color(0xFF00513A),
    onSecondaryContainer = Color(0xFFB7F5D6),
    tertiary = Color(0xFFFFD479),
    onTertiary = Color(0xFF4A2E00),
    tertiaryContainer = Color(0xFF6B4500),
    onTertiaryContainer = Color(0xFFFFE2A8),
    background = Color(0xFF17101F),
    onBackground = Color(0xFFF3E8FF),
    surface = Color(0xFF241832),
    onSurface = Color(0xFFF3E8FF),
    surfaceVariant = Color(0xFF3A2B4D),
    onSurfaceVariant = Color(0xFFD8C6EC),
    outline = Color(0xFFA58BC2),
    error = Color(0xFFFFB4A3),
)


private val ExpressiveLightColors = lightColorScheme(
    primary = Color(0xFFB0007A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD8F0),
    onPrimaryContainer = Color(0xFF5B0040),
    secondary = Color(0xFF006B4A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFB7F5D6),
    onSecondaryContainer = Color(0xFF003824),
    tertiary = Color(0xFF8A5A00),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFE2A8),
    onTertiaryContainer = Color(0xFF4A2E00),
    background = Color(0xFFFFF5FB),
    onBackground = Color(0xFF24101F),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF24101F),
    surfaceVariant = Color(0xFFF3E0EE),
    onSurfaceVariant = Color(0xFF5A4356),
    outline = Color(0xFFA58BA0),
    error = Color(0xFFBA1A1A),
)

private val ExpressiveShapesBig = Shapes(
    extraSmall = RoundedCornerShape(topStart = 12.dp, topEnd = 4.dp, bottomEnd = 12.dp, bottomStart = 4.dp),
    small = RoundedCornerShape(topStart = 16.dp, topEnd = 6.dp, bottomEnd = 16.dp, bottomStart = 6.dp),
    medium = RoundedCornerShape(topStart = 24.dp, topEnd = 8.dp, bottomEnd = 24.dp, bottomStart = 8.dp),
    large = RoundedCornerShape(topStart = 32.dp, topEnd = 12.dp, bottomEnd = 32.dp, bottomStart = 12.dp),
    extraLarge = RoundedCornerShape(topStart = 40.dp, topEnd = 16.dp, bottomEnd = 40.dp, bottomStart = 16.dp),
)



/** AMOLED: pure black background/surfaces for OLED screens. Always dark. */
private val AmoledColors = darkColorScheme(
    primary = Color(0xFFFF8A3D),
    onPrimary = Color(0xFF2A1200),
    primaryContainer = Color(0xFF3D1E00),
    onPrimaryContainer = Color(0xFFFFDCC4),
    secondary = Color(0xFFFFB780),
    onSecondary = Color(0xFF2A1200),
    secondaryContainer = Color(0xFF241407),
    onSecondaryContainer = Color(0xFFFFE2CC),
    tertiary = Color(0xFF9BE7C4),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF5EDE6),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFF5EDE6),
    surfaceVariant = Color(0xFF0D0D0D),
    onSurfaceVariant = Color(0xFFCFC4B8),
    outline = Color(0xFF6E5F52),
    error = Color(0xFFFFB4A3),
)

@Composable
fun MiUnlockTheme(
    appearance: AppearanceTheme = AppearanceTheme.M3_EXPRESSIVE,
    dynamicColor: Boolean = false,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    fontSize: FontSize = FontSize.DEFAULT,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    // AMOLED is pure black by definition, so it forces dark regardless
    // of the light/dark mode setting.
    val dark = if (appearance == AppearanceTheme.AMOLED_BLACK) true else when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val baseColors = when (appearance) {
        AppearanceTheme.MI_ORANGE -> if (dark) MiOrangeColors else MiOrangeLightColors
        AppearanceTheme.MATERIAL_YOU ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else if (dark) {
                MaterialYouFallbackDark
            } else {
                MaterialYouFallbackLight
            }
        AppearanceTheme.M3_EXPRESSIVE -> if (dark) ExpressiveColors else ExpressiveLightColors
        AppearanceTheme.AMOLED_BLACK -> AmoledColors
    }
    // Dynamic Color (system wallpaper palette) overrides the theme
    // colors when on; untouched settings keep the original look.
    // Dynamic color never overrides AMOLED black: pure black is the point.
    val colors = if (dynamicColor && appearance != AppearanceTheme.AMOLED_BLACK &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    ) {
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        baseColors
    }
    val accent = if ((appearance == AppearanceTheme.MI_ORANGE ||
            appearance == AppearanceTheme.AMOLED_BLACK) && !dynamicColor
    ) {
        OrangeAccent
    } else {
        colors.primary
    }
    val accentSoft = if (appearance == AppearanceTheme.MI_ORANGE && !dynamicColor && dark) {
        OrangeAccentSoft
    } else {
        colors.primaryContainer
    }
    val view = LocalView.current
    // In previews and dialogs the context is not an Activity; skip window tweaks then.
    val window = (view.context as? Activity)?.window
    if (!view.isInEditMode && window != null) runCatching {
        // Edge-to-edge: content draws behind transparent system bars, so
        // the top band always matches the active theme + dark/light mode
        // instead of showing the dark window background in light mode.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.setBackgroundDrawable(
            android.graphics.drawable.ColorDrawable(colors.background.toArgbCompat()),
        )
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
    CompositionLocalProvider(
        LocalAccent provides accent,
        LocalAccentSoft provides accentSoft,
        LocalAppearance provides appearance,
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = (if (appearance == AppearanceTheme.M3_EXPRESSIVE) {
                ExpressiveTypography
            } else {
                Typography
            }).scaled(
                when (fontSize) {
                    FontSize.SMALL -> 0.88f
                    FontSize.DEFAULT -> 1f
                    FontSize.LARGE -> 1.15f
                },
            ),
            shapes = when (appearance) {
                AppearanceTheme.MATERIAL_YOU -> ExpressiveShapes
                AppearanceTheme.M3_EXPRESSIVE -> ExpressiveShapesBig
                AppearanceTheme.MI_ORANGE -> Shapes()
                AppearanceTheme.AMOLED_BLACK -> Shapes()
            },
            content = content,
        )
    }
}

private fun Color.toArgbCompat(): Int = android.graphics.Color.argb(
    (alpha * 255).toInt(), (red * 255).toInt(), (green * 255).toInt(), (blue * 255).toInt()
)

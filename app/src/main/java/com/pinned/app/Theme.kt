package com.pinned.app

import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

internal val Coral = Color(0xFFFF895F)
internal val Paper = Color(0xFFF7F6F1)
internal val Charcoal = Color(0xFF191918)

private val Day = lightColorScheme(
    primary = Color(0xFFB7380F), onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE4D7), onPrimaryContainer = Color(0xFF922D0C),
    secondary = Color(0xFF196749), onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCF2E6), onSecondaryContainer = Color(0xFF16533E),
    tertiaryContainer = Color(0xFFFFEBC9), onTertiaryContainer = Color(0xFF643B08),
    background = Paper, surface = Paper, surfaceTint = Color.Transparent,
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color.White,
    surfaceContainer = Color(0xFFF2F1EB), surfaceContainerHigh = Color(0xFFEFEDE6),
    surfaceContainerHighest = Color(0xFFE6E5DE), surfaceVariant = Color(0xFFEFEDE6),
    onBackground = Charcoal, onSurface = Charcoal, onSurfaceVariant = Color(0xFF67665F),
    outline = Color(0xFF827F76), outlineVariant = Color(0xFFE5E3DB),
)

private val Night = darkColorScheme(
    primary = Coral, onPrimary = Color(0xFF35180D),
    primaryContainer = Color(0xFF4D2B20), onPrimaryContainer = Color(0xFFFFB194),
    secondary = Color(0xFF91DCBA), onSecondary = Color(0xFF06291A),
    secondaryContainer = Color(0xFF1C3D30), onSecondaryContainer = Color(0xFFA6EDC9),
    tertiaryContainer = Color(0xFF49351B), onTertiaryContainer = Color(0xFFFFDFAF),
    background = Charcoal, surface = Charcoal, surfaceTint = Color.Transparent,
    surfaceContainerLowest = Color(0xFF121211), surfaceContainerLow = Color(0xFF252523),
    surfaceContainer = Color(0xFF2B2B28), surfaceContainerHigh = Color(0xFF333331),
    surfaceContainerHighest = Color(0xFF40403C), surfaceVariant = Color(0xFF393936),
    onBackground = Paper, onSurface = Paper, onSurfaceVariant = Color(0xFFB5B3AA),
    outline = Color(0xFF939188), outlineVariant = Color(0xFF3C3B37),
)

private val Black = Night.copy(
    background = Color.Black, surface = Color.Black, surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF151514), surfaceContainer = Color(0xFF1E1E1D),
    surfaceContainerHigh = Color(0xFF262624), surfaceContainerHighest = Color(0xFF30302E),
    outlineVariant = Color(0xFF2A2A27),
)

private fun heading(size: Int, line: Int, tracking: Float, weight: FontWeight = FontWeight.Bold) =
    TextStyle(fontSize = size.sp, lineHeight = line.sp, letterSpacing = tracking.sp,
        fontWeight = weight, fontFeatureSettings = "tnum")

private val Type = Typography(
    displaySmall = heading(36, 42, -1.3f),
    headlineLarge = heading(32, 38, -1f),
    headlineMedium = heading(28, 34, -0.9f),
    headlineSmall = heading(23, 29, -0.55f, FontWeight.SemiBold),
    titleLarge = heading(20, 26, -0.4f, FontWeight.SemiBold),
    titleMedium = heading(17, 23, -0.2f, FontWeight.SemiBold),
    titleSmall = heading(15, 20, -0.1f, FontWeight.Medium),
    labelSmall = heading(12, 17, 0f, FontWeight.Normal),
    labelMedium = heading(13, 18, 0f, FontWeight.Medium),
)

@Composable
internal fun PinnedTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val scheme = when (mode) {
        ThemeMode.Light -> Day
        ThemeMode.Dark -> Night
        ThemeMode.Amoled -> Black
        ThemeMode.System -> if (isSystemInDarkTheme()) Night else Day
    }
    val activity = LocalContext.current as? ComponentActivity
    DisposableEffect(activity, scheme) {
        val clear = android.graphics.Color.TRANSPARENT
        val bars = if (scheme == Day) SystemBarStyle.light(clear, clear) else SystemBarStyle.dark(clear)
        activity?.enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        onDispose {}
    }
    MaterialTheme(colorScheme = scheme, typography = Type, content = content)
}

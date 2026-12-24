package me.weishu.kernelsu.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Colors
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Shapes
import androidx.compose.material.Typography
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsControllerCompat
import me.weishu.kernelsu.ui.webui.MonetColorsProvider

private val ClassicMd2PrimaryLight = Color(0xFF1976D2)
private val ClassicMd2PrimaryDark = Color(0xFF90CAF9)

@Immutable
data class Md2ExtendedColors(
    val isDark: Boolean,
    val isAmoled: Boolean,
    val appBarColor: Color,
    val onAppBarColor: Color,
    val cardColor: Color,
    val cardBorder: Color,
    val subtleSurface: Color,
    val secondaryText: Color,
    val divider: Color,
    val statusActiveContainer: Color,
    val onStatusActiveContainer: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
)

val LocalMd2ExtendedColors = staticCompositionLocalOf {
    Md2ExtendedColors(
        isDark = false,
        isAmoled = false,
        appBarColor = ClassicMd2PrimaryLight,
        onAppBarColor = Color.White,
        cardColor = Color.White,
        cardBorder = Color(0x1F000000),
        subtleSurface = Color(0xFFF1F3F4),
        secondaryText = Color(0xFF616161),
        divider = Color(0x1F000000),
        statusActiveContainer = Color(0xFFE3F2FD),
        onStatusActiveContainer = Color(0xFF0D47A1),
        warningContainer = Color(0xFFFFF8E1),
        onWarningContainer = Color(0xFF795548),
        errorContainer = Color(0xFFFFEBEE),
        onErrorContainer = Color(0xFFB71C1C),
    )
}

private val Material2Shapes = Shapes(
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(8.dp),
)

private val Material2Typography = Typography(
    defaultFontFamily = FontFamily.Default,
    h5 = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp,
        lineHeight = 32.sp,
    ),
    h6 = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.15.sp,
    ),
    subtitle1 = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp,
    ),
    subtitle2 = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    body1 = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp,
    ),
    body2 = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp,
    ),
    button = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.75.sp,
    ),
    caption = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp,
    ),
    overline = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 16.sp,
        letterSpacing = 1.2.sp,
    ),
)

private fun contrastContentColor(background: Color): Color =
    if (background.luminance() > 0.42f) Color(0xFF121212) else Color.White

private fun buildMaterial2Colors(
    seedColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
): Pair<Colors, Md2ExtendedColors> {
    if (isDark) {
        val primary = if (seedColor == Color.Unspecified) {
            ClassicMd2PrimaryDark
        } else {
            lerp(seedColor, Color.White, 0.35f)
        }
        val primaryVariant = lerp(primary, Color.Black, 0.25f)
        val onPrimary = contrastContentColor(primary)
        val background = if (isAmoled) Color.Black else Color(0xFF121212)
        val surface = if (isAmoled) Color.Black else Color(0xFF1E1E1E)
        val appBarColor = if (isAmoled) Color(0xFF0A0A0A) else Color(0xFF1F1F1F)
        val error = Color(0xFFCF6679)
        val colors = darkColors(
            primary = primary,
            primaryVariant = primaryVariant,
            secondary = primary,
            secondaryVariant = primaryVariant,
            background = background,
            surface = surface,
            error = error,
            onPrimary = onPrimary,
            onSecondary = onPrimary,
            onBackground = Color(0xFFEDEDED),
            onSurface = Color(0xFFEDEDED),
            onError = Color.Black,
        )
        val extended = Md2ExtendedColors(
            isDark = true,
            isAmoled = isAmoled,
            appBarColor = appBarColor,
            onAppBarColor = Color(0xFFEDEDED),
            cardColor = if (isAmoled) Color(0xFF121212) else Color(0xFF1E1E1E),
            cardBorder = if (isAmoled) Color(0x26FFFFFF) else Color(0x14FFFFFF),
            subtleSurface = if (isAmoled) Color(0xFF181818) else Color(0xFF282828),
            secondaryText = Color(0xFFB3B3B3),
            divider = Color(0x26FFFFFF),
            statusActiveContainer = lerp(surface, primary, 0.18f),
            onStatusActiveContainer = Color(0xFFEDEDED),
            warningContainer = Color(0xFF332917),
            onWarningContainer = Color(0xFFFFD54F),
            errorContainer = Color(0xFF3B1B21),
            onErrorContainer = Color(0xFFFFB4AB),
        )
        return colors to extended
    } else {
        val primary = if (seedColor == Color.Unspecified) {
            ClassicMd2PrimaryLight
        } else {
            seedColor
        }
        val primaryVariant = lerp(primary, Color.Black, 0.22f)
        val background = Color(0xFFF2F3F5)
        val surface = Color.White
        val error = Color(0xFFB00020)
        val onPrimary = contrastContentColor(primary)
        val colors = lightColors(
            primary = primary,
            primaryVariant = primaryVariant,
            secondary = primary,
            secondaryVariant = primaryVariant,
            background = background,
            surface = surface,
            error = error,
            onPrimary = onPrimary,
            onSecondary = onPrimary,
            onBackground = Color(0xFF212121),
            onSurface = Color(0xFF212121),
            onError = Color.White,
        )
        val extended = Md2ExtendedColors(
            isDark = false,
            isAmoled = false,
            appBarColor = primary,
            onAppBarColor = onPrimary,
            cardColor = Color.White,
            cardBorder = Color(0x1F000000),
            subtleSurface = Color(0xFFECEFF1),
            secondaryText = Color(0xFF616161),
            divider = Color(0x1F000000),
            statusActiveContainer = lerp(Color.White, primary, 0.12f),
            onStatusActiveContainer = lerp(primary, Color.Black, 0.3f),
            warningContainer = Color(0xFFFFF8E1),
            onWarningContainer = Color(0xFF6D4C00),
            errorContainer = Color(0xFFFDECEA),
            onErrorContainer = Color(0xFFB00020),
        )
        return colors to extended
    }
}

@Composable
private fun Colors.animateAsState(): Colors {
    @Composable
    fun anim(color: Color): Color = animateColorAsState(
        targetValue = color,
        animationSpec = spring(),
        label = "md2_color_anim",
    ).value

    return copy(
        primary = anim(primary),
        primaryVariant = anim(primaryVariant),
        secondary = anim(secondary),
        secondaryVariant = anim(secondaryVariant),
        background = anim(background),
        surface = anim(surface),
        error = anim(error),
        onPrimary = anim(onPrimary),
        onSecondary = anim(onSecondary),
        onBackground = anim(onBackground),
        onSurface = anim(onSurface),
        onError = anim(onError),
    )
}

@Composable
fun Material2KernelSUTheme(
    appSettings: AppSettings,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val systemDarkTheme = isSystemInDarkTheme()
    val darkTheme = appSettings.colorMode.isDark || (appSettings.colorMode.isSystem && systemDarkTheme)
    val amoledMode = appSettings.colorMode.isAmoled
    val dynamicColor = appSettings.keyColor == 0

    val seedColor = if (dynamicColor) Color.Unspecified else Color(appSettings.keyColor)
    val (rawColors, extendedColors) = buildMaterial2Colors(
        seedColor = seedColor,
        isDark = darkTheme,
        isAmoled = amoledMode,
    )
    val animatedColors = rawColors.animateAsState()

    // Keep an M3 ColorScheme synced for WebUI Monet CSS variables and any shared helpers.
    val webUiColorScheme = rememberKernelSUColorScheme(
        seedColor = seedColor,
        isDark = darkTheme,
        isAmoled = amoledMode,
        paletteStyle = appSettings.paletteStyle,
        colorSpec = appSettings.colorSpec,
    )

    val lightStatusBarIcons = if (darkTheme) false else extendedColors.appBarColor.luminance() > 0.5f

    LaunchedEffect(darkTheme, lightStatusBarIcons) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = lightStatusBarIcons
            isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalMd2ExtendedColors provides extendedColors,
    ) {
        MaterialTheme(
            colors = animatedColors,
            typography = Material2Typography,
            shapes = Material2Shapes,
        ) {
            MonetColorsProvider.UpdateCss(webUiColorScheme)
            content()
        }
    }
}

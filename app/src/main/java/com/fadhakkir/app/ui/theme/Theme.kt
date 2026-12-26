package com.fadhakkir.app.ui.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.fadhakkir.app.data.AppThemeMode

object FadhakkirColors {
    val DeepBg = Color(0xFF0A1410)
    val CardDark = Color(0xFF13221C)
    val CardElevated = Color(0xFF182C24)
    val EmeraldBorder = Color(0xFF2B5947)
    val EmeraldHighlight = Color(0xFF214E3E)
    val HeroGradStart = Color(0xFF1E5743)
    val HeroGradMid = Color(0xFF143E30)
    val HeroGradEnd = Color(0xFF23404B)
    val GoldAccent = Color(0xFFE4CF8E)
    val SageText = Color(0xFF94AEA3)
    val MintIcon = Color(0xFF7FD1AE)
    val PureWhite = Color(0xFFF4F7F5)

    val LightBg = Color(0xFFF3F7F4)
    val LightCard = Color(0xFFFFFFFF)
    val LightCardElevated = Color(0xFFE7F0EB)
    val LightPrimary = Color(0xFF16523E)
    val LightText = Color(0xFF0F241C)
    val LightMuted = Color(0xFF4F6B60)
}

data class FadhakkirFonts(
    val uiFamily: FontFamily,
    val uthmanicFamily: FontFamily
)

val LocalFadhakkirFonts = staticCompositionLocalOf {
    FadhakkirFonts(FontFamily.SansSerif, FontFamily.Serif)
}

private fun loadFontsSafe(context: Context): FadhakkirFonts {
    val assets = context.assets
    val available = runCatching { assets.list("fonts")?.toSet() ?: emptySet() }.getOrDefault(emptySet())

    val uthmanic = if ("uthmanic_hafs.ttf" in available) {
        runCatching { FontFamily(Font("fonts/uthmanic_hafs.ttf", assets)) }.getOrDefault(FontFamily.Serif)
    } else {
        FontFamily.Serif
    }

    val ui = if ("cairo_regular.ttf" in available && "cairo_bold.ttf" in available) {
        runCatching {
            FontFamily(
                Font("fonts/cairo_regular.ttf", assets, FontWeight.Normal),
                Font("fonts/cairo_regular.ttf", assets, FontWeight.Medium),
                Font("fonts/cairo_bold.ttf", assets, FontWeight.SemiBold),
                Font("fonts/cairo_bold.ttf", assets, FontWeight.Bold)
            )
        }.getOrDefault(FontFamily.SansSerif)
    } else {
        FontFamily.SansSerif
    }

    return FadhakkirFonts(uiFamily = ui, uthmanicFamily = uthmanic)
}

private val DarkColors = darkColorScheme(
    primary = FadhakkirColors.MintIcon,
    onPrimary = FadhakkirColors.DeepBg,
    secondary = FadhakkirColors.GoldAccent,
    onSecondary = FadhakkirColors.DeepBg,
    background = FadhakkirColors.DeepBg,
    onBackground = FadhakkirColors.PureWhite,
    surface = FadhakkirColors.CardDark,
    onSurface = FadhakkirColors.PureWhite,
    surfaceVariant = FadhakkirColors.CardElevated,
    onSurfaceVariant = FadhakkirColors.SageText,
    outline = FadhakkirColors.EmeraldBorder
)

private val LightColors = lightColorScheme(
    primary = FadhakkirColors.LightPrimary,
    onPrimary = Color.White,
    secondary = Color(0xFF9A7B2C),
    onSecondary = Color.White,
    background = FadhakkirColors.LightBg,
    onBackground = FadhakkirColors.LightText,
    surface = FadhakkirColors.LightCard,
    onSurface = FadhakkirColors.LightText,
    surfaceVariant = FadhakkirColors.LightCardElevated,
    onSurfaceVariant = FadhakkirColors.LightMuted,
    outline = Color(0xFFC2D7CD)
)

@Composable
fun FadhakkirTheme(
    themeMode: AppThemeMode,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val context = LocalContext.current
    val fonts = remember(context) { loadFontsSafe(context) }

    val typography = remember(fonts) {
        val f = fonts.uiFamily
        Typography(
            headlineLarge = TextStyle(fontFamily = f, fontWeight = FontWeight.Bold, fontSize = 28.sp),
            headlineMedium = TextStyle(fontFamily = f, fontWeight = FontWeight.Bold, fontSize = 24.sp),
            headlineSmall = TextStyle(fontFamily = f, fontWeight = FontWeight.Bold, fontSize = 20.sp),
            titleLarge = TextStyle(fontFamily = f, fontWeight = FontWeight.Bold, fontSize = 18.sp),
            titleMedium = TextStyle(fontFamily = f, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
            titleSmall = TextStyle(fontFamily = f, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
            bodyLarge = TextStyle(fontFamily = f, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 24.sp),
            bodyMedium = TextStyle(fontFamily = f, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 20.sp),
            bodySmall = TextStyle(fontFamily = f, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp),
            labelLarge = TextStyle(fontFamily = f, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
            labelMedium = TextStyle(fontFamily = f, fontWeight = FontWeight.Medium, fontSize = 12.sp),
            labelSmall = TextStyle(fontFamily = f, fontWeight = FontWeight.Medium, fontSize = 11.sp)
        )
    }

    CompositionLocalProvider(LocalFadhakkirFonts provides fonts) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = typography,
            content = content
        )
    }
}

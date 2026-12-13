/**
 * Vertx Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.vertx.music.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.vertx.music.R

@OptIn(ExperimentalTextApi::class)
val GoogleSansFontFamily: FontFamily by lazy {
    runCatching {
        FontFamily(
            Font(
                resId = R.font.google_sans_flex,
                weight = FontWeight.Normal,
                variationSettings = FontVariation.Settings(
                    FontVariation.weight(400),
                    FontVariation.width(100f),
                    FontVariation.Setting("ROND", 100f)
                )
            ),
            Font(
                resId = R.font.google_sans_flex,
                weight = FontWeight.Medium,
                variationSettings = FontVariation.Settings(
                    FontVariation.weight(500),
                    FontVariation.width(100f),
                    FontVariation.Setting("ROND", 100f)
                )
            ),
            Font(
                resId = R.font.google_sans_flex,
                weight = FontWeight.Bold,
                variationSettings = FontVariation.Settings(
                    FontVariation.weight(700),
                    FontVariation.width(100f),
                    FontVariation.Setting("ROND", 100f)
                )
            )
        )
    }.getOrDefault(FontFamily.Default)
}

@OptIn(ExperimentalTextApi::class)
val SansFlexFontFamily: FontFamily by lazy {
    runCatching {
        FontFamily(
            Font(
                resId = R.font.sans_flex,
                weight = FontWeight.Normal,
                variationSettings = FontVariation.Settings(
                    FontVariation.weight(400),
                    FontVariation.width(100f),
                    FontVariation.Setting("ROND", 100f)
                )
            ),
            Font(
                resId = R.font.sans_flex,
                weight = FontWeight.Medium,
                variationSettings = FontVariation.Settings(
                    FontVariation.weight(500),
                    FontVariation.width(100f),
                    FontVariation.Setting("ROND", 100f)
                )
            ),
            Font(
                resId = R.font.sans_flex,
                weight = FontWeight.Bold,
                variationSettings = FontVariation.Settings(
                    FontVariation.weight(700),
                    FontVariation.width(100f),
                    FontVariation.Setting("ROND", 100f)
                )
            )
        )
    }.getOrDefault(FontFamily.Default)
}

val OutfitFontFamily: FontFamily by lazy {
    runCatching {
        FontFamily(
            Font(resId = R.font.outfit, weight = FontWeight.Normal),
            Font(resId = R.font.outfit, weight = FontWeight.Medium),
            Font(resId = R.font.outfit, weight = FontWeight.Bold)
        )
    }.getOrDefault(FontFamily.Default)
}

val PlusJakartaSansFontFamily: FontFamily by lazy {
    runCatching {
        FontFamily(
            Font(resId = R.font.plus_jakarta_sans, weight = FontWeight.Normal),
            Font(resId = R.font.plus_jakarta_sans, weight = FontWeight.Medium),
            Font(resId = R.font.plus_jakarta_sans, weight = FontWeight.Bold)
        )
    }.getOrDefault(FontFamily.Default)
}

val ChillaxLightFontFamily: FontFamily by lazy {
    runCatching {
        FontFamily(
            Font(resId = R.font.chillax_light, weight = FontWeight.Light),
            Font(resId = R.font.chillax_extralight, weight = FontWeight.ExtraLight)
        )
    }.getOrDefault(FontFamily.Default)
}

val ChillaxBoldFontFamily: FontFamily by lazy {
    runCatching {
        FontFamily(
            Font(resId = R.font.chillax_bold, weight = FontWeight.Bold),
            Font(resId = R.font.chillax_semibold, weight = FontWeight.SemiBold)
        )
    }.getOrDefault(FontFamily.Default)
}

val BbhBartleFontFamily: FontFamily by lazy {
    runCatching {
        FontFamily(Font(resId = R.font.bbh_bartle, weight = FontWeight.Normal))
    }.getOrDefault(FontFamily.Default)
}

val MonospaceFontFamily: FontFamily = FontFamily.Monospace
val SerifFontFamily: FontFamily = FontFamily.Serif
val CursiveFontFamily: FontFamily = FontFamily.Cursive
val SansSerifFontFamily: FontFamily = FontFamily.SansSerif

/**
 * Shared text metrics for every typography role.
 * Disables legacy Android font padding and centres line-height distribution.
 */
@OptIn(ExperimentalTextApi::class)
private val AppPlatformStyle = PlatformTextStyle(includeFontPadding = false)

@OptIn(ExperimentalTextApi::class)
private val AppLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

@OptIn(ExperimentalTextApi::class)
private fun appTextStyle(
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    letterSpacing: TextUnit
): TextStyle = TextStyle(
    fontFamily = fontFamily,
    fontWeight = fontWeight,
    fontSize = fontSize,
    lineHeight = lineHeight,
    letterSpacing = letterSpacing,
    platformStyle = AppPlatformStyle,
    lineHeightStyle = AppLineHeightStyle
)

/**
 * VertX typography scale. Keeps Material 3 sizes and line heights while
 * refining weight and tracking for a tighter, more balanced appearance.
 * Pass the selected/custom font family to apply it across all text roles.
 */
@OptIn(ExperimentalTextApi::class)
fun AppTypography(fontFamily: FontFamily = FontFamily.Default): Typography {
    return runCatching {
        Typography(
            displayLarge = appTextStyle(fontFamily, FontWeight.SemiBold, 57.sp, 64.sp, (-1.2).sp),
            displayMedium = appTextStyle(fontFamily, FontWeight.SemiBold, 45.sp, 52.sp, (-0.9).sp),
            displaySmall = appTextStyle(fontFamily, FontWeight.SemiBold, 36.sp, 44.sp, (-0.6).sp),
            headlineLarge = appTextStyle(fontFamily, FontWeight.SemiBold, 32.sp, 40.sp, (-0.5).sp),
            headlineMedium = appTextStyle(fontFamily, FontWeight.SemiBold, 28.sp, 36.sp, (-0.4).sp),
            headlineSmall = appTextStyle(fontFamily, FontWeight.SemiBold, 24.sp, 32.sp, (-0.3).sp),
            titleLarge = appTextStyle(fontFamily, FontWeight.SemiBold, 22.sp, 28.sp, (-0.25).sp),
            titleMedium = appTextStyle(fontFamily, FontWeight.SemiBold, 16.sp, 24.sp, (-0.1).sp),
            titleSmall = appTextStyle(fontFamily, FontWeight.Medium, 14.sp, 20.sp, 0.sp),
            bodyLarge = appTextStyle(fontFamily, FontWeight.Normal, 16.sp, 24.sp, 0.sp),
            bodyMedium = appTextStyle(fontFamily, FontWeight.Normal, 14.sp, 20.sp, 0.1.sp),
            bodySmall = appTextStyle(fontFamily, FontWeight.Normal, 12.sp, 16.sp, 0.2.sp),
            labelLarge = appTextStyle(fontFamily, FontWeight.Medium, 14.sp, 20.sp, 0.1.sp),
            labelMedium = appTextStyle(fontFamily, FontWeight.Medium, 12.sp, 16.sp, 0.4.sp),
            labelSmall = appTextStyle(fontFamily, FontWeight.Medium, 11.sp, 16.sp, 0.45.sp)
        )
    }.getOrElse {
        Typography()
    }
}

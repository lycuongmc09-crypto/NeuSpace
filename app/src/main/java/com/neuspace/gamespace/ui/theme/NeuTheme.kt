package com.neuspace.gamespace.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object NeuColors {
    val Background = Color(0xFFE8EAF0)
    val Surface = Color(0xFFE8EAF0)
    val SurfaceHighlight = Color(0xFFFFFFFF)
    val SurfaceShadow = Color(0xFFC9CDDD)
    val TextPrimary = Color(0xFF2B2F3A)
    val OnSurface = Color(0xFF2B2F3A)
    val Accent = Color(0xFF5B8CFF)
    val Ok = Color(0xFF2E9E5B)
    val NotOk = Color(0xFFD64545)
}

private val NeuLightColors = lightColorScheme(
    primary = NeuColors.Accent,
    onPrimary = Color(0xFFFFFFFF),
    secondary = NeuColors.Accent,
    onSecondary = Color(0xFFFFFFFF),
    tertiary = NeuColors.Accent,
    onTertiary = Color(0xFFFFFFFF),
    background = NeuColors.Background,
    onBackground = NeuColors.TextPrimary,
    surface = NeuColors.Background,
    onSurface = NeuColors.TextPrimary,
    surfaceVariant = NeuColors.SurfaceShadow,
    onSurfaceVariant = NeuColors.TextPrimary,
    outline = NeuColors.SurfaceShadow,
    outlineVariant = NeuColors.SurfaceHighlight,
    error = NeuColors.NotOk,
    onError = Color(0xFFFFFFFF)
)

private val NeuTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun NeuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NeuLightColors,
        typography = NeuTypography,
        content = content
    )
}

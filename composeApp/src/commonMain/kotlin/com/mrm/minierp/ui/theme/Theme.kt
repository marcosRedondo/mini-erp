package com.mrm.minierp.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object ErpColors {
    val Primary = Color(0xFF1B4965)
    val OnPrimary = Color(0xFFFFFFFF)
    val PrimaryContainer = Color(0xFFD9ECFA)
    val OnPrimaryContainer = Color(0xFF092335)

    val Secondary = Color(0xFF0F766E)
    val OnSecondary = Color(0xFFFFFFFF)
    val SecondaryContainer = Color(0xFFCCFBF1)
    val OnSecondaryContainer = Color(0xFF063834)

    val Tertiary = Color(0xFFD97706)
    val OnTertiary = Color(0xFFFFFFFF)
    val TertiaryContainer = Color(0xFFFEF3C7)
    val OnTertiaryContainer = Color(0xFF451A03)

    val Background = Color(0xFFF3F6FA)
    val OnBackground = Color(0xFF0F172A)

    val Surface = Color(0xFFFFFFFF)
    val OnSurface = Color(0xFF0F172A)
    val SurfaceVariant = Color(0xFFE9EFF6)
    val OnSurfaceVariant = Color(0xFF475569)

    val Outline = Color(0xFF94A3B8)
    val OutlineVariant = Color(0xFFD5DFEA)

    val Error = Color(0xFFDC2626)
    val OnError = Color(0xFFFFFFFF)
    val ErrorContainer = Color(0xFFFEE2E2)
    val OnErrorContainer = Color(0xFF7F1D1D)

    // Colores semánticos adicionales para estados e indicadores
    val Success = Color(0xFF15803D)
    val SuccessContainer = Color(0xFFDCFCE7)
    val OnSuccessContainer = Color(0xFF052E16)

    val Info = Color(0xFF0369A1)
    val InfoContainer = Color(0xFFE0F2FE)
    val OnInfoContainer = Color(0xFF0C4A6E)

    val VipGold = Color(0xFFD97706)
    val VipContainer = Color(0xFFFEF3C7)
    val OnVipContainer = Color(0xFF78350F)

    // Acentos por módulo para Dashboard
    val ClientsAccent = Color(0xFF2563EB)
    val ClientsAccentContainer = Color(0xFFDBEAFE)
    val QuotesAccent = Color(0xFF0F766E)
    val QuotesAccentContainer = Color(0xFFCCFBF1)
    val InvoicesAccent = Color(0xFF7C3AED)
    val InvoicesAccentContainer = Color(0xFFEDE9FE)
    val DeliveryAccent = Color(0xFFD97706)
    val DeliveryAccentContainer = Color(0xFFFEF3C7)
    val SettingsAccent = Color(0xFF475569)
    val SettingsAccentContainer = Color(0xFFE2E8F0)
}

private val LightColorScheme = lightColorScheme(
    primary = ErpColors.Primary,
    onPrimary = ErpColors.OnPrimary,
    primaryContainer = ErpColors.PrimaryContainer,
    onPrimaryContainer = ErpColors.OnPrimaryContainer,
    secondary = ErpColors.Secondary,
    onSecondary = ErpColors.OnSecondary,
    secondaryContainer = ErpColors.SecondaryContainer,
    onSecondaryContainer = ErpColors.OnSecondaryContainer,
    tertiary = ErpColors.Tertiary,
    onTertiary = ErpColors.OnTertiary,
    tertiaryContainer = ErpColors.TertiaryContainer,
    onTertiaryContainer = ErpColors.OnTertiaryContainer,
    background = ErpColors.Background,
    onBackground = ErpColors.OnBackground,
    surface = ErpColors.Surface,
    onSurface = ErpColors.OnSurface,
    surfaceVariant = ErpColors.SurfaceVariant,
    onSurfaceVariant = ErpColors.OnSurfaceVariant,
    outline = ErpColors.Outline,
    outlineVariant = ErpColors.OutlineVariant,
    error = ErpColors.Error,
    onError = ErpColors.OnError,
    errorContainer = ErpColors.ErrorContainer,
    onErrorContainer = ErpColors.OnErrorContainer
)

private val ErpShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

private val ErpTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun MiniErpTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        shapes = ErpShapes,
        typography = ErpTypography,
        content = content
    )
}

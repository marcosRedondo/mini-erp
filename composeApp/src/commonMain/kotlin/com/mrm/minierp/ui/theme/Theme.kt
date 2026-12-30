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
    // Paleta de marca basada en el logo (Grafito + Ámbar cobre)
    // Regla 60-30-10 con contraste WCAG AA/AAA
    val Primary = Color(0xFF2B303A)           // Grafito principal (13.5:1 con blanco)
    val OnPrimary = Color(0xFFFFFFFF)
    val PrimaryContainer = Color(0xFFEAECEF)
    val OnPrimaryContainer = Color(0xFF1F242D)

    val Secondary = Color(0xFFB85D19)         // Ámbar cobre de marca (4.8:1 con blanco)
    val OnSecondary = Color(0xFFFFFFFF)
    val SecondaryContainer = Color(0xFFFCEEE2)
    val OnSecondaryContainer = Color(0xFF6B3106)

    val Tertiary = Color(0xFF8F6424)          // Bronce cálido
    val OnTertiary = Color(0xFFFFFFFF)
    val TertiaryContainer = Color(0xFFF6EFE3)
    val OnTertiaryContainer = Color(0xFF4A3210)

    // Fondos neutros cálidos (60%) — descanso visual para trabajo prolongado
    val Background = Color(0xFFF7F5F1)
    val OnBackground = Color(0xFF1F242D)

    val Surface = Color(0xFFFFFFFF)
    val OnSurface = Color(0xFF1F242D)
    val SurfaceVariant = Color(0xFFF1EEE8)
    val OnSurfaceVariant = Color(0xFF555D6B)

    val Outline = Color(0xFF9EA3AC)
    val OutlineVariant = Color(0xFFE2DDD4)

    val Error = Color(0xFFC23B2B)
    val OnError = Color(0xFFFFFFFF)
    val ErrorContainer = Color(0xFFFDECE9)
    val OnErrorContainer = Color(0xFF7A1C12)

    // Colores semánticos para estados e indicadores
    val Success = Color(0xFF2D6A5A)
    val SuccessContainer = Color(0xFFE6F1ED)
    val OnSuccessContainer = Color(0xFF143D32)

    val Info = Color(0xFF365A7D)
    val InfoContainer = Color(0xFFE9F0F6)
    val OnInfoContainer = Color(0xFF1D354D)

    val VipGold = Color(0xFFB85D19)
    val VipContainer = Color(0xFFFCEEE2)
    val OnVipContainer = Color(0xFF6B3106)

    // Acentos por módulo armonizados con grafito + ámbar (sin estridencias)
    val ClientsAccent = Color(0xFF365A7D)
    val ClientsAccentContainer = Color(0xFFE9F0F6)
    val QuotesAccent = Color(0xFF2D6A5A)
    val QuotesAccentContainer = Color(0xFFE6F1ED)
    val InvoicesAccent = Color(0xFFB85D19)
    val InvoicesAccentContainer = Color(0xFFFCEEE2)
    val DeliveryAccent = Color(0xFF8F6424)
    val DeliveryAccentContainer = Color(0xFFF6EFE3)
    val SettingsAccent = Color(0xFF4A515E)
    val SettingsAccentContainer = Color(0xFFECEDF0)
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

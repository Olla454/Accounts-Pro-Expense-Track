package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class FintechExtendedColors(
    val positive: Color,
    val negative: Color,
    val savings: Color,
    val sent: Color,
    val added: Color,
    val lost: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val surfaceVariant: Color
)

val LocalFintechExtendedColors: ProvidableCompositionLocal<FintechExtendedColors> =
    staticCompositionLocalOf {
        FintechExtendedColors(
            positive = Color.Unspecified,
            negative = Color.Unspecified,
            savings = Color.Unspecified,
            sent = Color.Unspecified,
            added = Color.Unspecified,
            lost = Color.Unspecified,
            textPrimary = Color.Unspecified,
            textSecondary = Color.Unspecified,
            textMuted = Color.Unspecified,
            surfaceVariant = Color.Unspecified
        )
    }

@Immutable
data class FintechSpacing(
    val xxs: Dp = 4.dp,
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 24.dp,
    val xl: Dp = 32.dp,
    val xxl: Dp = 48.dp
)

val LocalFintechSpacing = staticCompositionLocalOf { FintechSpacing() }

val lightFintechExtendedColors = FintechExtendedColors(
    positive = PositiveLight,
    negative = NegativeLight,
    savings = SavingsLight,
    sent = SentLight,
    added = AddedLight,
    lost = LostLight,
    textPrimary = TextPrimaryLight,
    textSecondary = TextSecondaryLight,
    textMuted = TextMutedLight,
    surfaceVariant = SurfaceVariantLight
)

val darkFintechExtendedColors = FintechExtendedColors(
    positive = PositiveDark,
    negative = NegativeDark,
    savings = SavingsDark,
    sent = SentDark,
    added = AddedDark,
    lost = LostDark,
    textPrimary = TextPrimaryDark,
    textSecondary = TextSecondaryDark,
    textMuted = TextMutedDark,
    surfaceVariant = SurfaceVariantDark
)

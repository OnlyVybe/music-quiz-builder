package com.onlyvybe.musicquiz.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Immutable
data class QuizPalette(
    val isDark: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val card: Color,
    val cardElevated: Color,
    val cardBorder: Color,
    val accentStart: Color,
    val accentEnd: Color,
    val amberStart: Color,
    val amberEnd: Color,
    val emeraldStart: Color,
    val emeraldEnd: Color,
    val dangerStart: Color,
    val dangerEnd: Color,
    val silver: Color,
    val bronze: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val pillBackground: Color,
    val onAmber: Color,
    val onAccent: Color
) {
    val backgroundBrush: Brush
        get() = Brush.verticalGradient(listOf(bgTop, bgBottom))

    val accentBrush: Brush
        get() = Brush.linearGradient(listOf(accentStart, accentEnd))

    val amberBrush: Brush
        get() = Brush.linearGradient(listOf(amberStart, amberEnd))

    val emeraldBrush: Brush
        get() = Brush.linearGradient(listOf(emeraldStart, emeraldEnd))

    val dangerBrush: Brush
        get() = Brush.linearGradient(listOf(dangerStart, dangerEnd))
}

val DarkQuizPalette = QuizPalette(
    isDark = true,
    bgTop = Color(0xFF0B1020),
    bgBottom = Color(0xFF111827),
    card = Color(0xFF1B2338),
    cardElevated = Color(0xFF222C45),
    cardBorder = Color(0x386366F1), // 22% indigo
    accentStart = Color(0xFF6366F1),
    accentEnd = Color(0xFF4F46E5),
    amberStart = Color(0xFFFBBF24),
    amberEnd = Color(0xFFF59E0B),
    emeraldStart = Color(0xFF10B981),
    emeraldEnd = Color(0xFF059669),
    dangerStart = Color(0xFFEF4444),
    dangerEnd = Color(0xFFDC2626),
    silver = Color(0xFFCBD5E1),
    bronze = Color(0xFFD97706),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFFCBD5E1),
    pillBackground = Color(0xFF222C45),
    onAmber = Color(0xFF1A1205),
    onAccent = Color(0xFFFFFFFF)
)

val LightQuizPalette = QuizPalette(
    isDark = false,
    bgTop = Color(0xFFF8FAFC),
    bgBottom = Color(0xFFEEF2FF),
    card = Color(0xFFFFFFFF),
    cardElevated = Color(0xFFFFFFFF),
    cardBorder = Color(0xFFE2E8F0),
    accentStart = Color(0xFF6366F1),
    accentEnd = Color(0xFF4F46E5),
    amberStart = Color(0xFFFBBF24),
    amberEnd = Color(0xFFF59E0B),
    emeraldStart = Color(0xFF10B981),
    emeraldEnd = Color(0xFF059669),
    dangerStart = Color(0xFFEF4444),
    dangerEnd = Color(0xFFDC2626),
    silver = Color(0xFF64748B),
    bronze = Color(0xFFB45309),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    pillBackground = Color(0xFFFFFFFF),
    onAmber = Color(0xFF1A1205),
    onAccent = Color(0xFFFFFFFF)
)

val LocalQuizPalette = staticCompositionLocalOf { DarkQuizPalette }

@Composable
fun MusicQuizTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkQuizPalette else LightQuizPalette
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.accentStart,
            onPrimary = palette.onAccent,
            secondary = palette.emeraldStart,
            background = palette.bgTop,
            surface = palette.card,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary
        )
    } else {
        lightColorScheme(
            primary = palette.accentStart,
            onPrimary = palette.onAccent,
            secondary = palette.emeraldStart,
            background = palette.bgTop,
            surface = palette.card,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary
        )
    }

    CompositionLocalProvider(LocalQuizPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}

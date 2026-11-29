// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.mathmeup.app.R

/** Theme tokens; names match the spec's dark mode palette table. */
@Immutable
data class MathColors(
    val bg: Color,
    val blob1: Color,
    val blob2: Color,
    val blob3: Color,
    val surface: Color,
    val line: Color,
    val text: Color,
    val muted: Color,
    val rightText: Color,
    val wrongText: Color,
    val gapBg: Color,
    val gapLine: Color,
    val optCurrent: Color,
    val optLocked: Color,
    val handle: Color,
    val scrim: Color,
    val isDark: Boolean,
)

val LightColors = MathColors(
    bg = Color(0xFFFFF1E6), blob1 = Color(0xFFE3DAFB), blob2 = Color(0xFFCDEFE3), blob3 = Color(0xFFFFF3B8),
    surface = Color(0xFFFFFFFF), line = Color(0xFF3B3355), text = Color(0xFF3B3355), muted = Color(0xFF5A5170),
    rightText = Color(0xFF1D6B3D), wrongText = Color(0xFFA12B2B), gapBg = Color(0xFFFFF8EF), gapLine = Color(0xFF3B3355),
    optCurrent = Color(0xFFD6ECFF), optLocked = Color(0xFFF3EEE8), handle = Color(0xFFCFC8DA),
    scrim = Color(0xFF3B3355).copy(alpha = 0.4f), isDark = false,
)

val DarkColors = MathColors(
    bg = Color(0xFF1B1829), blob1 = Color(0xFF2E2748), blob2 = Color(0xFF1F3833), blob3 = Color(0xFF3A3422),
    surface = Color(0xFF2C2742), line = Color(0xFF0D0B16), text = Color(0xFFF3EEFF), muted = Color(0xFFBDB4D3),
    rightText = Color(0xFF8FE3AE), wrongText = Color(0xFFFF9C9C), gapBg = Color(0xFF1B1829), gapLine = Color(0xFFBDB4D3),
    optCurrent = Color(0xFF33476B), optLocked = Color(0xFF221E33), handle = Color(0xFF5A5275),
    scrim = Color.Black.copy(alpha = 0.55f), isDark = true,
)

/** The same in both themes; everything drawn on these uses [Ink] text. */
object Pastel {
    val Mint = Color(0xFFCDEFE3)
    val Lavender = Color(0xFFE3DAFB)
    val Butter = Color(0xFFFFF3B8)
    val Sky = Color(0xFFD6ECFF)
    val Pink = Color(0xFFFFD9E4)
    val RightFill = Color(0xFFBFF0CF)
    val RightLine = Color(0xFF1D6B3D)
    val WrongFill = Color(0xFFFFD0D0)
    val WrongLine = Color(0xFFA12B2B)
    val RightBadge = Color(0xFF23804A)
    val WrongBadge = Color(0xFFC53535)
    val Ink = Color(0xFF3B3355)
    val Keys = listOf(Mint, Lavender, Butter, Sky, Pink)
}

val Fredoka = FontFamily(
    Font(R.font.fredoka_regular, FontWeight.Normal),
    Font(R.font.fredoka_medium, FontWeight.Medium),
    Font(R.font.fredoka_semibold, FontWeight.SemiBold),
    Font(R.font.fredoka_bold, FontWeight.Bold),
)

val LocalMathColors = staticCompositionLocalOf { LightColors }

@Composable
fun MathMeUpTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val c = if (dark) DarkColors else LightColors
    val scheme = if (dark) {
        darkColorScheme(background = c.bg, surface = c.surface, onSurface = c.text, scrim = c.scrim)
    } else {
        lightColorScheme(background = c.bg, surface = c.surface, onSurface = c.text, scrim = c.scrim)
    }
    CompositionLocalProvider(LocalMathColors provides c) {
        MaterialTheme(colorScheme = scheme) {
            ProvideTextStyle(TextStyle(fontFamily = Fredoka, color = c.text), content)
        }
    }
}

/** The cartoon look: fill, outline and a solid drop shadow below. */
fun Modifier.cartoon(
    fill: Color,
    line: Color,
    radius: Dp,
    shadow: Dp = 4.dp,
    border: Dp = 3.dp,
    dashed: Boolean = false,
): Modifier = padding(bottom = shadow).drawBehind {
    val r = CornerRadius(radius.toPx())
    val bw = border.toPx()
    if (shadow > 0.dp) drawRoundRect(line, topLeft = Offset(0f, shadow.toPx()), size = size, cornerRadius = r)
    drawRoundRect(fill, size = size, cornerRadius = r)
    val effect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(9.dp.toPx(), 6.dp.toPx())) else null
    drawRoundRect(
        line,
        topLeft = Offset(bw / 2, bw / 2),
        size = Size(size.width - bw, size.height - bw),
        cornerRadius = CornerRadius(r.x - bw / 2),
        style = Stroke(width = bw, pathEffect = effect),
    )
}

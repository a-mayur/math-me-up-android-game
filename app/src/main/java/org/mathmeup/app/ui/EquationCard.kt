// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mathmeup.app.R
import org.mathmeup.app.engine.Op
import org.mathmeup.app.game.GameState

private const val EQUATION_SP = 50f
private const val GAP_WIDTH_EM = 1.04f
private const val GAP_HEIGHT_EM = 1.4f
private const val GROUP_SPACING_DP = 10f
private const val DIGIT_SPACING_DP = 3f

/** Leaves room for font side bearings the measurement misses, so digits never wrap. */
private const val FIT_MARGIN = 0.94f

@Composable
/** [dense]: short screens drop the "Fill the gap" label and tighten the padding. */
fun EquationCard(state: GameState, modifier: Modifier = Modifier, dense: Boolean = false) {
    val c = LocalMathColors.current
    Column(
        modifier
            .fillMaxWidth()
            .cartoon(c.surface, c.line, radius = 28.dp, shadow = 6.dp)
            .padding(start = 12.dp, end = 12.dp, top = if (dense) 16.dp else 28.dp, bottom = if (dense) 10.dp else 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (dense) 8.dp else 18.dp),
    ) {
        if (!dense) Text(stringResource(R.string.fill_the_gap), color = c.muted, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Equation(state)
        Feedback(state)
    }
}

@Composable
private fun Equation(state: GameState) {
    val c = LocalMathColors.current
    val groups = equationGroups(state.current)
    val spoken = spokenEquation(groups, state.picked)
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = spoken }, contentAlignment = Alignment.Center) {
        // Shrink the font only when the equation would not fit (small phones, big system font size).
        val base = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.Bold, fontSize = EQUATION_SP.sp)
        val needed = with(density) {
            val emPx = EQUATION_SP.sp.toPx()
            groups.sumOf { g ->
                g.sumOf { t ->
                    (if (t is Token.Text) measurer.measure(t.s, base).size.width.toFloat() else emPx * GAP_WIDTH_EM).toDouble()
                } + DIGIT_SPACING_DP.dp.toPx() * (g.size - 1)
            }.toFloat() + GROUP_SPACING_DP.dp.toPx() * (groups.size - 1)
        }
        val scale = with(density) { (maxWidth.toPx() * FIT_MARGIN / needed).coerceAtMost(1f) }
        val fontSize = (EQUATION_SP * scale).sp
        val gapW = with(density) { (EQUATION_SP.sp.toPx() * GAP_WIDTH_EM * scale).toDp() }
        val gapH = with(density) { (EQUATION_SP.sp.toPx() * GAP_HEIGHT_EM * scale).toDp() }
        Row(horizontalArrangement = Arrangement.spacedBy((GROUP_SPACING_DP * scale).dp), verticalAlignment = Alignment.CenterVertically) {
            groups.forEach { g ->
                Row(horizontalArrangement = Arrangement.spacedBy((DIGIT_SPACING_DP * scale).dp), verticalAlignment = Alignment.CenterVertically) {
                    g.forEach { t ->
                        when (t) {
                            is Token.Text -> Text(t.s, style = base.copy(fontSize = fontSize, color = c.text), softWrap = false, maxLines = 1)
                            Token.Gap -> GapBox(state, gapW, gapH, fontSize)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GapBox(state: GameState, w: Dp, h: Dp, fontSize: TextUnit) {
    val c = LocalMathColors.current
    val (fill, line, text) = when (state.isRight) {
        null -> Triple(c.gapBg, c.gapLine, c.text)
        true -> Triple(Pastel.RightFill, Pastel.RightLine, Pastel.RightLine)
        false -> Triple(Pastel.WrongFill, Pastel.WrongLine, Pastel.WrongLine)
    }
    // Pops when a digit lands in the gap (180 ms).
    val pop = remember { Animatable(1f) }
    LaunchedEffect(state.picked) {
        if (state.picked != null) {
            pop.snapTo(0.8f)
            pop.animateTo(1f, tween(180))
        }
    }
    Box(
        Modifier
            .size(w, h)
            .graphicsLayer { scaleX = pop.value; scaleY = pop.value }
            .cartoon(fill, line, radius = 14.dp, shadow = 0.dp, dashed = state.picked == null),
        contentAlignment = Alignment.Center,
    ) {
        Text(state.picked?.toString() ?: "", fontFamily = Fredoka, fontWeight = FontWeight.Bold, fontSize = fontSize, color = text)
    }
}

@Composable
private fun Feedback(state: GameState) {
    val c = LocalMathColors.current
    val answer = state.current.answer
    val said = when (state.isRight) {
        null -> stringResource(R.string.tap_a_number)
        true -> stringResource(R.string.said_correct)
        false -> stringResource(R.string.said_wrong, answer)
    }
    Row(
        Modifier.height(44.dp).clearAndSetSemantics {
            contentDescription = said
            liveRegion = LiveRegionMode.Polite
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        when (state.isRight) {
            null -> Text(stringResource(R.string.tap_a_number), color = c.muted, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            true -> {
                Badge(Pastel.RightBadge, R.drawable.ic_check)
                Text(stringResource(R.string.nice_one), color = c.rightText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            }
            false -> {
                Badge(Pastel.WrongBadge, R.drawable.ic_cross)
                Text(stringResource(R.string.oops_it_was, answer), color = c.wrongText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun Badge(color: Color, icon: Int) {
    val c = LocalMathColors.current
    Box(Modifier.size(40.dp).cartoon(color, c.line, radius = 20.dp, shadow = 0.dp), contentAlignment = Alignment.Center) {
        Image(painterResource(icon), contentDescription = null, modifier = Modifier.size(22.dp))
    }
}

/** What TalkBack reads for the equation, e.g. "9 minus blank equals 3". */
@Composable
private fun spokenEquation(groups: List<List<Token>>, picked: Int?): String {
    val plus = stringResource(R.string.spoken_plus)
    val minus = stringResource(R.string.spoken_minus)
    val equals = stringResource(R.string.spoken_equals)
    val blank = stringResource(R.string.spoken_blank)
    return groups.joinToString(" ") { g ->
        g.joinToString(" ") { t ->
            when (t) {
                Token.Gap -> picked?.toString() ?: blank
                is Token.Text -> when (t.s) {
                    Op.PLUS.symbol -> plus
                    Op.MINUS.symbol -> minus
                    "=" -> equals
                    else -> t.s
                }
            }
        }
    }
}

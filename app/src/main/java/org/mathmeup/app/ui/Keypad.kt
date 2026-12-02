// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mathmeup.app.R

val MIN_KEY_HEIGHT = 48.dp
val MAX_KEY_HEIGHT = 96.dp
private val KEY_GAP = 14.dp
val DENSE_KEY_GAP = 10.dp
private val KEY_SHADOW = 5.dp

/** The key height that makes the whole keypad fit in [height]. */
fun keyHeightFor(height: Dp, gap: Dp = KEY_GAP): Dp = (height - gap * 3) / 4 - KEY_SHADOW

/** Phone layout: 1 2 3 / 4 5 6 / 7 8 9 / 0 centred. Digits only. */
private val ROWS = listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9), listOf(null, 0, null))

@Composable
fun Keypad(
    locked: Boolean,
    onDigit: (Int) -> Unit,
    modifier: Modifier = Modifier,
    maxKeyHeight: Dp = MAX_KEY_HEIGHT,
    gap: Dp = KEY_GAP,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        // Keys grow with the width, capped by the height the caller can spare and at 96 dp for tablets;
        // never below the 48 dp touch target.
        val keyHeight = (maxWidth / 3 * 0.62f).coerceAtMost(maxKeyHeight).coerceIn(MIN_KEY_HEIGHT, MAX_KEY_HEIGHT)
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            ROWS.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    row.forEach { d ->
                        if (d == null) {
                            Spacer(Modifier.weight(1f))
                        } else {
                            Key(d, locked, keyHeight, onDigit, Modifier.weight(1f).height(keyHeight + KEY_SHADOW))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Key(d: Int, locked: Boolean, keyHeight: Dp, onDigit: (Int) -> Unit, modifier: Modifier) {
    val c = LocalMathColors.current
    val label = stringResource(R.string.key_number, d)
    val color = Pastel.Keys[(if (d == 0) 9 else d - 1) % Pastel.Keys.size]
    Box(
        modifier
            .alpha(if (locked) 0.55f else 1f)
            .cartoon(color, c.line, radius = 22.dp, shadow = KEY_SHADOW)
            .clip(RoundedCornerShape(22.dp))
            .clickable(enabled = !locked, role = Role.Button) { onDigit(d) }
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        // 34 sp, following the system font size, but never taller than the key allows.
        val fontSize = with(LocalDensity.current) { minOf(34.sp.toPx(), (keyHeight * 0.55f).toPx()).toSp() }
        Text(d.toString(), fontSize = fontSize, fontWeight = FontWeight.Bold, color = Pastel.Ink)
    }
}

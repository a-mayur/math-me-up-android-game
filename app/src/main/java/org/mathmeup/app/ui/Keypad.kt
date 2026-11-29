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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mathmeup.app.R

/** Phone layout: 1 2 3 / 4 5 6 / 7 8 9 / 0 centred. Digits only. */
private val ROWS = listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9), listOf(null, 0, null))

@Composable
fun Keypad(locked: Boolean, onDigit: (Int) -> Unit, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        // Keys grow with the screen, but are capped so tablets do not get giant keys.
        val keyHeight = (maxWidth / 3 * 0.62f).coerceIn(56.dp, 96.dp)
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            ROWS.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    row.forEach { d ->
                        if (d == null) {
                            Spacer(Modifier.weight(1f))
                        } else {
                            Key(d, locked, onDigit, Modifier.weight(1f).height(keyHeight + 5.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Key(d: Int, locked: Boolean, onDigit: (Int) -> Unit, modifier: Modifier) {
    val c = LocalMathColors.current
    val label = stringResource(R.string.key_number, d)
    val color = Pastel.Keys[(if (d == 0) 9 else d - 1) % Pastel.Keys.size]
    Box(
        modifier
            .alpha(if (locked) 0.55f else 1f)
            .cartoon(color, c.line, radius = 22.dp, shadow = 5.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(enabled = !locked, role = Role.Button) { onDigit(d) }
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Text(d.toString(), fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Pastel.Ink)
    }
}

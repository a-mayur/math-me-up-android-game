// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mathmeup.app.R

@Composable
fun LevelClearedCard(
    onStartLevelTwo: () -> Unit,
    onNotNow: () -> Unit,
    modifier: Modifier = Modifier,
    wide: Boolean = false,
    dense: Boolean = false,
) {
    val c = LocalMathColors.current
    Box(modifier.fillMaxWidth().cartoon(c.surface, c.line, radius = 28.dp, shadow = 6.dp)) {
        Confetti(Pastel.Pink, 14.dp, 34.dp, 22.dp, Alignment.TopStart)
        Confetti(Pastel.Sky, 10.dp, (-40).dp, 60.dp, Alignment.TopEnd)
        Confetti(Pastel.Mint, 9.dp, 56.dp, 120.dp, Alignment.TopStart)
        Confetti(Pastel.Lavender, 12.dp, (-70).dp, 28.dp, Alignment.TopEnd, rotate = 45f, round = false)
        if (wide) {
            // Landscape: trophy beside the text, buttons side by side, so the card fits short screens.
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                Trophy(104.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Title(TextAlign.Start)
                    Body(TextAlign.Start)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        PillButton(stringResource(R.string.start_level_two), Pastel.Mint, Pastel.Ink, 56.dp, 22, onStartLevelTwo)
                        PillButton(stringResource(R.string.not_now), c.surface, c.text, 56.dp, 18, onNotNow)
                    }
                }
            }
        } else {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = if (dense) 22.dp else 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (dense) 12.dp else 16.dp),
            ) {
                Trophy(if (dense) 104.dp else 128.dp)
                Title(TextAlign.Center)
                Body(TextAlign.Center)
                PillButton(stringResource(R.string.start_level_two), Pastel.Mint, Pastel.Ink, 56.dp, 22, onStartLevelTwo)
                PillButton(stringResource(R.string.not_now), c.surface, c.text, 48.dp, 18, onNotNow)
            }
        }
    }
}

@Composable
private fun Trophy(size: Dp) {
    Box(Modifier.size(size).cartoon(Pastel.Butter, LocalMathColors.current.line, radius = size / 2, shadow = 0.dp), contentAlignment = Alignment.Center) {
        Image(painterResource(R.drawable.ic_trophy), contentDescription = null, modifier = Modifier.size(size * 0.625f))
    }
}

@Composable
private fun Title(align: TextAlign) {
    Text(
        stringResource(R.string.cleared_title),
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        textAlign = align,
        modifier = Modifier.semantics {
            heading()
            liveRegion = LiveRegionMode.Polite
        },
    )
}

@Composable
private fun Body(align: TextAlign) {
    Text(
        stringResource(R.string.cleared_body),
        fontSize = 18.sp,
        fontWeight = FontWeight.Medium,
        color = LocalMathColors.current.muted,
        textAlign = align,
        lineHeight = 25.sp,
    )
}

@Composable
private fun PillButton(text: String, fill: Color, textColor: Color, minHeight: Dp, sizeSp: Int, onClick: () -> Unit) {
    val c = LocalMathColors.current
    Box(
        Modifier
            .heightIn(min = minHeight)
            .cartoon(fill, c.line, radius = 100.dp, shadow = 5.dp)
            .clip(RoundedCornerShape(100.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 32.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontSize = sizeSp.sp, fontWeight = FontWeight.Bold, color = textColor)
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.Confetti(
    color: Color,
    size: Dp,
    x: Dp,
    y: Dp,
    align: Alignment,
    rotate: Float = 0f,
    round: Boolean = true,
) {
    val c = LocalMathColors.current
    Box(
        Modifier
            .align(align)
            .offset(x, y)
            .size(size)
            .rotate(rotate)
            .cartoon(color, c.line, radius = if (round) size / 2 else 0.dp, shadow = 0.dp, border = 2.dp)
    )
}

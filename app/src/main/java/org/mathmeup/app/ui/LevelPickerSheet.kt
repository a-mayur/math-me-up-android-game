// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mathmeup.app.R
import org.mathmeup.app.game.GameState
import org.mathmeup.app.game.Level

/** Bottom sheet; closes on a pick, a tap outside, a swipe down or the back button. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelPickerSheet(state: GameState, onPick: (Level) -> Unit, onDismiss: () -> Unit, onAbout: () -> Unit = {}) {
    val c = LocalMathColors.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
        scrimColor = c.scrim,
        dragHandle = { BottomSheetDefaults.DragHandle(color = c.handle) },
    ) {
        Column(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                stringResource(R.string.choose_a_level),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            LevelRow(
                title = stringResource(R.string.level_one),
                subtitle = stringResource(if (state.level == Level.ONE) R.string.playing_now else R.string.pick_up),
                current = state.level == Level.ONE,
                locked = false,
                onClick = { onPick(Level.ONE) },
            )
            val locked = !state.levelTwoUnlocked
            LevelRow(
                title = stringResource(R.string.level_two),
                subtitle = when {
                    locked -> stringResource(R.string.unlock_hint)
                    state.level == Level.TWO -> stringResource(R.string.playing_now)
                    else -> stringResource(R.string.pick_up)
                },
                current = state.level == Level.TWO,
                locked = locked,
                onClick = { onPick(Level.TWO) },
            )
            Text(
                stringResource(R.string.about),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = c.muted,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClick = onAbout)
                    .padding(horizontal = 4.dp, vertical = 14.dp),
            )
        }
    }
}

@Composable
private fun LevelRow(title: String, subtitle: String, current: Boolean, locked: Boolean, onClick: () -> Unit) {
    val c = LocalMathColors.current
    val fill = when {
        current -> c.optCurrent
        locked -> c.optLocked
        else -> c.surface
    }
    val lockedLabel = stringResource(R.string.level_two_locked)
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .cartoon(fill, c.line, radius = 20.dp, shadow = 0.dp)
            .clip(shape)
            .clickable(enabled = !locked, role = Role.Button, onClick = onClick)
            .then(
                if (locked) {
                    Modifier.clearAndSetSemantics {
                        contentDescription = lockedLabel
                        role = Role.Button
                        disabled()
                    }
                } else {
                    Modifier.semantics { selected = current }
                }
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (locked) {
                Image(
                    painterResource(R.drawable.ic_lock),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(c.text),
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }
        Text(subtitle, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = c.muted)
    }
}

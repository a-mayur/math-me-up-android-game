// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.mathmeup.app.R
import org.mathmeup.app.engine.LevelOnePool
import org.mathmeup.app.game.GameState
import org.mathmeup.app.game.GameViewModel
import org.mathmeup.app.game.Level

/** Below this width: one column. At or above (tablets, foldables, landscape): card left, keypad right. */
private val TWO_PANE_MIN_WIDTH = 600.dp

@Composable
fun GameScreen(vm: GameViewModel = viewModel(factory = GameViewModel.Factory)) {
    val loaded by vm.state.collectAsStateWithLifecycle()
    var pickerOpen by rememberSaveable { mutableStateOf(false) }
    // Saved progress loads in a few milliseconds; show only the background until then.
    val state = loaded ?: return Box(Modifier.fillMaxSize().background(LocalMathColors.current.bg))

    GameContent(state, onOpenPicker = { pickerOpen = true }, onDigit = vm::pick, onLevelUp = vm::levelUp, onNotNow = vm::notNow)

    if (pickerOpen) {
        LevelPickerSheet(
            state = state,
            onPick = { level ->
                vm.selectLevel(level)
                pickerOpen = false
            },
            onDismiss = { pickerOpen = false },
        )
    }
}

/** The whole screen for a given state; no ViewModel, so screenshot tests can draw any state. */
@Composable
fun GameContent(
    state: GameState,
    onOpenPicker: () -> Unit,
    onDigit: (Int) -> Unit,
    onLevelUp: () -> Unit,
    onNotNow: () -> Unit,
) {
    val c = LocalMathColors.current
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(c.bg)
                drawCircle(c.blob1, radius = 110.dp.toPx(), center = Offset(size.width - 40.dp.toPx(), 30.dp.toPx()))
                drawCircle(c.blob2, radius = 80.dp.toPx(), center = Offset((-10).dp.toPx(), 380.dp.toPx()))
                drawCircle(c.blob3, radius = 60.dp.toPx(), center = Offset(size.width + 10.dp.toPx(), size.height - 320.dp.toPx()))
            }
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 12.dp),
    ) {
        val twoPane = maxWidth >= TWO_PANE_MIN_WIDTH
        if (twoPane) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                Column(
                    Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
                ) {
                    Header(state, onOpenPicker)
                    if (state.showLevelCleared) {
                        LevelClearedCard(onLevelUp, onNotNow)
                    } else {
                        EquationCard(state)
                    }
                    Footer()
                }
                if (!state.showLevelCleared) {
                    Box(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) {
                        Keypad(state.keysLocked, onDigit, Modifier.widthIn(max = 420.dp))
                    }
                }
            }
        } else {
            // Scrolls only when the content is taller than the screen (small phone, big system font).
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).heightIn(min = maxHeight),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    Header(state, onOpenPicker)
                    if (state.showLevelCleared) {
                        LevelClearedCard(onLevelUp, onNotNow, Modifier.padding(top = 24.dp))
                    } else {
                        EquationCard(state)
                    }
                }
                Column(Modifier.padding(top = 18.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    if (!state.showLevelCleared) Keypad(state.keysLocked, onDigit)
                    Footer()
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.Header(state: GameState, onLevelClick: () -> Unit) {
    val c = LocalMathColors.current
    val levelLabel = stringResource(if (state.level == Level.ONE) R.string.level_one else R.string.level_two)
    val chooseLabel = stringResource(R.string.choose_level_current, levelLabel)
    // Wraps the streak chip onto its own line when both do not fit.
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .heightIn(min = 48.dp)
                .cartoon(c.surface, c.line, radius = 100.dp)
                .clip(RoundedCornerShape(100.dp))
                .clickable(role = Role.Button, onClick = onLevelClick)
                .semantics { contentDescription = chooseLabel }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(levelLabel, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Row(
            Modifier
                .cartoon(Pastel.Pink, c.line, radius = 100.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Image(painterResource(R.drawable.ic_star), contentDescription = null, modifier = Modifier.size(20.dp))
            Text(stringResource(R.string.streak, state.streak), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Pastel.Ink)
        }
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        val progress = if (state.level == Level.ONE) {
            stringResource(R.string.solved_of, state.round.solvedCount, LevelOnePool.SIZE)
        } else {
            stringResource(R.string.puzzle_n, state.levelTwoCount)
        }
        Text(progress, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Text(stringResource(R.string.best_streak, state.bestStreak), fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun Footer() {
    Text(
        stringResource(R.string.footer),
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = LocalMathColors.current.muted,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
}

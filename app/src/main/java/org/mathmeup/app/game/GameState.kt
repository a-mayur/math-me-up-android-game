// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.game

import org.mathmeup.app.engine.LevelOnePool
import org.mathmeup.app.engine.Puzzle

enum class Level { ONE, TWO }

/**
 * One level 1 round: all 330 puzzles in seed order, plus wrong answers re-queued at the end.
 * queue[position] is the puzzle on screen.
 */
data class LevelOneRound(
    val seed: Long,
    val queue: List<Puzzle>,
    val position: Int,
    val solved: Set<Puzzle>,
) {
    val current: Puzzle get() = queue[position]
    val solvedCount: Int get() = solved.size
    val isCleared: Boolean get() = solved.size == LevelOnePool.SIZE

    companion object {
        fun start(seed: Long) = LevelOneRound(seed, LevelOnePool.shuffled(seed), 0, emptySet())
    }
}

data class GameState(
    val level: Level,
    val levelTwoUnlocked: Boolean,
    val round: LevelOneRound,
    val levelTwoPuzzle: Puzzle,
    /** Puzzles seen in level 2, counting the one on screen. */
    val levelTwoCount: Int,
    /** Digit tapped for the puzzle on screen; null until the player taps. */
    val picked: Int?,
    val streak: Int,
    val bestStreak: Int,
    val showLevelCleared: Boolean,
) {
    val current: Puzzle
        get() = when (level) {
            Level.ONE -> round.current
            Level.TWO -> levelTwoPuzzle
        }

    /** Keys stay locked from a tap until the next puzzle appears. */
    val keysLocked: Boolean get() = picked != null || showLevelCleared

    val isRight: Boolean? get() = picked?.let { it == current.answer }
}

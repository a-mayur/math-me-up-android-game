// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.game

import org.mathmeup.app.engine.LevelOnePool
import org.mathmeup.app.engine.Puzzle

/**
 * What is saved on the phone. Level 1 puzzles are stored as their index in [LevelOnePool.all];
 * the round order is rebuilt from [seed], then [requeued] (wrong answers) are added at the end.
 */
data class Snapshot(
    val level: Level,
    val levelTwoUnlocked: Boolean,
    val seed: Long,
    val requeued: List<Int>,
    val position: Int,
    val solved: Set<Int>,
    /** null = draw a new level 2 puzzle on load (the saved one was already answered). */
    val levelTwoPuzzle: Puzzle?,
    val levelTwoCount: Int,
    val streak: Int,
    val bestStreak: Int,
    val showLevelCleared: Boolean,
)

/** A tap waiting for its 2 s pause is saved as already moved on, so reopening never shows an answered puzzle. */
fun GameState.toSnapshot(): Snapshot {
    val pending = picked != null
    val index = LevelOnePool.indexOf
    var position = round.position
    var cleared = showLevelCleared
    var unlocked = levelTwoUnlocked
    var l2: Puzzle? = levelTwoPuzzle
    var l2Count = levelTwoCount
    if (pending && level == Level.ONE) {
        if (round.isCleared) {
            cleared = true
            unlocked = true
        } else {
            position += 1
        }
    }
    if (pending && level == Level.TWO) {
        l2 = null
        l2Count += 1
    }
    return Snapshot(
        level = level,
        levelTwoUnlocked = unlocked,
        seed = round.seed,
        requeued = round.queue.drop(LevelOnePool.SIZE).map { index.getValue(it) },
        position = position,
        solved = round.solved.map { index.getValue(it) }.toSet(),
        levelTwoPuzzle = l2,
        levelTwoCount = l2Count,
        streak = streak,
        bestStreak = bestStreak,
        showLevelCleared = cleared,
    )
}

/** Throws IllegalArgumentException when the saved values do not make a valid game. */
fun Snapshot.toState(nextLevelTwo: () -> Puzzle): GameState {
    val all = LevelOnePool.all
    require(requeued.all { it in all.indices } && solved.all { it in all.indices }) { "Puzzle index out of range" }
    val queue = LevelOnePool.shuffled(seed) + requeued.map { all[it] }
    require(position in queue.indices) { "Position $position outside queue of ${queue.size}" }
    require(levelTwoCount >= 1 && streak >= 0 && bestStreak >= streak) { "Bad counters" }
    require(level == Level.ONE || levelTwoUnlocked) { "Level 2 saved while locked" }
    return GameState(
        level = level,
        levelTwoUnlocked = levelTwoUnlocked,
        round = LevelOneRound(seed, queue, position, solved.map { all[it] }.toSet()),
        levelTwoPuzzle = levelTwoPuzzle ?: nextLevelTwo(),
        levelTwoCount = levelTwoCount,
        picked = null,
        streak = streak,
        bestStreak = bestStreak,
        showLevelCleared = showLevelCleared,
    )
}

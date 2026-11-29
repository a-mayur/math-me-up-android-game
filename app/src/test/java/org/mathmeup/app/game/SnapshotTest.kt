// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.game

import org.junit.Test
import org.mathmeup.app.engine.LevelOnePool
import org.mathmeup.app.engine.LevelTwoGenerator
import kotlin.random.Random

class SnapshotTest {

    private val l2 = LevelTwoGenerator(Random(2))

    private fun state() = GameState(
        level = Level.ONE,
        levelTwoUnlocked = false,
        round = LevelOneRound.start(7),
        levelTwoPuzzle = l2.next(),
        levelTwoCount = 1,
        picked = null,
        streak = 0,
        bestStreak = 0,
        showLevelCleared = false,
    )

    @Test(expected = IllegalArgumentException::class)
    fun positionPastQueueIsRejected() {
        state().toSnapshot().copy(position = LevelOnePool.SIZE).toState(l2::next)
    }

    @Test(expected = IllegalArgumentException::class)
    fun levelTwoWhileLockedIsRejected() {
        state().toSnapshot().copy(level = Level.TWO).toState(l2::next)
    }

    @Test(expected = IllegalArgumentException::class)
    fun badPuzzleIndexIsRejected() {
        state().toSnapshot().copy(solved = setOf(330)).toState(l2::next)
    }
}

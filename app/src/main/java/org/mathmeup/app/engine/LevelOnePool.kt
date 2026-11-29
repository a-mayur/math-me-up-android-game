// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.engine

import kotlin.random.Random

/** All single-digit puzzles: 55 additions + 55 subtractions, gap on a, b or c. */
object LevelOnePool {
    const val SIZE = 330

    val all: List<Puzzle> = buildList {
        for (a in 0..9) for (b in 0..9) {
            if (a + b <= 9) Slot.entries.forEach { add(Puzzle(a, Op.PLUS, b, a + b, it)) }
            if (a >= b) Slot.entries.forEach { add(Puzzle(a, Op.MINUS, b, a - b, it)) }
        }
    }.also { check(it.size == SIZE) { "Level 1 pool has ${it.size} puzzles, expected $SIZE" } }

    /** Each puzzle's position in [all]; used to save puzzles as small numbers. */
    val indexOf: Map<Puzzle, Int> = all.withIndex().associate { it.value to it.index }

    /** The full pool in an order fixed by seed. */
    fun shuffled(seed: Long): List<Puzzle> = all.shuffled(Random(seed))
}

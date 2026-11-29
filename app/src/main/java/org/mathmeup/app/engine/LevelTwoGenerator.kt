// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.engine

import kotlin.random.Random

/** Random two-digit puzzles; every number stays 10..99 and one digit is hidden. */
class LevelTwoGenerator(private val random: Random) {

    fun next(): Puzzle {
        val op = if (random.nextBoolean()) Op.PLUS else Op.MINUS
        val gap = Slot.entries[random.nextInt(Slot.entries.size)]
        val hidden = if (random.nextBoolean()) Digit.TENS else Digit.UNITS
        return when (op) {
            Op.PLUS -> {
                val a = random.nextInt(10, 90) // 10..89, so b can be at least 10
                val b = random.nextInt(10, 100 - a) // c = a + b <= 99
                Puzzle(a, op, b, a + b, gap, hidden)
            }
            Op.MINUS -> {
                val c = random.nextInt(10, 90)
                val b = random.nextInt(10, 100 - c) // a = b + c <= 99
                Puzzle(b + c, op, b, c, gap, hidden)
            }
        }
    }
}

// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.engine

object Checker {
    fun isRight(puzzle: Puzzle, digit: Int): Boolean {
        require(digit in 0..9) { "Key digit must be 0..9, got $digit" }
        return digit == puzzle.answer
    }
}

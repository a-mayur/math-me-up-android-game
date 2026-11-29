// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.engine

enum class Op(val symbol: String) { PLUS("+"), MINUS("−") }

/** Which of the three numbers holds the gap. */
enum class Slot { A, B, C }

/** For level 2: which digit of the gap number is hidden. */
enum class Digit { TENS, UNITS }

/**
 * One puzzle: a op b = c with one gap.
 * hidden == null means level 1 (whole single-digit number is the gap);
 * hidden != null means level 2 (one digit of a two-digit number is the gap).
 */
data class Puzzle(
    val a: Int,
    val op: Op,
    val b: Int,
    val c: Int,
    val gap: Slot,
    val hidden: Digit? = null,
) {
    init {
        val expected = when (op) {
            Op.PLUS -> a + b
            Op.MINUS -> a - b
        }
        require(c == expected) { "Wrong result: $a ${op.symbol} $b != $c" }
        val range = if (hidden == null) 0..9 else 10..99
        require(a in range && b in range && c in range) {
            "Numbers out of range $range: $a, $b, $c"
        }
    }

    fun valueAt(slot: Slot): Int = when (slot) {
        Slot.A -> a
        Slot.B -> b
        Slot.C -> c
    }

    /** The digit the player must tap. */
    val answer: Int
        get() {
            val n = valueAt(gap)
            return when (hidden) {
                null -> n
                Digit.TENS -> n / 10
                Digit.UNITS -> n % 10
            }
        }
}

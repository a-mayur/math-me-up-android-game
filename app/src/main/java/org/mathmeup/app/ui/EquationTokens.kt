// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.ui

import org.mathmeup.app.engine.Digit
import org.mathmeup.app.engine.Puzzle
import org.mathmeup.app.engine.Slot

sealed interface Token {
    data class Text(val s: String) : Token
    data object Gap : Token
}

/** The puzzle split for drawing: 5 groups (a, op, b, =, c); one group holds the gap. */
fun equationGroups(p: Puzzle): List<List<Token>> = listOf(
    number(p, Slot.A),
    listOf(Token.Text(p.op.symbol)),
    number(p, Slot.B),
    listOf(Token.Text("=")),
    number(p, Slot.C),
)

private fun number(p: Puzzle, slot: Slot): List<Token> {
    val n = p.valueAt(slot).toString()
    if (slot != p.gap) return listOf(Token.Text(n))
    return when (p.hidden) {
        null -> listOf(Token.Gap)
        Digit.TENS -> listOf(Token.Gap, Token.Text(n.substring(1)))
        Digit.UNITS -> listOf(Token.Text(n.substring(0, 1)), Token.Gap)
    }
}

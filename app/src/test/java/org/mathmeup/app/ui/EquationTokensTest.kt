// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test
import org.mathmeup.app.engine.Digit
import org.mathmeup.app.engine.LevelOnePool
import org.mathmeup.app.engine.LevelTwoGenerator
import org.mathmeup.app.engine.Op
import org.mathmeup.app.engine.Puzzle
import org.mathmeup.app.engine.Slot
import kotlin.random.Random

class EquationTokensTest {

    private fun render(p: Puzzle) = equationGroups(p).joinToString(" ") { g ->
        g.joinToString("") { if (it is Token.Text) it.s else "_" }
    }

    @Test
    fun levelOneGapReplacesWholeNumber() {
        assertEquals("9 − _ = 3", render(Puzzle(9, Op.MINUS, 6, 3, Slot.B)))
        assertEquals("_ + 4 = 9", render(Puzzle(5, Op.PLUS, 4, 9, Slot.A)))
    }

    @Test
    fun levelTwoGapReplacesOneDigit() {
        assertEquals("11 + 1_ = 26", render(Puzzle(11, Op.PLUS, 15, 26, Slot.B, Digit.UNITS)))
        assertEquals("88 − 43 = _5", render(Puzzle(88, Op.MINUS, 43, 45, Slot.C, Digit.TENS)))
    }

    @Test
    fun everyPuzzleHasExactlyOneGap() {
        val gen = LevelTwoGenerator(Random(3))
        (LevelOnePool.all + List(1000) { gen.next() }).forEach { p ->
            assertEquals("$p", 1, equationGroups(p).flatten().count { it == Token.Gap })
        }
    }
}

// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class EngineTest {

    @Test
    fun levelOnePoolHas330UniquePuzzles() {
        assertEquals(330, LevelOnePool.all.size)
        assertEquals(330, LevelOnePool.all.toSet().size)
    }

    @Test
    fun levelOnePoolStaysSingleDigitAndNonNegative() {
        LevelOnePool.all.forEach { p ->
            listOf(p.a, p.b, p.c).forEach { assertTrue("$p", it in 0..9) }
            assertTrue("$p", p.answer in 0..9)
            assertEquals(null, p.hidden)
        }
    }

    @Test
    fun levelOnePoolSplits165Plus165Minus() {
        assertEquals(165, LevelOnePool.all.count { it.op == Op.PLUS })
        assertEquals(165, LevelOnePool.all.count { it.op == Op.MINUS })
    }

    @Test
    fun sameSeedGivesSameOrder() {
        assertEquals(LevelOnePool.shuffled(42), LevelOnePool.shuffled(42))
        assertNotEquals(LevelOnePool.shuffled(42), LevelOnePool.shuffled(43))
    }

    @Test
    fun levelTwoPuzzlesStayInRange() {
        val gen = LevelTwoGenerator(Random(7))
        repeat(10_000) {
            val p = gen.next() // Puzzle init already throws on bad values
            listOf(p.a, p.b, p.c).forEach { n -> assertTrue("$p", n in 10..99) }
            assertTrue("$p", p.answer in 0..9)
            if (p.hidden == Digit.TENS) assertTrue("$p", p.answer in 1..9)
        }
    }

    @Test
    fun answerPicksTheHiddenDigit() {
        val p = Puzzle(11, Op.PLUS, 15, 26, Slot.B, Digit.UNITS) // 11 + 1_ = 26
        assertEquals(5, p.answer)
        assertTrue(Checker.isRight(p, 5))
        assertFalse(Checker.isRight(p, 4))
        assertEquals(1, p.copy(hidden = Digit.TENS).answer)
    }

    @Test(expected = IllegalArgumentException::class)
    fun badResultThrows() {
        Puzzle(9, Op.MINUS, 6, 4, Slot.B)
    }

    @Test(expected = IllegalArgumentException::class)
    fun negativeResultThrows() {
        Puzzle(3, Op.MINUS, 6, -3, Slot.C)
    }

    @Test(expected = IllegalArgumentException::class)
    fun keyOutsideZeroToNineThrows() {
        Checker.isRight(LevelOnePool.all.first(), 10)
    }
}

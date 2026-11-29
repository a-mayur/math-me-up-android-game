// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.data

import org.junit.Assert.assertEquals
import org.junit.Test
import org.mathmeup.app.engine.LevelOnePool
import org.mathmeup.app.engine.LevelTwoGenerator
import kotlin.random.Random

class ProgressStoreTest {

    @Test
    fun everyPuzzleSurvivesEncodeDecode() {
        val gen = LevelTwoGenerator(Random(5))
        (LevelOnePool.all + List(1000) { gen.next() }).forEach { p ->
            assertEquals(p, ProgressStore.decodePuzzle(ProgressStore.encodePuzzle(p)))
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun impossiblePuzzleIsRejected() {
        ProgressStore.decodePuzzle("9,MINUS,6,4,B,-")
    }
}

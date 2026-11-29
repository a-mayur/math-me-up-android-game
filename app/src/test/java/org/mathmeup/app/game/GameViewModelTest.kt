// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.game

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.mathmeup.app.data.ProgressStore
import org.mathmeup.app.engine.LevelOnePool
import java.io.File
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val dispatcher = StandardTestDispatcher()
    private lateinit var storeScope: CoroutineScope
    private lateinit var vm: GameViewModel

    /** A real DataStore on a temp file; a new store on the same file = the app reopened. */
    private fun openStore(): ProgressStore {
        storeScope = CoroutineScope(dispatcher + Job())
        return ProgressStore(PreferenceDataStoreFactory.create(scope = storeScope) { File(tmp.root, "progress.preferences_pb") })
    }

    private var vmStore = ViewModelStore()

    private fun openApp(seed: Int = 1) {
        vmStore = ViewModelStore()
        val store = openStore()
        val factory = viewModelFactory { initializer { GameViewModel(store, Random(seed)) } }
        vm = ViewModelProvider.create(vmStore, factory)[GameViewModel::class]
        dispatcher.scheduler.runCurrent() // load; no virtual time passes
    }

    /** Kills the app process: pending saves finish, the ViewModel and store go away, a new pair loads from disk. */
    private fun reopenApp() {
        dispatcher.scheduler.runCurrent()
        vmStore.clear()
        storeScope.cancel()
        openApp(seed = 99)
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        openApp()
    }

    @After
    fun tearDown() {
        vmStore.clear()
        storeScope.cancel()
        Dispatchers.resetMain()
    }

    private val s get() = checkNotNull(vm.state.value)
    private fun wrongDigit() = (s.current.answer + 1) % 10

    private fun TestScope.answer(right: Boolean) {
        vm.pick(if (right) s.current.answer else wrongDigit())
        advanceTimeBy(GameViewModel.ADVANCE_DELAY_MS)
        runCurrent()
    }

    @Test
    fun rightTapRaisesStreakAndBest() = runTest(dispatcher) {
        answer(right = true)
        answer(right = true)
        assertEquals(2, s.streak)
        assertEquals(2, s.bestStreak)
        assertEquals(2, s.round.solvedCount)
    }

    @Test
    fun wrongTapResetsStreakKeepsBestAndRequeues() = runTest(dispatcher) {
        answer(right = true)
        val missed = s.current
        answer(right = false)
        assertEquals(0, s.streak)
        assertEquals(1, s.bestStreak)
        assertEquals(LevelOnePool.SIZE + 1, s.round.queue.size)
        assertEquals(missed, s.round.queue.last())
    }

    @Test
    fun secondTapDuringPauseIsIgnored() = runTest(dispatcher) {
        val digit = s.current.answer
        vm.pick(digit)
        vm.pick(wrongDigit())
        assertEquals(digit, s.picked)
        assertEquals(1, s.streak)
    }

    @Test
    fun nextPuzzleAppearsAtExactly2000ms() = runTest(dispatcher) {
        val first = s.current
        vm.pick(first.answer)
        advanceTimeBy(1999)
        runCurrent()
        assertTrue(s.keysLocked)
        assertEquals(first, s.current)
        advanceTimeBy(1)
        runCurrent()
        assertFalse(s.keysLocked)
        assertEquals(1, s.round.position)
    }

    @Test
    fun clearedOnlyAfterAll330Right() = runTest(dispatcher) {
        answer(right = false)
        repeat(LevelOnePool.SIZE - 1) { answer(right = true) }
        assertFalse(s.showLevelCleared) // the missed one is still waiting at the end
        assertFalse(s.levelTwoUnlocked)
        answer(right = true)
        assertTrue(s.showLevelCleared)
        assertTrue(s.levelTwoUnlocked)
        assertTrue(s.keysLocked)
    }

    @Test
    fun notNowStartsFreshRoundAndKeepsUnlock() = runTest(dispatcher) {
        repeat(LevelOnePool.SIZE) { answer(right = true) }
        vm.notNow()
        assertFalse(s.showLevelCleared)
        assertEquals(Level.ONE, s.level)
        assertEquals(0, s.round.solvedCount)
        assertEquals(LevelOnePool.SIZE, s.round.queue.size)
        assertTrue(s.levelTwoUnlocked)
    }

    @Test
    fun levelUpSwitchesToLevelTwo() = runTest(dispatcher) {
        repeat(LevelOnePool.SIZE) { answer(right = true) }
        vm.levelUp()
        assertEquals(Level.TWO, s.level)
        assertEquals(0, s.round.solvedCount)
        assertTrue(s.current.hidden != null)
    }

    @Test(expected = IllegalStateException::class)
    fun levelTwoLockedBeforeClear() {
        vm.selectLevel(Level.TWO)
    }

    @Test(expected = IllegalStateException::class)
    fun levelUpRefusedBeforeClear() {
        vm.levelUp()
    }

    @Test
    fun switchingLevelsResumesPositionAndStreak() = runTest(dispatcher) {
        repeat(LevelOnePool.SIZE) { answer(right = true) }
        vm.levelUp()
        answer(right = true)
        val levelTwoPuzzle = s.current
        vm.selectLevel(Level.ONE)
        repeat(3) { answer(right = true) }
        val levelOnePuzzle = s.current
        vm.selectLevel(Level.TWO)
        assertEquals(levelTwoPuzzle, s.current)
        assertEquals(2, s.levelTwoCount)
        vm.selectLevel(Level.ONE)
        assertEquals(levelOnePuzzle, s.current)
        assertEquals(3, s.round.solvedCount)
        assertEquals(LevelOnePool.SIZE + 4, s.streak)
    }

    @Test
    fun switchDuringPauseKeepsAnswerAndMovesOn() = runTest(dispatcher) {
        repeat(LevelOnePool.SIZE) { answer(right = true) }
        vm.notNow()
        val first = s.current
        vm.pick(first.answer)
        vm.selectLevel(Level.TWO)
        vm.selectLevel(Level.ONE)
        assertEquals(1, s.round.solvedCount)
        assertNotEquals(first, s.current)
        assertFalse(s.keysLocked)
        advanceTimeBy(GameViewModel.ADVANCE_DELAY_MS) // cancelled timer must not advance again
        runCurrent()
        assertEquals(1, s.round.position)
    }

    @Test
    fun reopenResumesSamePuzzleSolvedCountAndStreak() = runTest(dispatcher) {
        repeat(5) { answer(right = true) }
        answer(right = false)
        answer(right = true)
        val before = s
        reopenApp()
        assertEquals(before, s)
        assertEquals(6, s.round.solvedCount)
        assertEquals(LevelOnePool.SIZE + 1, s.round.queue.size)
    }

    @Test
    fun reopenDuringPauseMovesPastTheAnsweredPuzzle() = runTest(dispatcher) {
        answer(right = true)
        val answered = s.current
        vm.pick(answered.answer)
        reopenApp()
        assertFalse(s.keysLocked)
        assertNotEquals(answered, s.current)
        assertEquals(2, s.round.solvedCount)
        assertEquals(2, s.streak)
    }

    @Test
    fun reopenKeepsUnlockLevelTwoAndClearedScreen() = runTest(dispatcher) {
        repeat(LevelOnePool.SIZE) { answer(right = true) }
        reopenApp()
        assertTrue(s.showLevelCleared)
        assertTrue(s.levelTwoUnlocked)
        vm.levelUp()
        answer(right = true)
        val levelTwoPuzzle = s.current
        reopenApp()
        assertEquals(Level.TWO, s.level)
        assertEquals(levelTwoPuzzle, s.current)
        assertEquals(2, s.levelTwoCount)
        assertEquals(LevelOnePool.SIZE + 1, s.streak)
    }

    @Test
    fun tapsBeforeLoadAreIgnored() {
        vmStore.clear()
        storeScope.cancel()
        vm = GameViewModel(openStore(), Random(1)) // not loaded: scheduler not run yet
        vm.pick(3)
        assertEquals(null, vm.state.value)
    }
}

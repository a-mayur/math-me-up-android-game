// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.game

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mathmeup.app.data.ProgressStore
import org.mathmeup.app.data.progressDataStore
import org.mathmeup.app.engine.Checker
import org.mathmeup.app.engine.LevelTwoGenerator
import java.io.IOException
import kotlin.random.Random

class GameViewModel(
    private val store: ProgressStore,
    private val random: Random = Random.Default,
) : ViewModel() {

    private val levelTwo = LevelTwoGenerator(random)

    /** null until saved progress has been loaded. */
    private val _state = MutableStateFlow<GameState?>(null)
    val state: StateFlow<GameState?> = _state.asStateFlow()

    private var advanceJob: Job? = null

    init {
        viewModelScope.launch {
            _state.value = loadOrFresh()
            // Save after every answer, advance and level change.
            _state.filterNotNull().collect {
                try {
                    store.save(it.toSnapshot())
                } catch (e: IOException) {
                    // Disk full or similar: keep playing; the next answer tries again.
                    Log.e(TAG, "Could not save progress", e)
                }
            }
        }
    }

    private suspend fun loadOrFresh(): GameState {
        val saved = try {
            store.load()?.toState(levelTwo::next)
        } catch (e: IllegalArgumentException) {
            // Unreadable save (e.g. a future version downgraded): start over rather than crash on every launch.
            Log.w(TAG, "Discarding saved progress", e)
            null
        }
        return saved ?: fresh()
    }

    private fun fresh() = GameState(
        level = Level.ONE,
        levelTwoUnlocked = false,
        round = LevelOneRound.start(random.nextLong()),
        levelTwoPuzzle = levelTwo.next(),
        levelTwoCount = 1,
        picked = null,
        streak = 0,
        bestStreak = 0,
        showLevelCleared = false,
    )

    /** A key tap. Ignored while keys are locked or before progress has loaded. */
    fun pick(digit: Int) {
        val s = _state.value ?: return
        if (s.keysLocked) return
        val right = Checker.isRight(s.current, digit)
        val streak = if (right) s.streak + 1 else 0
        val round = if (s.level == Level.ONE) {
            if (right) s.round.copy(solved = s.round.solved + s.current)
            else s.round.copy(queue = s.round.queue + s.current) // re-ask at the end of the round
        } else {
            s.round
        }
        _state.value = s.copy(
            picked = digit,
            streak = streak,
            bestStreak = maxOf(s.bestStreak, streak),
            round = round,
        )
        advanceJob = viewModelScope.launch {
            delay(ADVANCE_DELAY_MS)
            _state.update { it?.let(::advanced) }
        }
    }

    /** "Start level 2" on the Level 1 cleared screen. */
    fun levelUp() {
        val s = loaded()
        check(s.showLevelCleared) { "levelUp() called while level 1 is not cleared" }
        _state.value = s.copy(
            level = Level.TWO,
            showLevelCleared = false,
            round = LevelOneRound.start(random.nextLong()),
        )
    }

    /** "Not now" on the Level 1 cleared screen: a fresh level 1 round. */
    fun notNow() {
        val s = loaded()
        check(s.showLevelCleared) { "notNow() called while level 1 is not cleared" }
        _state.value = s.copy(
            showLevelCleared = false,
            round = LevelOneRound.start(random.nextLong()),
        )
    }

    /** A pick in the level picker. Each level resumes where it was; the streak is shared. */
    fun selectLevel(level: Level) {
        check(level == Level.ONE || loaded().levelTwoUnlocked) { "Level 2 is locked" }
        advanceJob?.cancel()
        var s = advanced(loaded()) // keep an answer given during the 2 s pause
        if (s.showLevelCleared) {
            s = s.copy(showLevelCleared = false, round = LevelOneRound.start(random.nextLong()))
        }
        _state.value = s.copy(level = level)
    }

    private fun loaded(): GameState = checkNotNull(_state.value) { "Progress not loaded yet" }

    /** Moves past an answered puzzle; no change if nothing was tapped. */
    private fun advanced(s: GameState): GameState {
        if (s.picked == null) return s
        return when (s.level) {
            Level.TWO -> s.copy(
                picked = null,
                levelTwoPuzzle = levelTwo.next(),
                levelTwoCount = s.levelTwoCount + 1,
            )
            Level.ONE -> {
                if (s.round.isCleared) {
                    s.copy(picked = null, showLevelCleared = true, levelTwoUnlocked = true)
                } else {
                    s.copy(picked = null, round = s.round.copy(position = s.round.position + 1))
                }
            }
        }
    }

    companion object {
        const val ADVANCE_DELAY_MS = 2000L
        private const val TAG = "GameViewModel"

        val Factory = viewModelFactory {
            initializer {
                GameViewModel(ProgressStore(checkNotNull(this[APPLICATION_KEY]).progressDataStore))
            }
        }
    }
}

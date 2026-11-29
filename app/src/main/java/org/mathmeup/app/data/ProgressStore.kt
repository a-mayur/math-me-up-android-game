// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import org.mathmeup.app.engine.Digit
import org.mathmeup.app.engine.Op
import org.mathmeup.app.engine.Puzzle
import org.mathmeup.app.engine.Slot
import org.mathmeup.app.game.Level
import org.mathmeup.app.game.Snapshot

/** The app's one progress file, on this phone only (backup is off in the manifest). */
val Context.progressDataStore: DataStore<Preferences> by preferencesDataStore(name = "progress")

class ProgressStore(private val dataStore: DataStore<Preferences>) {

    /** null when nothing was saved yet. Throws IllegalArgumentException on unreadable data. */
    suspend fun load(): Snapshot? {
        val p = dataStore.data.first()
        if (p[VERSION] == null) return null
        require(p[VERSION] == CURRENT_VERSION) { "Unknown save version ${p[VERSION]}" }
        return Snapshot(
            level = Level.valueOf(p.need(LEVEL)),
            levelTwoUnlocked = p.need(UNLOCKED),
            seed = p.need(SEED),
            requeued = p.need(REQUEUED).toIntList(),
            position = p.need(POSITION),
            solved = p.need(SOLVED).toIntList().toSet(),
            levelTwoPuzzle = p[LEVEL_TWO_PUZZLE]?.let(::decodePuzzle),
            levelTwoCount = p.need(LEVEL_TWO_COUNT),
            streak = p.need(STREAK),
            bestStreak = p.need(BEST),
            showLevelCleared = p.need(CLEARED),
        )
    }

    suspend fun save(s: Snapshot) {
        dataStore.edit { p ->
            p[VERSION] = CURRENT_VERSION
            p[LEVEL] = s.level.name
            p[UNLOCKED] = s.levelTwoUnlocked
            p[SEED] = s.seed
            p[REQUEUED] = s.requeued.joinToString(",")
            p[POSITION] = s.position
            p[SOLVED] = s.solved.sorted().joinToString(",")
            if (s.levelTwoPuzzle == null) p.remove(LEVEL_TWO_PUZZLE) else p[LEVEL_TWO_PUZZLE] = encodePuzzle(s.levelTwoPuzzle)
            p[LEVEL_TWO_COUNT] = s.levelTwoCount
            p[STREAK] = s.streak
            p[BEST] = s.bestStreak
            p[CLEARED] = s.showLevelCleared
        }
    }

    private fun <T> Preferences.need(key: Preferences.Key<T>): T =
        requireNotNull(this[key]) { "Saved progress is missing ${key.name}" }

    private fun String.toIntList(): List<Int> = if (isEmpty()) emptyList() else split(",").map { it.toInt() }

    companion object {
        private const val CURRENT_VERSION = 1
        private val VERSION = intPreferencesKey("version")
        private val LEVEL = stringPreferencesKey("level")
        private val UNLOCKED = booleanPreferencesKey("level_two_unlocked")
        private val SEED = longPreferencesKey("round_seed")
        private val REQUEUED = stringPreferencesKey("round_requeued")
        private val POSITION = intPreferencesKey("round_position")
        private val SOLVED = stringPreferencesKey("round_solved")
        private val LEVEL_TWO_PUZZLE = stringPreferencesKey("level_two_puzzle")
        private val LEVEL_TWO_COUNT = intPreferencesKey("level_two_count")
        private val STREAK = intPreferencesKey("streak")
        private val BEST = intPreferencesKey("best_streak")
        private val CLEARED = booleanPreferencesKey("level_one_cleared")

        /** "11,PLUS,15,26,B,UNITS" */
        fun encodePuzzle(p: Puzzle): String = listOf(p.a, p.op, p.b, p.c, p.gap, p.hidden ?: "-").joinToString(",")

        fun decodePuzzle(s: String): Puzzle {
            val f = s.split(",")
            require(f.size == 6) { "Bad puzzle '$s'" }
            return Puzzle(
                a = f[0].toInt(),
                op = Op.valueOf(f[1]),
                b = f[2].toInt(),
                c = f[3].toInt(),
                gap = Slot.valueOf(f[4]),
                hidden = if (f[5] == "-") null else Digit.valueOf(f[5]),
            )
        }
    }
}

// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.clip
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mathmeup.app.engine.Digit
import org.mathmeup.app.engine.Op
import org.mathmeup.app.engine.Puzzle
import org.mathmeup.app.engine.Slot
import org.mathmeup.app.game.GameState
import org.mathmeup.app.game.Level
import org.mathmeup.app.game.LevelOneRound
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Draws key states as PNGs in app/build/outputs/roborazzi on several screen sizes. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w390dp-h844dp-xxhdpi")
class GameScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    private val base = GameState(
        level = Level.ONE,
        levelTwoUnlocked = false,
        round = LevelOneRound.start(1).let { it.copy(solved = it.queue.take(87).toSet(), position = 87) },
        levelTwoPuzzle = Puzzle(11, Op.PLUS, 15, 26, Slot.B, Digit.UNITS),
        levelTwoCount = 12,
        picked = null,
        streak = 3,
        bestStreak = 14,
        showLevelCleared = false,
    )

    private fun shot(name: String, state: GameState, dark: Boolean) {
        compose.setContent { MathMeUpTheme(dark = dark) { GameContent(state, {}, {}, {}, {}) } }
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/$name.png")
    }

    @Test fun levelOneWaitingLight() = shot("level1_waiting_light", base, dark = false)
    @Test fun levelOneWaitingDark() = shot("level1_waiting_dark", base, dark = true)
    @Test fun levelTwoWrongLight() = shot("level2_wrong_light", base.copy(level = Level.TWO, levelTwoUnlocked = true, picked = 4, streak = 0), dark = false)
    @Test fun levelTwoRightDark() = shot("level2_right_dark", base.copy(level = Level.TWO, levelTwoUnlocked = true, picked = 5, streak = 4), dark = true)
    @Test fun clearedLight() = shot("cleared_light", base.copy(showLevelCleared = true, levelTwoUnlocked = true), dark = false)
    @Test fun clearedDark() = shot("cleared_dark", base.copy(showLevelCleared = true, levelTwoUnlocked = true), dark = true)

    @Test
    @Config(qualifiers = "w320dp-h568dp-xhdpi", fontScale = 1.3f)
    fun smallPhoneBigFont() = shot(
        "small_phone_big_font",
        base.copy(level = Level.TWO, levelTwoUnlocked = true, levelTwoPuzzle = Puzzle(88, Op.MINUS, 43, 45, Slot.B, Digit.UNITS)),
        dark = false,
    )

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land-xhdpi")
    fun tabletLandscape() = shot("tablet_landscape", base, dark = false)

    @Test fun levelOneRightLight() = shot("level1_right_light", base.copy(round = base.round, picked = base.round.current.answer, streak = 4), dark = false)

    @Test
    fun pickerLight() {
        compose.setContent {
            MathMeUpTheme(dark = false) {
                GameContent(base, {}, {}, {}, {})
                LevelPickerSheet(base, {}, {})
            }
        }
        compose.waitForIdle()
        captureScreenRoboImage("build/outputs/roborazzi/picker_light.png")
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land-xhdpi")
    fun tabletLandscapeDark() = shot(
        "tablet_landscape_dark",
        base.copy(level = Level.TWO, levelTwoUnlocked = true, picked = 5, streak = 9),
        dark = true,
    )

    @Test
    fun aboutLight() {
        compose.setContent {
            MathMeUpTheme(dark = false) {
                GameContent(base, {}, {}, {}, {})
                AboutSheet {}
            }
        }
        compose.waitForIdle()
        captureScreenRoboImage("build/outputs/roborazzi/about_light.png")
    }

    /** The launcher icon as phones crop it: full square, circle, and the themed (one-colour) version. */
    @Test
    fun launcherIcon() {
        compose.setContent {
            androidx.compose.foundation.layout.Row(
                androidx.compose.ui.Modifier.background(androidx.compose.ui.graphics.Color.White),
            ) {
                listOf(
                    androidx.compose.foundation.shape.RoundedCornerShape(0.dp),
                    androidx.compose.foundation.shape.CircleShape,
                ).forEach { shape ->
                    androidx.compose.foundation.layout.Box(
                        androidx.compose.ui.Modifier
                            .padding(8.dp)
                            .size(108.dp)
                            .clip(shape)
                            .background(Pastel.Butter),
                    ) {
                        androidx.compose.foundation.Image(
                            androidx.compose.ui.res.painterResource(org.mathmeup.app.R.drawable.ic_launcher_foreground),
                            null,
                        )
                    }
                }
                androidx.compose.foundation.layout.Box(
                    androidx.compose.ui.Modifier
                        .padding(8.dp)
                        .size(108.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(androidx.compose.ui.graphics.Color(0xFFDCE6F5)),
                ) {
                    androidx.compose.foundation.Image(
                        androidx.compose.ui.res.painterResource(org.mathmeup.app.R.drawable.ic_launcher_monochrome),
                        null,
                        colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(androidx.compose.ui.graphics.Color(0xFF1F3A5F)),
                    )
                }
            }
        }
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/launcher_icon.png")
    }
}

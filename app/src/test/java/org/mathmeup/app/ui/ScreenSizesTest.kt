// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 a-mayur

package org.mathmeup.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertTrue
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

/**
 * Phase 5: every screen size. Each test draws the widest puzzle (88 − 4_ = 45) and the Level 1
 * cleared card, saves a PNG in app/build/outputs/roborazzi/sizes, and checks that every key and
 * button lies fully on screen. Only the 130 % and 200 % text cases on small phones may scroll.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35])
class ScreenSizesTest {

    @get:Rule
    val compose = createComposeRule()

    private val playing = GameState(
        level = Level.TWO,
        levelTwoUnlocked = true,
        round = LevelOneRound.start(1),
        levelTwoPuzzle = Puzzle(88, Op.MINUS, 43, 45, Slot.B, Digit.UNITS),
        levelTwoCount = 123,
        picked = null,
        streak = 128,
        bestStreak = 330,
        showLevelCleared = false,
    )

    private fun SemanticsNodeInteraction.assertFullyOnScreen(what: String) {
        // Unclipped bounds: boundsInRoot is cut to what is visible, which hides overflow.
        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val node = fetchSemanticsNode()
        val b = Rect(node.positionInRoot, node.size.toSize())
        val inside = b.left >= root.left - 0.5f && b.top >= root.top - 0.5f && b.right <= root.right + 0.5f && b.bottom <= root.bottom + 0.5f
        assertTrue("$what is cut off: $b outside $root", inside)
    }

    private fun check(name: String, mayScroll: Boolean = false, dark: Boolean = false) {
        var state by mutableStateOf(playing)
        compose.setContent { MathMeUpTheme(dark = dark) { GameContent(state, {}, {}, {}, {}) } }
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/sizes/${name}_playing.png")
        (0..9).forEach { d ->
            val key = compose.onNodeWithContentDescription("Number $d")
            if (mayScroll) key.performScrollTo()
            key.assertFullyOnScreen("Key $d")
        }
        state = playing.copy(showLevelCleared = true)
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/sizes/${name}_cleared.png")
        listOf("Start level 2", "Not now").forEach { label ->
            val button = compose.onNodeWithText(label)
            if (mayScroll) button.performScrollTo()
            button.assertFullyOnScreen("Button $label")
        }
    }

    @Test @Config(qualifiers = "w320dp-h568dp-xhdpi") fun smallPhone() = check("small_320x568")
    @Test @Config(qualifiers = "w320dp-h568dp-xhdpi", fontScale = 1.3f) fun smallPhoneText130() = check("small_320x568_text130", mayScroll = true)
    @Test @Config(qualifiers = "w320dp-h568dp-xhdpi", fontScale = 2.0f) fun smallPhoneText200() = check("small_320x568_text200", mayScroll = true)
    @Test @Config(qualifiers = "w360dp-h640dp-xxhdpi") fun compactPhone() = check("phone_360x640")
    @Test @Config(qualifiers = "w360dp-h640dp-xxhdpi", fontScale = 2.0f) fun compactPhoneText200() = check("phone_360x640_text200", mayScroll = true)
    @Test @Config(qualifiers = "w390dp-h844dp-xxhdpi") fun standardPhone() = check("phone_390x844")
    @Test @Config(qualifiers = "w390dp-h844dp-xxhdpi", fontScale = 1.3f) fun standardPhoneText130() = check("phone_390x844_text130")
    @Test @Config(qualifiers = "w390dp-h844dp-xxhdpi", fontScale = 2.0f) fun standardPhoneText200() = check("phone_390x844_text200", mayScroll = true)
    @Test @Config(qualifiers = "w412dp-h915dp-xxhdpi") fun largePhoneDark() = check("phone_412x915_dark", dark = true)
    @Test @Config(qualifiers = "w844dp-h390dp-land-xxhdpi") fun phoneLandscape() = check("phone_844x390_land")
    @Test @Config(qualifiers = "w344dp-h882dp-xxhdpi") fun foldableFolded() = check("fold_344x882_folded")
    @Test @Config(qualifiers = "w673dp-h841dp-xhdpi") fun foldableOpen() = check("fold_673x841_open")
    @Test @Config(qualifiers = "w600dp-h960dp-xhdpi") fun tablet7Portrait() = check("tablet7_600x960")
    @Test @Config(qualifiers = "w960dp-h600dp-land-xhdpi") fun tablet7Landscape() = check("tablet7_960x600_land")
    @Test @Config(qualifiers = "w800dp-h1280dp-xhdpi") fun tablet10Portrait() = check("tablet10_800x1280")
    @Test @Config(qualifiers = "w1280dp-h800dp-land-xhdpi") fun tablet10LandscapeDark() = check("tablet10_1280x800_land_dark", dark = true)
}

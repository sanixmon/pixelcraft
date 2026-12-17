package com.app.pixelcraft

import android.content.Context
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.app.pixelcraft.presentation.PixelCraftUiState
import com.app.pixelcraft.presentation.components.EditorUndoStrip
import com.app.pixelcraft.ui.theme.PixelCraftEditorTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * First Compose UI test in the project. It runs on the JVM under Robolectric
 * (compose-ui-test-junit4 + robolectric are already testImplementation), so
 * the existing CI `testDebugUnitTest` step executes it — no emulator needed.
 *
 * EditorUndoStrip is the smallest state-driven editor component: two icon
 * buttons whose enabled state and callbacks come straight from UiState.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class EditorUndoStripTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val undoDescription: String get() = context.getString(R.string.ui_undo)
    private val redoDescription: String get() = context.getString(R.string.ui_redo)

    @Test
    fun undoAndRedoAreDisabledWhenHistoryIsEmpty() {
        composeRule.setContent {
            PixelCraftEditorTheme {
                EditorUndoStrip(
                    state = PixelCraftUiState(canUndo = false, canRedo = false),
                    onUndo = {},
                    onRedo = {}
                )
            }
        }

        composeRule.onNodeWithContentDescription(undoDescription).assertIsNotEnabled()
        composeRule.onNodeWithContentDescription(redoDescription).assertIsNotEnabled()
    }

    @Test
    fun undoClickInvokesCallbackWhenEnabled() {
        var undoClicks = 0
        composeRule.setContent {
            PixelCraftEditorTheme {
                EditorUndoStrip(
                    state = PixelCraftUiState(canUndo = true, canRedo = false),
                    onUndo = { undoClicks++ },
                    onRedo = {}
                )
            }
        }

        composeRule.onNodeWithContentDescription(undoDescription)
            .assertIsEnabled()
            .performClick()
        composeRule.onNodeWithContentDescription(redoDescription).assertIsNotEnabled()

        assertEquals(1, undoClicks)
    }

    @Test
    fun redoClickInvokesCallbackWhenEnabled() {
        var redoClicks = 0
        composeRule.setContent {
            PixelCraftEditorTheme {
                EditorUndoStrip(
                    state = PixelCraftUiState(canUndo = false, canRedo = true),
                    onUndo = {},
                    onRedo = { redoClicks++ }
                )
            }
        }

        composeRule.onNodeWithContentDescription(redoDescription)
            .assertIsEnabled()
            .performClick()
        composeRule.onNodeWithContentDescription(undoDescription).assertIsNotEnabled()

        assertEquals(1, redoClicks)
    }
}

/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.features.filelist

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import me.zhanghai.android.files.compose.theme.ExpressiveFilesTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Interaction tests for the secondary selection actions sheet. The rows use
 * the Material3 [ListItem] onClick overload (semantics + ripple for free
 * instead of a wrapping clickable), so tapping must both fire the action and
 * dismiss the sheet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SelectionOptionsSheetTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun selectAll_invokesCallbackAndDismisses() {
        var selected = false
        var dismissed = false
        composeRule.setContent {
            ExpressiveFilesTheme(dynamicColor = false) {
                SelectionOptionsSheet(
                    selectedCount = 3,
                    onDismiss = { dismissed = true },
                    onSelectAll = { selected = true },
                    onDeselectAll = {}
                )
            }
        }

        composeRule.onNodeWithText("Select all").assertIsDisplayed()
        composeRule.onNodeWithText("Select all").performClick()

        assertTrue(selected)
        assertTrue(dismissed)
    }

    @Test
    fun deselectAll_invokesCallbackAndDismisses() {
        var deselected = false
        var dismissed = false
        composeRule.setContent {
            ExpressiveFilesTheme(dynamicColor = false) {
                SelectionOptionsSheet(
                    selectedCount = 3,
                    onDismiss = { dismissed = true },
                    onSelectAll = {},
                    onDeselectAll = { deselected = true }
                )
            }
        }

        composeRule.onNodeWithText("Deselect all").performClick()

        assertTrue(deselected)
        assertTrue(dismissed)
    }
}

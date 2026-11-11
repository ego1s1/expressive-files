/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.features.filelist

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import me.zhanghai.android.files.compose.model.FileLayoutMode
import me.zhanghai.android.files.compose.theme.ExpressiveFilesTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Interaction tests for the view-options sheet. Its rows use the Material3
 * [ListItem] onClick overload, and actions dismiss the sheet after firing.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ListOptionsSheetTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(
        onSortClick: () -> Unit = {},
        onRefresh: () -> Unit = {},
        onSelectAll: () -> Unit = {},
        onToggleLayout: () -> Unit = {},
        onDismiss: () -> Unit = {}
    ) {
        composeRule.setContent {
            ExpressiveFilesTheme(dynamicColor = false) {
                ListOptionsSheet(
                    isGrid = false,
                    onDismiss = onDismiss,
                    onSortClick = onSortClick,
                    onRefresh = onRefresh,
                    onSelectAll = onSelectAll,
                    onToggleLayout = onToggleLayout
                )
            }
        }
    }

    @Test
    fun refresh_invokesCallbackAndDismisses() {
        var refreshed = false
        var dismissed = false
        setContent(
            onRefresh = { refreshed = true },
            onDismiss = { dismissed = true }
        )

        composeRule.onNodeWithText("Refresh").assertIsDisplayed()
        composeRule.onNodeWithText("Refresh").performClick()

        assertTrue(refreshed)
        assertTrue(dismissed)
    }

    @Test
    fun selectAll_invokesCallbackAndDismisses() {
        var selected = false
        var dismissed = false
        setContent(
            onSelectAll = { selected = true },
            onDismiss = { dismissed = true }
        )

        composeRule.onNodeWithText("Select all").performClick()

        assertTrue(selected)
        assertTrue(dismissed)
    }

    @Test
    fun toggleLayout_switchesBetweenListAndGridLabels() {
        var layout = FileLayoutMode.LIST
        setContent(onToggleLayout = {
            layout = if (layout == FileLayoutMode.LIST) FileLayoutMode.GRID else FileLayoutMode.LIST
        })

        composeRule.onNodeWithText("Switch to grid").performClick()

        assertEquals(FileLayoutMode.GRID, layout)
    }
}

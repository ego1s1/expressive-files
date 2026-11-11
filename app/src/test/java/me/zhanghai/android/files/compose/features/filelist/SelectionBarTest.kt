/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.features.filelist

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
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
 * Contract tests for the contextual selection bar: the count label must be
 * present and every icon-only action must invoke its callback. Complements
 * the row-level selection tests in [FileRowTest].
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SelectionBarTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(
        onClose: () -> Unit = {},
        onShare: () -> Unit = {},
        onDelete: () -> Unit = {},
        onMore: () -> Unit = {}
    ) {
        composeRule.setContent {
            ExpressiveFilesTheme(dynamicColor = false) {
                SelectionBar(
                    selectedCount = 3,
                    onClose = onClose,
                    onShare = onShare,
                    onDelete = onDelete,
                    onMore = onMore
                )
            }
        }
    }

    @Test
    fun countLabel_showsSelectedCount() {
        setContent()

        composeRule.onNodeWithText("3 selected").assertIsDisplayed()
    }

    @Test
    fun close_invokesCallback() {
        var closed = false
        setContent(onClose = { closed = true })

        composeRule.onNodeWithContentDescription("Exit selection mode").performClick()

        assertTrue(closed)
    }

    @Test
    fun share_invokesCallback() {
        var shared = false
        setContent(onShare = { shared = true })

        composeRule.onNodeWithContentDescription("Share selected items").performClick()

        assertTrue(shared)
    }

    @Test
    fun delete_invokesCallback() {
        var deleted = false
        setContent(onDelete = { deleted = true })

        composeRule.onNodeWithContentDescription("Delete selected items").performClick()

        assertTrue(deleted)
    }

    @Test
    fun more_invokesCallback() {
        var more = false
        setContent(onMore = { more = true })

        composeRule.onNodeWithContentDescription("More selection actions").performClick()

        assertTrue(more)
    }
}

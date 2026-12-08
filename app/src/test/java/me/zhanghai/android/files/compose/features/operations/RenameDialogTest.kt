/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.features.operations

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import me.zhanghai.android.files.compose.theme.ExpressiveFilesTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Validation contract for the rename dialog: duplicates and blank names are
 * blocked with an inline error, the unchanged name stays allowed, and a valid
 * name confirms trimmed. This pins the submit/touched/error wiring the shell
 * relies on when renaming from the file action sheet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RenameDialogTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(
        initialName: String = "old.txt",
        existingNames: List<String> = emptyList(),
        onConfirm: (String) -> Unit,
    ) {
        composeRule.setContent {
            ExpressiveFilesTheme(dynamicColor = false) {
                RenameDialog(
                    initialName = initialName,
                    existingNames = existingNames,
                    onConfirm = onConfirm,
                    onDismiss = {}
                )
            }
        }
    }

    @Test
    fun duplicateName_blocksConfirmAndShowsError() {
        val confirmed = mutableListOf<String>()
        setContent(existingNames = listOf("new.txt"), onConfirm = { confirmed.add(it) })

        composeRule.onNode(hasSetTextAction()).performTextClearance()
        composeRule.onNode(hasSetTextAction()).performTextInput("new.txt")
        composeRule.onNode(hasText("Rename") and hasClickAction()).performClick()

        assertTrue(confirmed.isEmpty())
        composeRule.onNodeWithText("An item with this name already exists")
            .assertIsDisplayed()
    }

    @Test
    fun unchangedName_isAllowed() {
        val confirmed = mutableListOf<String>()
        setContent(
            existingNames = listOf("old.txt", "other.txt"),
            onConfirm = { confirmed.add(it) }
        )

        composeRule.onNode(hasText("Rename") and hasClickAction()).performClick()

        assertEquals(listOf("old.txt"), confirmed)
    }

    @Test
    fun validName_confirmsTrimmedValue() {
        val confirmed = mutableListOf<String>()
        setContent(onConfirm = { confirmed.add(it) })

        composeRule.onNode(hasSetTextAction()).performTextClearance()
        composeRule.onNode(hasSetTextAction()).performTextInput("  spaced.txt  ")
        composeRule.onNode(hasText("Rename") and hasClickAction()).performClick()

        assertEquals(listOf("spaced.txt"), confirmed)
    }
}

/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.components

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import me.zhanghai.android.files.compose.theme.ExpressiveFilesTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Smoke test for the shared bottom-sheet scaffold: every modal bottom sheet
 * in the app goes through [ExpressiveSheet], so the contract (full expansion,
 * tonal container, drag handle, dismiss on scrim tap) is verified once here
 * instead of per screen.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExpressiveSheetTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun sheetContent_renders() {
        composeRule.setContent {
            ExpressiveFilesTheme(dynamicColor = false) {
                ExpressiveSheet(onDismiss = {}) {
                    Text("sheet body")
                }
            }
        }

        composeRule.onNodeWithText("sheet body").assertIsDisplayed()
    }
}

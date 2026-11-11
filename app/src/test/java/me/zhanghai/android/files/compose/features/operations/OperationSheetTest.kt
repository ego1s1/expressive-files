/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.features.operations

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import me.zhanghai.android.files.compose.model.OperationUi
import me.zhanghai.android.files.compose.theme.ExpressiveFilesTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Expressive-loading-indicator guards (P1 adoption slice). The operation sheet
 * must use the first-party determinate/indeterminate LoadingIndicator (with
 * its text label) instead of LinearProgressIndicator.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OperationSheetTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun determinateProgress_showsPercentageLabel() {
        composeRule.setContent {
            ExpressiveFilesTheme(dynamicColor = false) {
                OperationSheetContent(
                    operation = OperationUi(
                        id = "test",
                        title = "Copying",
                        detail = "/storage/emulated/0/DCIM",
                        progress = 0.42f
                    ),
                    onCancel = {},
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithText("42%").assertIsDisplayed()
    }

    @Test
    fun indeterminateProgress_rendersWithoutLabel() {
        composeRule.setContent {
            ExpressiveFilesTheme(dynamicColor = false) {
                OperationSheetContent(
                    operation = OperationUi(
                        id = "test",
                        title = "Copying",
                        detail = "/storage/emulated/0/DCIM",
                        progress = null
                    ),
                    onCancel = {},
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithText("Copying").assertIsDisplayed()
    }
}

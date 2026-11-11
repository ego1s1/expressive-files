/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.features.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import me.zhanghai.android.files.compose.model.SettingsItemKind
import me.zhanghai.android.files.compose.model.SettingsItemUi
import me.zhanghai.android.files.compose.model.SettingsSectionUi
import me.zhanghai.android.files.compose.model.SettingsUiState
import me.zhanghai.android.files.compose.theme.ExpressiveFilesTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Single-source-of-truth guard for settings search: filtering lives in
 * `SettingsStateBuilder.build()` (title, summary and value label) and the
 * screen renders the state as received. A second screen-level pass used to
 * match title/summary only, silently dropping value-label-only matches so a
 * valid query showed "no settings found".
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SettingsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun state() = SettingsUiState(
        sections = listOf(
            SettingsSectionUi(
                id = "appearance",
                title = "Appearance",
                items = listOf(
                    SettingsItemUi(
                        key = "theme",
                        title = "Theme",
                        kind = SettingsItemKind.ACTION,
                        valueLabel = "zzz-unique-follow-system"
                    )
                )
            )
        ),
        query = "zzz-unique"
    )

    @Test
    fun valueLabelMatch_isNotDroppedByScreen() {
        composeRule.setContent {
            ExpressiveFilesTheme(dynamicColor = false) {
                SettingsScreen(
                    state = state(),
                    onQueryChange = {},
                    onItemClick = {},
                    onChoiceSelected = { _, _ -> },
                    onAbout = {}
                )
            }
        }

        composeRule.onNodeWithText("Theme").assertIsDisplayed()
        composeRule.onNodeWithText("zzz-unique-follow-system").assertIsDisplayed()
    }
}

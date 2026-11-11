/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.features.navigation

import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import me.zhanghai.android.files.compose.model.DrawerEntryUi
import me.zhanghai.android.files.compose.model.DrawerSectionUi
import me.zhanghai.android.files.compose.model.NavigationUiState
import me.zhanghai.android.files.compose.theme.ExpressiveFilesTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Selection-contract guard for the locations hub: the current destination must
 * be exposed as selected semantics (and a tonal container), not only as
 * identical rows. `NavigationStateBuilder` computes `selected` but
 * `LocationsScreen` used to ignore it entirely.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LocationsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun state() = NavigationUiState(
        sections = listOf(
            DrawerSectionUi(
                id = "storages",
                title = "Storage",
                entries = listOf(
                    DrawerEntryUi(id = "/storage/emulated/0", title = "Internal storage"),
                    DrawerEntryUi(
                        id = "/storage/sdcard",
                        title = "SD card",
                        selected = true
                    )
                )
            )
        )
    )

    @Test
    fun selectedEntry_exposesSelectedSemantics() {
        composeRule.setContent {
            ExpressiveFilesTheme(dynamicColor = false) {
                LocationsScreen(state = state(), onEntryClick = {})
            }
        }

        composeRule.onNodeWithText("SD card").assertIsSelected()
    }

    @Test
    fun unselectedEntry_isNotSelected() {
        composeRule.setContent {
            ExpressiveFilesTheme(dynamicColor = false) {
                LocationsScreen(state = state(), onEntryClick = {})
            }
        }

        composeRule.onNodeWithText("Internal storage").assertIsNotSelected()
    }

    @Test
    fun clickingEntry_invokesCallbackWithEntry() {
        var clicked: DrawerEntryUi? = null
        composeRule.setContent {
            ExpressiveFilesTheme(dynamicColor = false) {
                LocationsScreen(state = state(), onEntryClick = { clicked = it })
            }
        }

        composeRule.onNodeWithText("SD card").performClick()

        assertEquals("/storage/sdcard", clicked?.id)
    }
}

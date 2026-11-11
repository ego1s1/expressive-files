/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.features.properties

import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import me.zhanghai.android.files.compose.model.PropertiesUiState
import me.zhanghai.android.files.compose.model.PropertyRowUi
import me.zhanghai.android.files.compose.model.PropertySectionUi
import me.zhanghai.android.files.compose.theme.ExpressiveFilesTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tab contract for the properties browser: tapping a tab reports its index
 * and an out-of-range selection coerces instead of crashing. The shell holds
 * the index per file, so this pins the component side of that wiring.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PropertiesScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun twoTabState(selectedTab: Int = 0) = PropertiesUiState(
        title = "report.pdf",
        tabTitles = listOf("General", "Permissions"),
        selectedTab = selectedTab,
        sections = listOf(
            PropertySectionUi(
                title = "Details",
                rows = listOf(PropertyRowUi(label = "Size", value = "1.4 MB"))
            )
        )
    )

    @Test
    fun tappingSecondTab_reportsItsIndex() {
        var selected = -1
        composeRule.setContent {
            ExpressiveFilesTheme(dynamicColor = false) {
                PropertiesScreen(
                    state = twoTabState(),
                    onTabSelected = { selected = it },
                    onCopy = {},
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithText("Permissions").performClick()

        assertEquals(1, selected)
    }

    @Test
    fun outOfRangeSelection_coercesToLastTab() {
        composeRule.setContent {
            ExpressiveFilesTheme(dynamicColor = false) {
                PropertiesScreen(
                    state = twoTabState(selectedTab = 99),
                    onTabSelected = {},
                    onCopy = {},
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithText("Permissions").assertIsSelected()
        composeRule.onNodeWithText("General").assertIsNotSelected()
    }
}

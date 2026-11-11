/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Back-press priority guards (NavHost prep P0 slice). The predictive and
 * fallback handlers share this order; pinning it here keeps routing testable
 * without a device and gives a future navigation graph a specified contract.
 */
class BackNavigationTest {

    private fun resolve(
        route: String = ROUTE_FILES,
        hasTextEditor: Boolean = false,
        hasImageViewer: Boolean = false,
        hasProperties: Boolean = false,
        hasSelection: Boolean = false,
        canNavigateUp: Boolean = false
    ) = resolveBackDestination(
        hasTextEditor = hasTextEditor,
        hasImageViewer = hasImageViewer,
        hasProperties = hasProperties,
        route = route,
        hasSelection = hasSelection,
        canNavigateUp = canNavigateUp
    )

    @Test
    fun overlaysBeatEverything() {
        assertEquals(
            BackDestination.TEXT_EDITOR,
            resolve(route = ROUTE_SEARCH, hasTextEditor = true, hasSelection = true)
        )
        assertEquals(
            BackDestination.IMAGE_VIEWER,
            resolve(hasImageViewer = true, hasProperties = true, hasSelection = true)
        )
        assertEquals(
            BackDestination.PROPERTIES,
            resolve(route = ROUTE_SETTINGS, hasProperties = true)
        )
    }

    @Test
    fun searchBeatsSelectionAndRoutes() {
        assertEquals(BackDestination.SEARCH, resolve(route = ROUTE_SEARCH))
        assertEquals(
            BackDestination.SEARCH,
            resolve(route = ROUTE_SEARCH, hasSelection = true, canNavigateUp = true)
        )
    }

    @Test
    fun selectionClearsBeforeNavigating() {
        assertEquals(BackDestination.SELECTION, resolve(hasSelection = true))
        assertEquals(
            BackDestination.SELECTION,
            resolve(route = ROUTE_LOCATIONS, hasSelection = true, canNavigateUp = true)
        )
    }

    @Test
    fun aboutAndSubRoutesReturnToSettings() {
        assertEquals(BackDestination.SETTINGS_HOME, resolve(route = ROUTE_ABOUT))
        assertEquals(
            BackDestination.SETTINGS_HOME,
            resolve(route = ROUTE_SETTINGS_STORAGES, canNavigateUp = true)
        )
        assertEquals(
            BackDestination.SETTINGS_HOME,
            resolve(route = ROUTE_SETTINGS_BOOKMARKS)
        )
        assertEquals(
            BackDestination.SETTINGS_HOME,
            resolve(route = ROUTE_SETTINGS_STANDARD_DIRS)
        )
    }

    @Test
    fun otherRoutesReturnToFiles() {
        assertEquals(BackDestination.FILES_HOME, resolve(route = ROUTE_LOCATIONS))
        assertEquals(BackDestination.FILES_HOME, resolve(route = ROUTE_SETTINGS))
    }

    @Test
    fun filesRouteNavigatesUpOrDoesNothing() {
        assertEquals(BackDestination.FOLDER_UP, resolve(canNavigateUp = true))
        assertEquals(BackDestination.NONE, resolve())
    }
}

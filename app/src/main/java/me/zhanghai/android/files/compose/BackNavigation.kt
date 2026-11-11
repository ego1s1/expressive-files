/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose

internal const val ROUTE_FILES = "files"
internal const val ROUTE_SETTINGS = "settings"
internal const val ROUTE_SETTINGS_STORAGES = "settings/storages"
internal const val ROUTE_SETTINGS_BOOKMARKS = "settings/bookmarks"
internal const val ROUTE_SETTINGS_STANDARD_DIRS = "settings/standard-dirs"
internal const val ROUTE_ABOUT = "about"
internal const val ROUTE_LOCATIONS = "locations"
internal const val ROUTE_SEARCH = "search"

internal val SettingsSubRoutes = setOf(
    ROUTE_SETTINGS_STORAGES,
    ROUTE_SETTINGS_BOOKMARKS,
    ROUTE_SETTINGS_STANDARD_DIRS
)

/**
 * What a back press should do, in priority order. Mirrors the two back
 * handlers in [ExpressiveFilesApp] (predictive + fallback); extracting the
 * decision keeps routing testable without a device and is the seam a future
 * navigation-compose graph would implement.
 */
internal enum class BackDestination {
    /** Dismiss the text editor (or its discard confirmation when dirty). */
    TEXT_EDITOR,

    /** Dismiss the image viewer. */
    IMAGE_VIEWER,

    /** Dismiss the properties screen. */
    PROPERTIES,

    /** Leave search and return to the file list. */
    SEARCH,

    /** Clear the file selection. */
    SELECTION,

    /** About and settings sub-screens return to settings. */
    SETTINGS_HOME,

    /** Any other non-files route returns to the file list. */
    FILES_HOME,

    /** Navigate up one folder. */
    FOLDER_UP,

    /** Nothing to handle; let the system take the back press. */
    NONE
}

/**
 * Resolves a back press to a [BackDestination].
 *
 * Priority matches the handlers: viewer/property overlays first, then search,
 * then selection, then sub-routes, then the file list, then folder-up, and
 * finally nothing. The predictive handler only runs with an empty selection,
 * so callers gate [hasSelection] the same way before consulting this.
 */
internal fun resolveBackDestination(
    hasTextEditor: Boolean,
    hasImageViewer: Boolean,
    hasProperties: Boolean,
    route: String,
    hasSelection: Boolean,
    canNavigateUp: Boolean
): BackDestination = when {
    hasTextEditor -> BackDestination.TEXT_EDITOR
    hasImageViewer -> BackDestination.IMAGE_VIEWER
    hasProperties -> BackDestination.PROPERTIES
    route == ROUTE_SEARCH -> BackDestination.SEARCH
    hasSelection -> BackDestination.SELECTION
    route == ROUTE_ABOUT || route in SettingsSubRoutes -> BackDestination.SETTINGS_HOME
    route != ROUTE_FILES -> BackDestination.FILES_HOME
    canNavigateUp -> BackDestination.FOLDER_UP
    else -> BackDestination.NONE
}

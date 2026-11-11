/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.state

import android.content.Context
import java8.nio.file.Path
import me.zhanghai.android.files.compose.model.SettingsSectionUi
import me.zhanghai.android.files.compose.model.SettingsUiState
import me.zhanghai.android.files.settings.Settings

/**
 * Top-level settings-state helpers shared by the settings host.
 */

/** Puts [path] as the default folder, keeping the previous value on failure. */
fun putDefaultDirectory(path: Path) {
    runCatching { Settings.FILE_LIST_DEFAULT_DIRECTORY.putValue(path) }
}

internal fun SettingsSectionUi.filter(query: String): SettingsSectionUi {
    if (query.isBlank()) {
        return this
    }
    return copy(
        items = items.filter { item ->
            item.title.contains(query, ignoreCase = true) ||
                item.summary?.contains(query, ignoreCase = true) == true ||
                item.valueLabel?.contains(query, ignoreCase = true) == true
        }
    )
}

internal fun <T> readSetting(block: () -> T): T? =
    runCatching { block() }.getOrNull()

/** Convenience alias for call sites that use function naming rather than the object. */
fun buildSettingsUiState(context: Context, query: String = ""): SettingsUiState =
    SettingsStateBuilder.build(context, query)

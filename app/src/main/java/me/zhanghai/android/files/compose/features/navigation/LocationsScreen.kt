/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.features.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import me.zhanghai.android.files.R
import me.zhanghai.android.files.compose.model.DrawerEntryUi
import me.zhanghai.android.files.compose.model.DrawerSectionUi
import me.zhanghai.android.files.compose.model.NavigationUiState
import me.zhanghai.android.files.compose.theme.ExpressiveFilesPreview

/**
 * Storage and bookmark hub. This replaces the drawer's shortcut sections now that global
 * navigation lives in [BottomPillNav].
 */
@Composable
fun LocationsScreen(
    state: NavigationUiState,
    onEntryClick: (DrawerEntryUi) -> Unit,
    modifier: Modifier = Modifier
) {
    val sections = remember(state.sections) {
        state.sections.filter { it.id != "more" }
    }
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(Modifier.fillMaxSize()) {
            LocationsHeader()
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 112.dp)
            ) {
                sections.forEach { section ->
                    if (!section.title.isNullOrBlank()) {
                        item(key = "header/${section.id}", contentType = "header") {
                            SectionLabel(section.title)
                        }
                    }
                    items(
                        items = section.entries,
                        key = { "${section.id}/${it.id}" },
                        contentType = { "entry" }
                    ) { entry ->
                        LocationRow(entry = entry, onClick = { onEntryClick(entry) })
                    }
                    item(key = "gap/${section.id}", contentType = "gap") {
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationsHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .heightIn(min = 112.dp)
            .padding(start = 24.dp, end = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.compose_locations),
                style = MaterialTheme.typography.headlineLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.compose_storages_and_bookmarks),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(start = 8.dp, top = 16.dp, bottom = 4.dp),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun LocationRow(
    entry: DrawerEntryUi,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val containerColor = if (entry.selected) {
        colorScheme.secondaryContainer
    } else {
        colorScheme.surfaceContainer
    }
    val contentColor = if (entry.selected) {
        colorScheme.onSecondaryContainer
    } else {
        colorScheme.onSurface
    }
    val secondaryContentColor = if (entry.selected) {
        colorScheme.onSecondaryContainer
    } else {
        colorScheme.onSurfaceVariant
    }
    ListItem(
        onClick = onClick,
        content = {
            Text(
                text = entry.title,
                color = contentColor
            )
        },
        supportingContent = entry.subtitle?.let { subtitle ->
            {
                Text(
                    subtitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = secondaryContentColor
                )
            }
        },
        leadingContent = {
            if (entry.iconRes != 0) {
                Icon(
                    painter = painterResource(entry.iconRes),
                    contentDescription = null
                )
            }
        },
        colors = ListItemDefaults.colors(
            containerColor = containerColor
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(MaterialTheme.shapes.medium)
            .semantics { selected = entry.selected }
    )
}

@Preview(name = "Locations - storages", showBackground = true)
@Composable
private fun LocationsScreenPreview() {
    ExpressiveFilesPreview {
        LocationsScreen(
            state = NavigationUiState(
                sections = listOf(
                    DrawerSectionUi(
                        id = "storages",
                        title = "Storage",
                        entries = listOf(
                            DrawerEntryUi(
                                id = "/storage/emulated/0",
                                title = "Internal storage",
                                selected = true
                            ),
                            DrawerEntryUi(
                                id = "/storage/sdcard",
                                title = "SD card"
                            )
                        )
                    )
                )
            ),
            onEntryClick = {}
        )
    }
}


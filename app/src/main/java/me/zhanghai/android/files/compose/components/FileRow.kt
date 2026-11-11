/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.Coil
import coil.compose.AsyncImage
import me.zhanghai.android.files.R
import me.zhanghai.android.files.coil.ThumbnailPath
import me.zhanghai.android.files.compose.model.FileEntryUi

private const val LIST_ROW_HEIGHT_DP = 72
private const val LIST_ICON_SIZE_DP = 40

/**
 * A single list-mode row for [entry].
 *
 * Shared by the file list and search results; lives in `components` so no
 * feature package depends on another. The row is intentionally dumb: selection,
 * opening and menus are all driven by the caller.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileRow(
    entry: FileEntryUi,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlightQuery: String? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val containerColor = if (entry.isSelected) {
        colorScheme.secondaryContainer
    } else {
        Color.Transparent
    }
    val titleColor = if (entry.isSelected) {
        colorScheme.onSecondaryContainer
    } else {
        colorScheme.onSurface
    }
    val title: AnnotatedString = remember(entry.name, highlightQuery) {
        val query = highlightQuery
        if (query.isNullOrEmpty()) {
            AnnotatedString(entry.name)
        } else {
            highlightMatches(
                entry.name,
                query,
                SpanStyle(
                    fontWeight = FontWeight.Bold,
                    background = colorScheme.secondaryContainer
                )
            )
        }
    }
    val supportingColor = if (entry.isSelected) {
        colorScheme.onSecondaryContainer
    } else {
        colorScheme.onSurfaceVariant
    }
    val trailingColor = if (entry.isSelected) {
        colorScheme.onSecondaryContainer
    } else {
        colorScheme.onSurfaceVariant
    }
    val supportingText = entry.supportingText
    val badgeText = entry.badgeText

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = LIST_ROW_HEIGHT_DP.dp)
            .background(containerColor)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
                onLongClickLabel = stringResource(R.string.compose_select_item),
                role = Role.Button
            )
            .semantics { selected = entry.isSelected }
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FileEntryIcon(
            entry = entry,
            modifier = Modifier.size(LIST_ICON_SIZE_DP.dp)
        )
        Spacer(Modifier.width(16.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    color = titleColor,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (badgeText != null) {
                    Spacer(Modifier.width(8.dp))
                    TypeBadge(text = badgeText, selected = entry.isSelected)
                }
            }
            if (!supportingText.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = supportingText,
                    color = supportingColor,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (entry.isSelected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = colorScheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(4.dp))
        IconButton(
            onClick = onMenuClick,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = stringResource(
                    R.string.compose_more_options_for,
                    entry.name
                ),
                tint = trailingColor
            )
        }
    }
}

/**
 * Loads the model-provided thumbnail with Coil, falling back to the file-type icon.
 *
 * When [entry.thumbnailKey] is null (directories, unsupported types) the icon renders
 * directly, exactly as before. Otherwise Coil loads a [ThumbnailPath] wrapper through
 * the app singleton (see `initializeCoil`), whose `ThumbnailPathFetcher` resolves the
 * path back into the shared `PathAttributesFetcher` pipeline — so Compose serves the
 * same app icons, video frames and PDF pages as the legacy list. The same icon is
 * used as both placeholder and error fallback, so a failed load renders exactly the
 * icon UI. The icon is decorative: the entry name right next to it is the
 * accessible label.
 */
@Composable
internal fun FileEntryIcon(
    entry: FileEntryUi,
    modifier: Modifier = Modifier
) {
    val iconRes = when {
        entry.iconRes != 0 -> entry.iconRes
        entry.isDirectory -> R.drawable.file_directory_icon
        else -> R.drawable.file_generic_icon
    }
    val fallback = painterResource(iconRes)
    val thumbnailKey = entry.thumbnailKey
    if (thumbnailKey == null) {
        Image(
            painter = fallback,
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Fit
        )
    } else {
        AsyncImage(
            // Wrapped model so only ThumbnailPathFetcher claims it; the app
            // singleton carries the registered fetchers. Placeholder and error
            // both fall back to the icon, so a failed load renders exactly
            // today's icon UI.
            model = ThumbnailPath(thumbnailKey),
            imageLoader = Coil.imageLoader(LocalContext.current),
            contentDescription = null,
            modifier = modifier,
            placeholder = fallback,
            error = fallback,
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun TypeBadge(
    text: String,
    selected: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    val containerColor = if (selected) {
        colorScheme.onSecondaryContainer.copy(alpha = 0.12f)
    } else {
        colorScheme.surfaceContainerHighest
    }
    val contentColor = if (selected) {
        colorScheme.onSecondaryContainer
    } else {
        colorScheme.onSurfaceVariant
    }
    Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = containerColor,
        contentColor = contentColor
    ) {
        Box(
            modifier = Modifier
                .heightIn(min = 18.dp)
                .padding(horizontal = 6.dp, vertical = 1.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
    }
}

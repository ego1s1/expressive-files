/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.state

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList

/**
 * Bounded snapshot stack backing the folder-up back-gesture preview.
 *
 * The preview needs the last parent listing, but every descend (including
 * sideways moves) pushes a snapshot and only `navigateUp` pops, so an
 * unbounded list grows without limit on long sessions. The cap keeps the
 * common back-gesture depth while bounding memory; callers keep using
 * [push]/[pop]/[peek] and stay oblivious to eviction.
 */
class SnapshotHistory<T>(private val maxSize: Int = MAX_SNAPSHOTS) {
    val snapshots: SnapshotStateList<T> = mutableStateListOf()

    val size: Int get() = snapshots.size

    fun push(snapshot: T) {
        snapshots.add(snapshot)
        while (snapshots.size > maxSize) {
            snapshots.removeAt(0)
        }
    }

    fun pop() {
        if (snapshots.isNotEmpty()) {
            snapshots.removeAt(snapshots.lastIndex)
        }
    }

    fun peek(): T? = snapshots.lastOrNull()

    fun clear() {
        snapshots.clear()
    }

    companion object {
        const val MAX_SNAPSHOTS = 20
    }
}

/**
 * Whether opening [targetPath] should push the current listing onto [history].
 * Reopening the folder already on screen must not consume a back gesture with
 * a no-op preview of the same list.
 */
fun shouldPushSnapshot(currentPath: String?, targetPath: String): Boolean =
    currentPath != targetPath

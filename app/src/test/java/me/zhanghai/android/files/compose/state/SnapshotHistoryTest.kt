/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.state

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression guards for the bounded folder-up snapshot stack. Unbounded
 * growth leaked one retained [me.zhanghai.android.files.compose.model.FileListUiState]
 * per descend (including sideways moves that never pop); the cap keeps the
 * gesture preview while bounding memory on long sessions.
 */
class SnapshotHistoryTest {

    @Test
    fun pushThenPeek_returnsLast() {
        val history = SnapshotHistory<String>()
        history.push("a")
        history.push("b")
        assertEquals("b", history.peek())
        assertEquals(2, history.size)
    }

    @Test
    fun pop_removesLastAndEmptyPopIsNoop() {
        val history = SnapshotHistory<String>()
        history.pop()
        history.push("a")
        history.push("b")
        history.pop()
        assertEquals("a", history.peek())
        history.pop()
        assertNull(history.peek())
        assertEquals(0, history.size)
        history.pop()
        assertEquals(0, history.size)
    }

    @Test
    fun pushBeyondMax_evictsOldest() {
        val history = SnapshotHistory<Int>(maxSize = 3)
        history.push(1)
        history.push(2)
        history.push(3)
        history.push(4)
        assertEquals(3, history.size)
        assertEquals(listOf(2, 3, 4), history.snapshots.toList())
        assertEquals(4, history.peek())
    }

    @Test
    fun defaultMax_matchesContract() {
        assertEquals(20, SnapshotHistory.MAX_SNAPSHOTS)
        val history = SnapshotHistory<Int>()
        repeat(SnapshotHistory.MAX_SNAPSHOTS + 5) { history.push(it) }
        assertEquals(SnapshotHistory.MAX_SNAPSHOTS, history.size)
        assertEquals(
            (5 until SnapshotHistory.MAX_SNAPSHOTS + 5).toList(),
            history.snapshots.toList()
        )
    }

    @Test
    fun clear_emptiesHistory() {
        val history = SnapshotHistory<String>()
        history.push("a")
        history.clear()
        assertNull(history.peek())
        assertEquals(0, history.size)
    }

    @Test
    fun shouldPushSnapshot_skipsReopeningCurrentFolder() {
        assertFalse(shouldPushSnapshot("/storage/emulated/0/Download", "/storage/emulated/0/Download"))
    }

    @Test
    fun shouldPushSnapshot_allowsDescendAndFirstOpen() {
        assertTrue(shouldPushSnapshot("/storage/emulated/0", "/storage/emulated/0/Download"))
        assertTrue(shouldPushSnapshot(null, "/storage/emulated/0"))
    }
}

/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.state

import androidx.test.core.app.ApplicationProvider
import me.zhanghai.android.files.filelist.BreadcrumbData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Forward trail history left behind by `navigateUp` must never be presented as the
 * current path: only the trail up to and including the selected folder is mapped.
 *
 * Uses a fake [Path] because the `java8.nio` backport requires an installed filesystem
 * provider, which is only available on a device.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BreadcrumbMapperTest {

    private val context get() = ApplicationProvider.getApplicationContext<android.content.Context>()

    private val root = FakeTestPath("/storage/emulated/0")
    private val android = FakeTestPath("/storage/emulated/0/Android")
    private val data = FakeTestPath("/storage/emulated/0/Android/data")

    private fun data(selectedIndex: Int) = BreadcrumbData(
        paths = listOf(root, android, data),
        nameProducers = listOf(
            { _ -> "Internal storage" },
            { _ -> "Android" },
            { _ -> "data" }
        ),
        selectedIndex = selectedIndex
    )

    @Test
    fun fullSelection_mapsWholeTrailWithCurrentLast() {
        val crumbs = data(selectedIndex = 2).toBreadcrumbUi(context, data)

        assertEquals(listOf("Internal storage", "Android", "data"), crumbs.map { it.label })
        assertEquals(listOf(false, false, true), crumbs.map { it.isCurrent })
    }

    @Test
    fun afterNavigateUpToRoot_forwardHistoryIsDropped() {
        val crumbs = data(selectedIndex = 0).toBreadcrumbUi(context, root)

        assertEquals(listOf("Internal storage"), crumbs.map { it.label })
        assertTrue(crumbs.single().isCurrent)
    }

    @Test
    fun afterOneNavigateUp_trailEndsAtCurrent() {
        val crumbs = data(selectedIndex = 1).toBreadcrumbUi(context, android)

        assertEquals(listOf("Internal storage", "Android"), crumbs.map { it.label })
        assertEquals(listOf(false, true), crumbs.map { it.isCurrent })
    }

    @Test
    fun outOfRangeSelection_fallsBackToCurrentPath() {
        val crumbs = data(selectedIndex = 99).toBreadcrumbUi(context, android)

        assertEquals(listOf("Internal storage", "Android"), crumbs.map { it.label })
        assertEquals(listOf(false, true), crumbs.map { it.isCurrent })
    }

    @Test
    fun emptyTrail_mapsToNothing() {
        val crumbs = BreadcrumbData(emptyList(), emptyList(), 0)
            .toBreadcrumbUi(context, root)

        assertTrue(crumbs.isEmpty())
    }
}

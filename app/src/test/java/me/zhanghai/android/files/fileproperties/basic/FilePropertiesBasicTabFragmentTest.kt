/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.fileproperties.basic

import kotlinx.coroutines.Dispatchers
import me.zhanghai.android.files.util.CoroutineDispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Dispatcher-injection guard for the properties directory walk (non-VM
 * dispatcher P0 slice). The fragment cannot take constructor parameters, so
 * the holder is a mutable property defaulting to the real dispatchers; the
 * inner `runBlocking(Dispatchers.Main.immediate)` progress hop is intentionally
 * not injected (progress must land on Main while keeping the job alive).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FilePropertiesBasicTabFragmentTest {

    @Test
    fun defaults_matchRealDispatchers() {
        val fragment = FilePropertiesBasicTabFragment()
        assertEquals(Dispatchers.IO, fragment.dispatchers.io)
    }

    @Test
    fun customDispatchers_areRetained() {
        val fragment = FilePropertiesBasicTabFragment()
        val custom = CoroutineDispatchers(
            io = Dispatchers.Unconfined,
            default = Dispatchers.Unconfined,
            main = Dispatchers.Unconfined
        )
        fragment.dispatchers = custom
        assertSame(custom, fragment.dispatchers)
    }
}

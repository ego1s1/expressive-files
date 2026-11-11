/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.util

import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Regression guards for injectable coroutine dispatchers (DI/testability P0).
 * The defaults must preserve production behavior; tests inject a holder backed
 * by [Dispatchers.Unconfined] instead of touching the real dispatchers.
 */
class CoroutineDispatchersTest {

    @Test
    fun defaults_matchRealDispatchers() {
        val dispatchers = CoroutineDispatchers()
        assertEquals(Dispatchers.IO, dispatchers.io)
        assertEquals(Dispatchers.Default, dispatchers.default)
        assertEquals(Dispatchers.Main, dispatchers.main)
    }

    @Test
    fun copy_preservesUnsetFields() {
        val custom = CoroutineDispatchers().copy(io = Dispatchers.Unconfined)
        assertEquals(Dispatchers.Unconfined, custom.io)
        assertEquals(Dispatchers.Default, custom.default)
        assertEquals(Dispatchers.Main, custom.main)
    }
}

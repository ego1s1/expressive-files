/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.util

import android.content.Context
import android.view.View
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/**
 * Structured-concurrency guard for fire-and-forget view animations
 * (non-VM dispatcher P0 slice). [View.launchAnimation] binds the job to the
 * view's lifecycle when it has one instead of leaking it into [GlobalScope];
 * views without a lifecycle owner keep the old behavior, pinned here.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ViewExtensionsTest {

    @Test
    fun launchAnimation_withoutOwner_runsToCompletion() {
        val view = View(ApplicationProvider.getApplicationContext<Context>())
        var ran = false
        val job = view.launchAnimation { ran = true }

        ShadowLooper.idleMainLooper()

        assertTrue(job.isCompleted)
        assertTrue(ran)
    }
}

/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.viewer.text

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.Dispatchers
import me.zhanghai.android.files.compose.state.FakeTestPath
import me.zhanghai.android.files.util.ActionState
import me.zhanghai.android.files.util.CoroutineDispatchers
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/**
 * Coroutine-misuse regression guards (DI/testability P0 slice).
 * `finishWritingFile()` was a fire-and-forget `viewModelScope.launch` around a
 * trivial state reset, which deferred the reset and let a failed `check()`
 * crash the whole scope instead of failing fast. It is now synchronous.
 *
 * Uses shared fakes because the `java8.nio` backport requires an installed
 * filesystem provider, which is only available on a device.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TextEditorViewModelTest {

    private fun viewModel(): TextEditorViewModel = TextEditorViewModel(
        FakeTestPath("/note.txt"),
        CoroutineDispatchers(
            io = Dispatchers.Unconfined,
            default = Dispatchers.Unconfined,
            main = Dispatchers.Unconfined
        )
    )

    @Test
    fun finishWritingFile_throwsSynchronouslyWhenNotFinished() {
        val viewModel = viewModel()
        assertThrows(IllegalStateException::class.java) {
            viewModel.finishWritingFile()
        }
    }

    @Test
    fun injectedDispatchers_areRetained() {
        val dispatchers = CoroutineDispatchers(
            io = Dispatchers.Unconfined,
            default = Dispatchers.Unconfined,
            main = Dispatchers.Unconfined
        )
        val viewModel = TextEditorViewModel(FakeTestPath("/note.txt"), dispatchers)
        assertSame(dispatchers, viewModel.dispatchers)
    }

    @Test
    fun writeFileWhileRunning_recordsErrorInsteadOfCrashingScope() {
        // The save button enables on dirty, not on ready, so a second tap
        // while a save is in flight used to crash the whole viewModelScope on
        // check(). The job is queued, never runs on device-less JVM (no file
        // system for FileJobService), and stays Running here.
        val context = ApplicationProvider.getApplicationContext<Context>()
        val viewModel = viewModel()
        viewModel.writeFile(FakeTestPath("/note.txt"), "hello", context)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.writeFileState.value is ActionState.Running)

        viewModel.writeFile(FakeTestPath("/note.txt"), "hello again", context)
        ShadowLooper.idleMainLooper()

        assertTrue(
            "Second save while running must record Error, not crash the scope",
            viewModel.writeFileState.value is ActionState.Error
        )
        // The scope stays usable afterwards.
        viewModel.finishWritingFile()
        assertTrue(viewModel.writeFileState.value is ActionState.Ready)
    }
}

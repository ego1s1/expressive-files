/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.viewer.text

import kotlinx.coroutines.Dispatchers
import me.zhanghai.android.files.compose.state.FakeTestPath
import me.zhanghai.android.files.util.CoroutineDispatchers
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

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
}

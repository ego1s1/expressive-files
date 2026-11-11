/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.util

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Injectable coroutine dispatchers for ViewModels and other classes that
 * currently hardcode [Dispatchers.IO]/[Dispatchers.Default]/[Dispatchers.Main].
 *
 * The defaults preserve production behavior, so existing call sites like
 * `by viewModels { { TextEditorViewModel(argsFile) } }` keep compiling;
 * tests pass a holder backed by a single test dispatcher instead.
 */
data class CoroutineDispatchers(
    val io: CoroutineDispatcher = Dispatchers.IO,
    val default: CoroutineDispatcher = Dispatchers.Default,
    val main: CoroutineDispatcher = Dispatchers.Main
)

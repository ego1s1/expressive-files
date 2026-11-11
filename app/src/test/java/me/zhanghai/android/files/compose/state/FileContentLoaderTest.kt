/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.state

import java.text.Collator
import kotlinx.coroutines.test.runTest
import me.zhanghai.android.files.file.FileItem
import me.zhanghai.android.files.file.MimeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Failure-contract guards for the extracted Compose IO helpers (non-VM
 * dispatcher P0 slice). The shell used to inline `withContext(Dispatchers.IO)`
 * reads; the helpers centralize the size caps and the null-on-failure contract
 * so the UI renders loading/empty states instead of crashing.
 *
 * Uses fakes because the `java8.nio` backport requires an installed filesystem
 * provider, which is only available on a device.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FileContentLoaderTest {

    @Test
    fun limits_matchDocumentedCaps() {
        assertEquals(1024L * 1024L, MAX_TEXT_FILE_SIZE_BYTES)
        assertEquals(2048, IMAGE_PREVIEW_MAX_DIMENSION)
    }

    @Test
    fun loadText_returnsNullWhenTooLarge() = runTest {
        val file = fileItem(size = MAX_TEXT_FILE_SIZE_BYTES + 1)
        assertNull(loadTextFileContent(file))
    }

    @Test
    fun loadText_returnsNullWhenUnreadable() = runTest {
        val file = fileItem(size = 100)
        assertNull(loadTextFileContent(file))
    }

    @Test
    fun decodeBoundedBitmap_returnsNullWhenUndecodable() = runTest {
        val file = fileItem(size = 100)
        assertNull(decodeBoundedBitmap(file))
    }

    private fun fileItem(size: Long): FileItem = FileItem(
        path = FakeTestPath("/note.txt"),
        nameCollationKey = Collator.getInstance().getCollationKey("note.txt"),
        attributesNoFollowLinks = FakeTestAttrs(size),
        symbolicLinkTarget = null,
        symbolicLinkTargetAttributes = null,
        isHidden = false,
        mimeType = MimeType("text/plain")
    )
}

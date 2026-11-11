/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.state

import android.graphics.Bitmap
import androidx.exifinterface.media.ExifInterface
import java.text.Collator
import kotlinx.coroutines.test.runTest
import me.zhanghai.android.files.file.FileItem
import me.zhanghai.android.files.file.MimeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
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

    @Test
    fun computeSampleSize_boundsLargeImages() {
        assertEquals(1, computeSampleSize(1024, 768))
        assertEquals(1, computeSampleSize(IMAGE_PREVIEW_MAX_DIMENSION, IMAGE_PREVIEW_MAX_DIMENSION))
        assertEquals(2, computeSampleSize(4096, 2048))
        assertEquals(4, computeSampleSize(4100, 3000))
        assertEquals(4, computeSampleSize(3000, 4100))
        assertEquals(8, computeSampleSize(9000, 9000))
    }

    @Test
    fun applyExifOrientation_normalReturnsSameInstance() {
        val bitmap = Bitmap.createBitmap(4, 2, Bitmap.Config.ARGB_8888)
        assertSame(bitmap, applyExifOrientation(bitmap, ExifInterface.ORIENTATION_NORMAL))
        assertSame(bitmap, applyExifOrientation(bitmap, ExifInterface.ORIENTATION_UNDEFINED))
    }

    @Test
    fun applyExifOrientation_rotate90SwapsDimensions() {
        val bitmap = Bitmap.createBitmap(4, 2, Bitmap.Config.ARGB_8888)
        val rotated = applyExifOrientation(bitmap, ExifInterface.ORIENTATION_ROTATE_90)
        assertEquals(2, rotated.width)
        assertEquals(4, rotated.height)
    }

    @Test
    fun applyExifOrientation_rotate180KeepsDimensions() {
        val bitmap = Bitmap.createBitmap(4, 2, Bitmap.Config.ARGB_8888)
        val rotated = applyExifOrientation(bitmap, ExifInterface.ORIENTATION_ROTATE_180)
        assertEquals(4, rotated.width)
        assertEquals(2, rotated.height)
    }

    @Test
    fun orientedFixture_carriesRotate90Flag() {
        // Same file the device smoke test pushes: guards the fixture itself so
        // the on-device orientation check is meaningful.
        val stream = javaClass.classLoader.getResourceAsStream("exif/oriented_6.jpg")
            ?: throw AssertionError("missing test resource exif/oriented_6.jpg")
        stream.use {
            val orientation = ExifInterface(it).getAttributeInt(
                ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED
            )
            assertEquals(ExifInterface.ORIENTATION_ROTATE_90, orientation)
        }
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
